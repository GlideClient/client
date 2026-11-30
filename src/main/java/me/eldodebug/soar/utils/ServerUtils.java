package me.eldodebug.soar.utils;

import java.util.Locale;

import net.minecraft.client.Minecraft;
import net.minecraft.client.network.NetworkPlayerInfo;
import net.minecraft.entity.Entity;

public class ServerUtils {

	private static Minecraft mc = Minecraft.getMinecraft();

	public static boolean isInTablist(Entity entity) {
		if(isJoinServer() && mc.getNetHandler() != null) {
			for (NetworkPlayerInfo playerInfo : mc.getNetHandler().getPlayerInfoMap()) {
				if (playerInfo != null && playerInfo.getGameProfile() != null && playerInfo.getGameProfile().getName().contains(entity.getName())) {
					return true;
				}
			}
		}
		return false;
	}

	public static boolean isJoinServer() {
		return !mc.isSingleplayer() && mc.getCurrentServerData() != null;
	}

	public static String getServerIP() {
		if(isJoinServer()) {
			return mc.getCurrentServerData().serverIP;
		}
		return "Single Player";
	}

	public static String normalizeHost(String rawIp) {
		if (rawIp == null) {
			return "";
		}
		String host = rawIp.trim().toLowerCase(Locale.ROOT);
		int colon = host.indexOf(':');
		if (colon >= 0) {
			host = host.substring(0, colon);
		}
		while (host.endsWith(".")) {
			host = host.substring(0, host.length() - 1);
		}
		return host;
	}

	public static boolean matchesDomain(String host, String domain) {
		String normalizedHost = normalizeHost(host);
		String normalizedDomain = normalizeHost(domain);
		if (normalizedHost.isEmpty() || normalizedDomain.isEmpty() || "null".equals(normalizedDomain)) {
			return false;
		}
		return normalizedHost.equals(normalizedDomain) || normalizedHost.endsWith("." + normalizedDomain);
	}

	public static int getPing() {
		if(mc.isSingleplayer() || !isJoinServer()) {
			return 0;
		}
		return (int) mc.getCurrentServerData().pingToServer;
	}

	public static boolean isHypixel() {
		return isJoinServer() && matchesDomain(getServerIP(), "hypixel.net");
	}

	public static boolean isMinemen() {
		return isJoinServer() && matchesDomain(getServerIP(), "minemen.club");
	}
}
