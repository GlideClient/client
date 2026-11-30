package me.eldodebug.soar.management.security.impl;

import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;

import me.eldodebug.soar.management.event.EventTarget;
import me.eldodebug.soar.management.event.impl.EventReceivePacket;
import me.eldodebug.soar.management.security.SecurityFeature;
import net.minecraft.network.play.server.S48PacketResourcePackSend;

public class ResourcePackSecurity extends SecurityFeature {

	@EventTarget
	public void onReceivePacket(EventReceivePacket event) {
		if (event.getPacket() instanceof S48PacketResourcePackSend) {
			S48PacketResourcePackSend pack = (S48PacketResourcePackSend) event.getPacket();

			String url = pack.getURL();
			String hash = pack.getHash();

			if (isInvalid(url, hash)) {
				event.setCancelled(true);
			}
		}
	}

	private boolean isInvalid(String url, String hash) {
		if (url == null || url.trim().isEmpty()) {
			return true;
		}

		if (hash != null && !hash.isEmpty() && !hash.matches("[0-9a-fA-F]{1,64}")) {
			return true;
		}

		try {
			URI uri = new URI(url);
			String scheme = uri.getScheme();
			if (scheme == null) {
				return true;
			}

			String lowerScheme = scheme.toLowerCase();
			boolean isLevelProtocol = "level".equals(lowerScheme);
			boolean isHttp = "http".equals(lowerScheme) || "https".equals(lowerScheme);

			if (!isHttp && !isLevelProtocol) {
				return true;
			}

			if (isHttp) {
				String host = uri.getHost();
				return host == null || host.isEmpty();
			}

			String rawPath = url.substring("level://".length());
			String decoded = URLDecoder.decode(rawPath, StandardCharsets.UTF_8.name());
			if (decoded.contains("..") || decoded.contains("\\") || decoded.startsWith("/") || !decoded.endsWith("/resources.zip")) {
				return true;
			}

			return false;
		} catch (Exception e) {
			return true;
		}
	}
}
