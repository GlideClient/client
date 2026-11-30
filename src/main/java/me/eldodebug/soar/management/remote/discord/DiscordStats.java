package me.eldodebug.soar.management.remote.discord;

import java.util.concurrent.atomic.AtomicBoolean;

import com.google.gson.JsonObject;
import me.eldodebug.soar.Glide;
import me.eldodebug.soar.GlideMeta;
import me.eldodebug.soar.utils.JsonUtils;
import me.eldodebug.soar.utils.Multithreading;
import me.eldodebug.soar.utils.network.HttpUtils;

/**
 * I know what people are like so il explain this class .
 *  This class checks the discord api to see how many members the glide server has
 *  you can see this within the ui from the home screen in the mod menu
 */
public class DiscordStats {
    private static final long CACHE_TTL_MS = 10L * 60L * 1000L; // 10 minutes

    private volatile int membersCount = -1;
    private volatile int membersOnline = -1;
    private volatile long lastFetchMs = 0L;
    private final AtomicBoolean fetching = new AtomicBoolean(false);

    public void setMemberCount(int in){
        this.membersCount = in;
    }
    public int getMemberCount(){return membersCount;}

    public void setMemberOnline(int in){
        this.membersOnline = in;
    }
    public int getMemberOnline(){return membersOnline;}

    public void check(){
        long now = System.currentTimeMillis();
        if (lastFetchMs > 0L && (now - lastFetchMs) < CACHE_TTL_MS) {
            return;
        }
        if (!fetching.compareAndSet(false, true)) {
            return;
        }
        Multithreading.runAsync(() -> {
            try {
                checkDiscordValues();
            } finally {
                fetching.set(false);
            }
        });
    }
    public void checkDiscordValues(){
        DiscordStats discordStats = Glide.getInstance().getDiscordStats();
        JsonObject jsonObject = HttpUtils.readJson(GlideMeta.DISCORD_SERVER_MEMBER_COUNT_API, null);

        if(jsonObject != null) {
            discordStats.setMemberCount(JsonUtils.getIntProperty(jsonObject, "approximate_member_count", -1));
            discordStats.setMemberOnline(JsonUtils.getIntProperty(jsonObject, "approximate_presence_count", -1));
            lastFetchMs = System.currentTimeMillis();
        }
    }
}
