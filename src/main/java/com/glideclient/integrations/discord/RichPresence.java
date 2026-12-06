package com.glideclient.integrations.discord;

import com.jagrosh.discordipc.IPCClient;
import com.jagrosh.discordipc.IPCListener;
import com.jagrosh.discordipc.entities.ActivityType;
import com.jagrosh.discordipc.entities.DiscordBuild;
import com.jagrosh.discordipc.entities.PartyPrivacy;
import com.jagrosh.discordipc.entities.StatusDisplayType;
import com.jagrosh.discordipc.entities.User;
import com.jagrosh.discordipc.entities.pipe.PipeStatus;
import com.jagrosh.discordipc.exceptions.NoDiscordClientException;
import me.eldodebug.soar.GlideMeta;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.json.JSONObject;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.*;
import java.util.function.Consumer;

/**
 * Asynchronous, thread-safe Discord Rich Presence manager for GlideClient.
 *
 * <p>All IPC lifecycle operations ({@code connect}, {@code sendRichPresence}, {@code close})
 * are executed on a dedicated daemon worker thread so the Minecraft main/render thread is never
 * blocked. Reconnects automatically on failure or disconnect using {@link IPCClient}'s built-in
 * exponential backoff, and re-pushes the latest presence state whenever a connection becomes ready.
 */
public class RichPresence {

    public static final long DEFAULT_CLIENT_ID = 1465100974950449323L;
    private static final long MIN_RECONNECT_DELAY_MS = 500L;
    private static final Logger logger = LogManager.getLogger("Glide DiscordRPC");

    private final Object stateLock = new Object();
    private final PresenceData presenceData = new PresenceData();
    private final List<IPresenceListener> listeners = new CopyOnWriteArrayList<>();

    private long clientId;
    private DiscordBuild[] preferredBuilds = new DiscordBuild[0];
    private boolean autoReconnect = true;

    private volatile boolean running;
    private volatile IPCClient ipcClient;
    private ScheduledExecutorService executorService;
    private ScheduledFuture<?> reconnectTask;
    private long sessionEpoch;

    public RichPresence() {
        this(DEFAULT_CLIENT_ID);
    }

    public RichPresence(long clientId) {
        this.clientId = clientId;
        this.applyDefaults(this.presenceData);
    }

    /**
     * Starts Rich Presence asynchronously and begins connecting to Discord.
     * Safe to call if already running (no-op).
     */
    public void start() {
        final long epoch;
        final ScheduledExecutorService executor;
        synchronized (this.stateLock) {
            if (this.running) {
                return;
            }
            this.running = true;
            epoch = ++this.sessionEpoch;
            executor = this.getOrCreateExecutor();
            if (this.presenceData.startTimestamp == null) {
                this.presenceData.startTimestamp = OffsetDateTime.now();
            }
        }
        executor.execute(() -> this.attemptConnect(epoch, false));
    }

    /**
     * Stops Rich Presence asynchronously, cancels any pending reconnect, and closes the IPC pipe.
     * Safe to call even if not started or already stopped.
     */
    public void stop() {
        final ScheduledExecutorService executorToStop;
        final IPCClient clientToClose;
        synchronized (this.stateLock) {
            if (!this.running && this.ipcClient == null && this.executorService == null) {
                return;
            }
            this.running = false;
            this.sessionEpoch++;
            this.cancelPendingReconnect();
            clientToClose = this.ipcClient;
            this.ipcClient = null;
            executorToStop = this.executorService;
            this.executorService = null;
        }

        if (executorToStop != null) {
            executorToStop.execute(() -> {
                closeQuietly(clientToClose);
                executorToStop.shutdown();
            });
        } else {
            closeQuietly(clientToClose);
        }
    }

    /**
     * Immediately attempts to connect (or reconnect) to Discord, bypassing exponential backoff.
     * If not currently running, starts Rich Presence first.
     */
    public void reconnectNow() {
        final long epoch;
        final ScheduledExecutorService executor;
        synchronized (this.stateLock) {
            if (!this.running) {
                this.start();
                return;
            }
            epoch = this.sessionEpoch;
            this.cancelPendingReconnect();
            executor = this.getOrCreateExecutor();
        }
        executor.execute(() -> this.attemptConnect(epoch, true));
    }

    /**
     * Switches the Discord Application ID (useful for custom themes with separate Discord apps).
     * If currently running, transparently reconnects using the new ID.
     */
    public void setClientId(long clientId) {
        boolean shouldRestart;
        synchronized (this.stateLock) {
            if (this.clientId == clientId) {
                return;
            }
            this.clientId = clientId;
            shouldRestart = this.running;
        }
        if (shouldRestart) {
            this.stop();
            this.start();
        }
    }

    public long getClientId() {
        synchronized (this.stateLock) {
            return this.clientId;
        }
    }

    /**
     * Configures preferred Discord builds (e.g. {@link DiscordBuild#CANARY}, {@link DiscordBuild#PTB}).
     * Pass no arguments to match any Discord installation.
     */
    public void setPreferredBuilds(DiscordBuild... builds) {
        synchronized (this.stateLock) {
            this.preferredBuilds = builds != null ? builds.clone() : new DiscordBuild[0];
        }
    }

    public void setAutoReconnect(boolean autoReconnect) {
        synchronized (this.stateLock) {
            this.autoReconnect = autoReconnect;
            if (!autoReconnect) {
                this.cancelPendingReconnect();
            }
        }
    }

    public boolean isAutoReconnect() {
        synchronized (this.stateLock) {
            return this.autoReconnect;
        }
    }

    public boolean isRunning() {
        return this.running;
    }

    public boolean isConnected() {
        IPCClient client = this.ipcClient;
        return this.running && client != null && client.getStatus() == PipeStatus.CONNECTED;
    }

    public PipeStatus getStatus() {
        IPCClient client = this.ipcClient;
        return client != null ? client.getStatus() : PipeStatus.UNINITIALIZED;
    }

    public User getCurrentUser() {
        IPCClient client = this.ipcClient;
        return client != null ? client.getCurrentUser() : null;
    }

    public DiscordBuild getDiscordBuild() {
        IPCClient client = this.ipcClient;
        return client != null ? client.getDiscordBuild() : null;
    }

    public long getNextReconnectTime() {
        IPCClient client = this.ipcClient;
        return client != null ? client.getNextReconnectTime() : 0L;
    }

    public IPCClient getIPCClient() {
        return this.ipcClient;
    }

    public void addListener(IPresenceListener listener) {
        if (listener != null) {
            this.listeners.add(listener);
        }
    }

    public void removeListener(IPresenceListener listener) {
        this.listeners.remove(listener);
    }

    public void respondToJoinRequest(User user, boolean accept) {
        if (user == null) {
            return;
        }
        this.submitIfRunning(() -> {
            IPCClient client = this.ipcClient;
            if (client != null && client.getStatus() == PipeStatus.CONNECTED) {
                try {
                    client.respondToJoinRequest(user, accept);
                } catch (Exception e) {
                    logger.warn("Failed to respond to Discord join request", e);
                }
            }
        });
    }

    /**
     * Atomically applies multiple presence changes in a single update and pushes once to Discord.
     * Ideal for theme switches, server changes, or screen transitions.
     */
    public void update(Consumer<PresenceData> updater) {
        Objects.requireNonNull(updater, "updater");
        final com.jagrosh.discordipc.entities.RichPresence presence;
        synchronized (this.stateLock) {
            updater.accept(this.presenceData);
            presence = this.presenceData.build();
        }
        this.sendPresenceAsync(presence);
    }

    /**
     * Resets all presence fields back to GlideClient defaults and pushes the update.
     */
    public void resetToDefaults() {
        this.update(data -> {
            data.clearAll();
            this.applyDefaults(data);
        });
    }

    /**
     * Clears the displayed Rich Presence activity on Discord without disconnecting.
     */
    public void clearPresence() {
        this.sendPresenceAsync(null);
    }

    /**
     * Forces a re-send of the current presence state to Discord.
     */
    public void refresh() {
        final com.jagrosh.discordipc.entities.RichPresence presence;
        synchronized (this.stateLock) {
            presence = this.presenceData.build();
        }
        this.sendPresenceAsync(presence);
    }

    /**
     * Returns a copy of the current presence data for inspection.
     */
    public PresenceData getPresenceData() {
        synchronized (this.stateLock) {
            return this.presenceData.copy();
        }
    }

    public void setState(String state) {
        this.update(data -> data.setState(state));
    }

    public void setState(String state, String stateUrl) {
        this.update(data -> data.setState(state).setStateUrl(stateUrl));
    }

    public void setDetails(String details) {
        this.update(data -> data.setDetails(details));
    }

    public void setDetails(String details, String detailsUrl) {
        this.update(data -> data.setDetails(details).setDetailsUrl(detailsUrl));
    }

    public void setActivityName(String activityName) {
        this.update(data -> data.setActivityName(activityName));
    }

    public void setActivityType(ActivityType activityType) {
        this.update(data -> data.setActivityType(activityType));
    }

    public void setStatusDisplayType(StatusDisplayType statusDisplayType) {
        this.update(data -> data.setStatusDisplayType(statusDisplayType));
    }

    public void setLargeImage(String imageKey) {
        this.update(data -> data.setLargeImage(imageKey, data.largeImageText, data.largeImageUrl));
    }

    public void setLargeImage(String imageKey, String imageText) {
        this.update(data -> data.setLargeImage(imageKey, imageText, null));
    }

    public void setLargeImage(String imageKey, String imageText, String imageUrl) {
        this.update(data -> data.setLargeImage(imageKey, imageText, imageUrl));
    }

    public void setSmallImage(String imageKey) {
        this.update(data -> data.setSmallImage(imageKey, data.smallImageText, data.smallImageUrl));
    }

    public void setSmallImage(String imageKey, String imageText) {
        this.update(data -> data.setSmallImage(imageKey, imageText, null));
    }

    public void setSmallImage(String imageKey, String imageText, String imageUrl) {
        this.update(data -> data.setSmallImage(imageKey, imageText, imageUrl));
    }

    public void clearSmallImage() {
        this.update(data -> data.setSmallImage(null, null, null));
    }

    public void setButton1(String label, String url) {
        this.update(data -> data.setButton1(label, url));
    }

    public void setButton2(String label, String url) {
        this.update(data -> data.setButton2(label, url));
    }

    public void setButtons(String label1, String url1, String label2, String url2) {
        this.update(data -> data.setButton1(label1, url1).setButton2(label2, url2));
    }

    public void clearButtons() {
        this.update(data -> data.setButton1(null, null).setButton2(null, null));
    }

    public void setStartTimestamp(OffsetDateTime startTimestamp) {
        this.update(data -> data.setStartTimestamp(startTimestamp));
    }

    public void resetStartTimestamp() {
        this.update(data -> data.setStartTimestamp(OffsetDateTime.now()));
    }

    public void setEndTimestamp(OffsetDateTime endTimestamp) {
        this.update(data -> data.setEndTimestamp(endTimestamp));
    }

    public void setTimestamps(OffsetDateTime startTimestamp, OffsetDateTime endTimestamp) {
        this.update(data -> data.setStartTimestamp(startTimestamp).setEndTimestamp(endTimestamp));
    }

    public void setParty(String partyId, int partySize, int partyMax, PartyPrivacy partyPrivacy) {
        this.update(data -> data.setParty(partyId, partySize, partyMax, partyPrivacy));
    }

    public void clearParty() {
        this.update(PresenceData::clearParty);
    }

    public void setSecrets(String matchSecret, String joinSecret, String spectateSecret) {
        this.update(data -> data.setSecrets(matchSecret, joinSecret, spectateSecret));
    }

    public void clearSecrets() {
        this.update(PresenceData::clearSecrets);
    }

    public void setInviteCoverImage(String imageKeyOrUrl) {
        this.update(data -> data.setInviteCoverImage(imageKeyOrUrl));
    }

    public void setInstance(boolean instance) {
        this.update(data -> data.setInstance(instance));
    }

    private void applyDefaults(PresenceData target) {
        target.setState(String.format("Playing %s v%s", GlideMeta.CLIENT_NAME, GlideMeta.VERSION_NUMBER))
                .setStartTimestamp(OffsetDateTime.now())
                .setLargeImage("icon", GlideMeta.CLIENT_NAME + " " + GlideMeta.VERSION_NUMBER, null);
    }

    private ScheduledExecutorService getOrCreateExecutor() {
        if (this.executorService == null || this.executorService.isShutdown()) {
            this.executorService = Executors.newSingleThreadScheduledExecutor(runnable -> {
                Thread thread = new Thread(runnable, "Glide-DiscordRPC");
                thread.setDaemon(true);
                return thread;
            });
        }
        return this.executorService;
    }

    private void submitIfRunning(Runnable task) {
        final ScheduledExecutorService executor;
        synchronized (this.stateLock) {
            if (!this.running) {
                return;
            }
            executor = this.getOrCreateExecutor();
        }
        try {
            executor.execute(task);
        } catch (Exception e) {
            logger.debug("Ignored DiscordRPC task submission during shutdown", e);
        }
    }

    private void attemptConnect(long epoch, boolean force) {
        IPCClient activeClient;
        DiscordBuild[] builds;
        synchronized (this.stateLock) {
            if (!this.running || epoch != this.sessionEpoch) {
                return;
            }
            if (this.ipcClient == null) {
                this.ipcClient = this.createIPCClient(epoch, this.clientId);
            }
            activeClient = this.ipcClient;
            builds = this.preferredBuilds;
        }

        if (activeClient.getStatus() == PipeStatus.CONNECTED) {
            return;
        }

        try {
            if (force) {
                activeClient.forceConnect(builds);
            } else {
                activeClient.connect(builds);
            }
        } catch (NoDiscordClientException e) {
            logger.debug("Discord client unavailable: {}", e.getMessage());
            this.notifyError(e);
            this.scheduleReconnect(epoch, activeClient.getNextReconnectTime());
        } catch (Exception e) {
            logger.warn("Unexpected error while connecting to Discord IPC", e);
            this.notifyError(e);
            this.scheduleReconnect(epoch, activeClient.getNextReconnectTime());
        }
    }

    private IPCClient createIPCClient(long epoch, long clientId) {
        IPCClient client = new IPCClient(clientId);
        client.setListener(new IPCListener() {
            @Override
            public void onReady(IPCClient readyClient) {
                if (!RichPresence.this.running || epoch != RichPresence.this.sessionEpoch) {
                    closeQuietly(readyClient);
                    return;
                }
                logger.info("Connected to Discord RPC ({})", readyClient.getDiscordBuild());
                RichPresence.this.refresh();
                for (IPresenceListener listener : RichPresence.this.listeners) {
                    try {
                        listener.onReady(RichPresence.this, readyClient.getCurrentUser());
                    } catch (Exception e) {
                        logger.warn("DiscordRPC listener threw in onReady", e);
                    }
                }
            }

            @Override
            public void onClose(IPCClient closedClient, JSONObject json) {
                RichPresence.this.handleDisconnect(epoch, null);
            }

            @Override
            public void onDisconnect(IPCClient disconnectedClient, Throwable throwable) {
                RichPresence.this.handleDisconnect(epoch, throwable);
            }

            @Override
            public void onActivityJoin(IPCClient activeClient, String secret) {
                for (IPresenceListener listener : RichPresence.this.listeners) {
                    try {
                        listener.onActivityJoin(RichPresence.this, secret);
                    } catch (Exception e) {
                        logger.warn("DiscordRPC listener threw in onActivityJoin", e);
                    }
                }
            }

            @Override
            public void onActivitySpectate(IPCClient activeClient, String secret) {
                for (IPresenceListener listener : RichPresence.this.listeners) {
                    try {
                        listener.onActivitySpectate(RichPresence.this, secret);
                    } catch (Exception e) {
                        logger.warn("DiscordRPC listener threw in onActivitySpectate", e);
                    }
                }
            }

            @Override
            public void onActivityJoinRequest(IPCClient activeClient, String secret, User user) {
                for (IPresenceListener listener : RichPresence.this.listeners) {
                    try {
                        listener.onActivityJoinRequest(RichPresence.this, secret, user);
                    } catch (Exception e) {
                        logger.warn("DiscordRPC listener threw in onActivityJoinRequest", e);
                    }
                }
            }
        });
        return client;
    }

    private void handleDisconnect(long epoch, Throwable cause) {
        if (!this.running || epoch != this.sessionEpoch) {
            return;
        }
        if (cause != null) {
            logger.warn("Disconnected from Discord RPC", cause);
        } else {
            logger.info("Discord RPC connection closed");
        }
        for (IPresenceListener listener : this.listeners) {
            try {
                listener.onDisconnect(this, cause);
            } catch (Exception e) {
                logger.warn("DiscordRPC listener threw in onDisconnect", e);
            }
        }
        IPCClient client = this.ipcClient;
        this.scheduleReconnect(epoch, client != null ? client.getNextReconnectTime() : 0L);
    }

    private void scheduleReconnect(long epoch, long nextReconnectEpochMs) {
        synchronized (this.stateLock) {
            if (!this.running || !this.autoReconnect || epoch != this.sessionEpoch) {
                return;
            }
            if (this.reconnectTask != null && !this.reconnectTask.isDone()) {
                return;
            }
            long currentTimeMs = System.currentTimeMillis();
            long delayMs = Math.max(MIN_RECONNECT_DELAY_MS, nextReconnectEpochMs - currentTimeMs);
            ScheduledExecutorService executor = this.getOrCreateExecutor();
            this.reconnectTask = executor.schedule(() -> this.attemptConnect(epoch, false), delayMs, TimeUnit.MILLISECONDS);
            logger.debug("Scheduled Discord RPC reconnect in {}ms", delayMs);
        }
    }

    private void cancelPendingReconnect() {
        if (this.reconnectTask != null) {
            this.reconnectTask.cancel(false);
            this.reconnectTask = null;
        }
    }

    private void sendPresenceAsync(com.jagrosh.discordipc.entities.RichPresence presence) {
        this.submitIfRunning(() -> {
            IPCClient client = this.ipcClient;
            if (client == null || client.getStatus() != PipeStatus.CONNECTED) {
                return;
            }
            try {
                client.sendRichPresence(presence);
            } catch (Exception e) {
                logger.warn("Failed to send Discord Rich Presence update", e);
                this.notifyError(e);
            }
        });
    }

    private void notifyError(Throwable error) {
        for (IPresenceListener listener : this.listeners) {
            try {
                listener.onError(this, error);
            } catch (Exception e) {
                logger.warn("DiscordRPC listener threw in onError", e);
            }
        }
    }

    private static void closeQuietly(IPCClient client) {
        if (client == null) {
            return;
        }
        try {
            client.close();
        } catch (Exception e) {
            logger.debug("Ignored error while closing Discord IPC client", e);
        }
    }

    /**
     * Optional observer for Rich Presence lifecycle and Discord invite events.
     */
    public interface IPresenceListener {
        default void onReady(RichPresence richPresence, User user) {
        }

        default void onDisconnect(RichPresence richPresence, Throwable cause) {
        }

        default void onError(RichPresence richPresence, Throwable error) {
        }

        default void onActivityJoin(RichPresence richPresence, String secret) {
        }

        default void onActivitySpectate(RichPresence richPresence, String secret) {
        }

        default void onActivityJoinRequest(RichPresence richPresence, String secret, User user) {
        }
    }

    /**
     * Mutable presence state used for fluent batch updates (e.g. theme/server presets).
     */
    public static final class PresenceData {
        private String state;
        private String stateUrl;
        private String details;
        private String detailsUrl;
        private String activityName;
        private ActivityType activityType;
        private StatusDisplayType statusDisplayType;
        private OffsetDateTime startTimestamp;
        private OffsetDateTime endTimestamp;
        private String largeImageKey;
        private String largeImageText;
        private String largeImageUrl;
        private String smallImageKey;
        private String smallImageText;
        private String smallImageUrl;
        private String button1Label;
        private String button1Url;
        private String button2Label;
        private String button2Url;
        private String partyId;
        private int partySize;
        private int partyMax;
        private PartyPrivacy partyPrivacy;
        private String matchSecret;
        private String joinSecret;
        private String spectateSecret;
        private String inviteCoverImage;
        private boolean instance;

        public String getState() {
            return this.state;
        }

        public PresenceData setState(String state) {
            this.state = state;
            return this;
        }

        public String getStateUrl() {
            return this.stateUrl;
        }

        public PresenceData setStateUrl(String stateUrl) {
            this.stateUrl = stateUrl;
            return this;
        }

        public String getDetails() {
            return this.details;
        }

        public PresenceData setDetails(String details) {
            this.details = details;
            return this;
        }

        public String getDetailsUrl() {
            return this.detailsUrl;
        }

        public PresenceData setDetailsUrl(String detailsUrl) {
            this.detailsUrl = detailsUrl;
            return this;
        }

        public String getActivityName() {
            return this.activityName;
        }

        public PresenceData setActivityName(String activityName) {
            this.activityName = activityName;
            return this;
        }

        public ActivityType getActivityType() {
            return this.activityType;
        }

        public PresenceData setActivityType(ActivityType activityType) {
            this.activityType = activityType;
            return this;
        }

        public StatusDisplayType getStatusDisplayType() {
            return this.statusDisplayType;
        }

        public PresenceData setStatusDisplayType(StatusDisplayType statusDisplayType) {
            this.statusDisplayType = statusDisplayType;
            return this;
        }

        public OffsetDateTime getStartTimestamp() {
            return this.startTimestamp;
        }

        public PresenceData setStartTimestamp(OffsetDateTime startTimestamp) {
            this.startTimestamp = startTimestamp;
            return this;
        }

        public OffsetDateTime getEndTimestamp() {
            return this.endTimestamp;
        }

        public PresenceData setEndTimestamp(OffsetDateTime endTimestamp) {
            this.endTimestamp = endTimestamp;
            return this;
        }

        public String getLargeImageKey() {
            return this.largeImageKey;
        }

        public String getLargeImageText() {
            return this.largeImageText;
        }

        public String getLargeImageUrl() {
            return this.largeImageUrl;
        }

        public PresenceData setLargeImage(String imageKey, String imageText, String imageUrl) {
            this.largeImageKey = imageKey;
            this.largeImageText = imageText;
            this.largeImageUrl = imageUrl;
            return this;
        }

        public String getSmallImageKey() {
            return this.smallImageKey;
        }

        public String getSmallImageText() {
            return this.smallImageText;
        }

        public String getSmallImageUrl() {
            return this.smallImageUrl;
        }

        public PresenceData setSmallImage(String imageKey, String imageText, String imageUrl) {
            this.smallImageKey = imageKey;
            this.smallImageText = imageText;
            this.smallImageUrl = imageUrl;
            return this;
        }

        public String getButton1Label() {
            return this.button1Label;
        }

        public String getButton1Url() {
            return this.button1Url;
        }

        public PresenceData setButton1(String label, String url) {
            this.button1Label = label;
            this.button1Url = url;
            return this;
        }

        public String getButton2Label() {
            return this.button2Label;
        }

        public String getButton2Url() {
            return this.button2Url;
        }

        public PresenceData setButton2(String label, String url) {
            this.button2Label = label;
            this.button2Url = url;
            return this;
        }

        public String getPartyId() {
            return this.partyId;
        }

        public int getPartySize() {
            return this.partySize;
        }

        public int getPartyMax() {
            return this.partyMax;
        }

        public PartyPrivacy getPartyPrivacy() {
            return this.partyPrivacy;
        }

        public PresenceData setParty(String partyId, int partySize, int partyMax, PartyPrivacy partyPrivacy) {
            this.partyId = partyId;
            this.partySize = partySize;
            this.partyMax = partyMax;
            this.partyPrivacy = partyPrivacy;
            return this;
        }

        public PresenceData clearParty() {
            this.partyId = null;
            this.partySize = 0;
            this.partyMax = 0;
            this.partyPrivacy = null;
            return this;
        }

        public String getMatchSecret() {
            return this.matchSecret;
        }

        public String getJoinSecret() {
            return this.joinSecret;
        }

        public String getSpectateSecret() {
            return this.spectateSecret;
        }

        public PresenceData setSecrets(String matchSecret, String joinSecret, String spectateSecret) {
            this.matchSecret = matchSecret;
            this.joinSecret = joinSecret;
            this.spectateSecret = spectateSecret;
            return this;
        }

        public PresenceData clearSecrets() {
            this.matchSecret = null;
            this.joinSecret = null;
            this.spectateSecret = null;
            return this;
        }

        public String getInviteCoverImage() {
            return this.inviteCoverImage;
        }

        public PresenceData setInviteCoverImage(String inviteCoverImage) {
            this.inviteCoverImage = inviteCoverImage;
            return this;
        }

        public boolean isInstance() {
            return this.instance;
        }

        public PresenceData setInstance(boolean instance) {
            this.instance = instance;
            return this;
        }

        public PresenceData clearAll() {
            this.state = null;
            this.stateUrl = null;
            this.details = null;
            this.detailsUrl = null;
            this.activityName = null;
            this.activityType = null;
            this.statusDisplayType = null;
            this.startTimestamp = null;
            this.endTimestamp = null;
            this.largeImageKey = null;
            this.largeImageText = null;
            this.largeImageUrl = null;
            this.smallImageKey = null;
            this.smallImageText = null;
            this.smallImageUrl = null;
            this.button1Label = null;
            this.button1Url = null;
            this.button2Label = null;
            this.button2Url = null;
            this.clearParty();
            this.clearSecrets();
            this.inviteCoverImage = null;
            this.instance = false;
            return this;
        }

        PresenceData copy() {
            PresenceData copy = new PresenceData();
            copy.state = this.state;
            copy.stateUrl = this.stateUrl;
            copy.details = this.details;
            copy.detailsUrl = this.detailsUrl;
            copy.activityName = this.activityName;
            copy.activityType = this.activityType;
            copy.statusDisplayType = this.statusDisplayType;
            copy.startTimestamp = this.startTimestamp;
            copy.endTimestamp = this.endTimestamp;
            copy.largeImageKey = this.largeImageKey;
            copy.largeImageText = this.largeImageText;
            copy.largeImageUrl = this.largeImageUrl;
            copy.smallImageKey = this.smallImageKey;
            copy.smallImageText = this.smallImageText;
            copy.smallImageUrl = this.smallImageUrl;
            copy.button1Label = this.button1Label;
            copy.button1Url = this.button1Url;
            copy.button2Label = this.button2Label;
            copy.button2Url = this.button2Url;
            copy.partyId = this.partyId;
            copy.partySize = this.partySize;
            copy.partyMax = this.partyMax;
            copy.partyPrivacy = this.partyPrivacy;
            copy.matchSecret = this.matchSecret;
            copy.joinSecret = this.joinSecret;
            copy.spectateSecret = this.spectateSecret;
            copy.inviteCoverImage = this.inviteCoverImage;
            copy.instance = this.instance;
            return copy;
        }

        com.jagrosh.discordipc.entities.RichPresence build() {
            com.jagrosh.discordipc.entities.RichPresence.Builder builder =
                    new com.jagrosh.discordipc.entities.RichPresence.Builder();

            builder.setState(this.state)
                    .setStateUrl(this.stateUrl)
                    .setDetails(this.details)
                    .setDetailsUrl(this.detailsUrl)
                    .setName(this.activityName)
                    .setActivityType(this.activityType)
                    .setStatusDisplayType(this.statusDisplayType)
                    .setStartTimestamp(this.startTimestamp)
                    .setEndTimestamp(this.endTimestamp)
                    .setLargeImage(this.largeImageKey, this.largeImageText, this.largeImageUrl)
                    .setSmallImage(this.smallImageKey, this.smallImageText, this.smallImageUrl)
                    .setButton1(this.button1Label, this.button1Url)
                    .setButton2(this.button2Label, this.button2Url)
                    .setMatchSecret(this.matchSecret)
                    .setJoinSecret(this.joinSecret)
                    .setSpectateSecret(this.spectateSecret)
                    .setInviteCoverImage(this.inviteCoverImage)
                    .setInstance(this.instance);

            if (this.partyId != null) {
                builder.setParty(this.partyId, this.partySize, this.partyMax, this.partyPrivacy);
            }
            return builder.build();
        }
    }
}
