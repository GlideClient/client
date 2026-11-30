package me.eldodebug.soar.management.security.impl;

import java.util.regex.Pattern;

import me.eldodebug.soar.management.event.EventTarget;
import me.eldodebug.soar.management.event.impl.EventReceivePacket;
import me.eldodebug.soar.management.event.impl.EventSendChat;
import me.eldodebug.soar.management.security.SecurityFeature;
import net.minecraft.network.play.server.S02PacketChat;
import net.minecraft.network.play.server.S29PacketSoundEffect;
import net.minecraft.network.play.server.S40PacketDisconnect;
import net.minecraft.network.play.server.S45PacketTitle;
import net.minecraft.util.IChatComponent;

public class Log4jSecurity extends SecurityFeature {

	private static final Pattern PATTERN = Pattern.compile("\\$\\{[^}]*\\}");

	private boolean isExploit(String s) {
		return s != null && (PATTERN.matcher(s).find() || s.contains("${"));
	}

	private boolean isExploit(IChatComponent component) {
		if (component == null) {
			return false;
		}
		return isExploit(component.getUnformattedText()) || isExploit(component.getFormattedText());
	}

	@EventTarget
	public void onReceivePacket(EventReceivePacket event) {

		if (event.getPacket() instanceof S29PacketSoundEffect) {
			S29PacketSoundEffect sound = (S29PacketSoundEffect) event.getPacket();
			if (isExploit(sound.getSoundName())) {
				event.setCancelled(true);
			}
		} else if (event.getPacket() instanceof S02PacketChat) {
			S02PacketChat chat = (S02PacketChat) event.getPacket();
			if (isExploit(chat.getChatComponent())) {
				event.setCancelled(true);
			}
		} else if (event.getPacket() instanceof S45PacketTitle) {
			S45PacketTitle title = (S45PacketTitle) event.getPacket();
			if (isExploit(title.getMessage())) {
				event.setCancelled(true);
			}
		} else if (event.getPacket() instanceof S40PacketDisconnect) {
			S40PacketDisconnect disconnect = (S40PacketDisconnect) event.getPacket();
			if (isExploit(disconnect.getReason())) {
				event.setCancelled(true);
			}
		}
	}

	@EventTarget
	public void onChat(EventSendChat event) {
		if (isExploit(event.getMessage())) {
			event.setCancelled(true);
		}
	}
}
