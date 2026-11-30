package me.eldodebug.soar.management.remote.blacklists;

import java.util.concurrent.CopyOnWriteArrayList;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import me.eldodebug.soar.GlideMeta;
import me.eldodebug.soar.utils.JsonUtils;
import me.eldodebug.soar.utils.Multithreading;
import me.eldodebug.soar.utils.ServerUtils;
import me.eldodebug.soar.utils.network.HttpUtils;

public class BlacklistManager {

	private static final long REFRESH_TTL_MS = 5L * 60L * 1000L;

	private volatile CopyOnWriteArrayList<Server> blacklist = new CopyOnWriteArrayList<>();
	private volatile long lastFetchTime = 0L;

	public BlacklistManager() {
		check();
	}

	public void check() {
		long now = System.currentTimeMillis();
		if (lastFetchTime != 0L && (now - lastFetchTime) < REFRESH_TTL_MS) {
			return;
		}
		lastFetchTime = now;
		Multithreading.runAsync(this::loadBlacklists);
	}

	private void loadBlacklists() {

		JsonObject jsonObject = HttpUtils.readJson(GlideMeta.API + "/data/servers/blacklist.json", null);

		if (jsonObject != null) {

			JsonArray jsonArray = JsonUtils.getArrayProperty(jsonObject, "blacklist");

			if (jsonArray != null) {
				CopyOnWriteArrayList<Server> freshList = new CopyOnWriteArrayList<>();
				Gson gson = new Gson();

				for (JsonElement jsonElement : jsonArray) {

					JsonObject serverJsonObject = gson.fromJson(jsonElement, JsonObject.class);
					if (serverJsonObject == null) {
						continue;
					}

					String serverIp = ServerUtils.normalizeHost(JsonUtils.getStringProperty(serverJsonObject, "serverip", ""));
					if (serverIp.isEmpty() || "null".equals(serverIp)) {
						continue;
					}

					JsonArray modsArray = JsonUtils.getArrayProperty(serverJsonObject, "mods");
					CopyOnWriteArrayList<String> modsList = new CopyOnWriteArrayList<>();

					if (modsArray != null) {
						for (JsonElement modElement : modsArray) {
							if (modElement != null && !modElement.isJsonNull()) {
								modsList.add(modElement.getAsString());
							}
						}
					}

					freshList.add(new Server(serverIp, modsList));
				}

				this.blacklist = freshList;
			}
		}
	}

	public CopyOnWriteArrayList<Server> getBlacklist() {
		return blacklist;
	}
}
