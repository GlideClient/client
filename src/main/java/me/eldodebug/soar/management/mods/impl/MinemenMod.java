package me.eldodebug.soar.management.mods.impl;

import me.eldodebug.soar.management.event.EventTarget;
import me.eldodebug.soar.management.event.impl.EventReceivePacket;
import me.eldodebug.soar.management.language.TranslateText;
import me.eldodebug.soar.management.mods.Mod;
import me.eldodebug.soar.management.mods.ModCategory;
import me.eldodebug.soar.management.mods.settings.impl.BooleanSetting;
import me.eldodebug.soar.management.nanovg.font.Icons;
import me.eldodebug.soar.utils.ServerUtils;
import net.minecraft.event.ClickEvent;
import net.minecraft.network.play.server.S02PacketChat;
import net.minecraft.util.ChatStyle;
import net.minecraft.util.IChatComponent;

public class MinemenMod extends Mod {

	private BooleanSetting autoPlaySetting = new BooleanSetting(TranslateText.AUTO_PLAY, this, false);

	public MinemenMod() {
		super(Icons.QUESTION_CIRCLE_24, TranslateText.MINEMEN, TranslateText.MINEMEN_DESCRIPTION, ModCategory.OTHER, "", false);
	}

	private boolean hasRequeueClickEvent(IChatComponent component) {
		if (component == null) {
			return false;
		}
		ChatStyle style = component.getChatStyle();
		if (style != null) {
			ClickEvent clickEvent = style.getChatClickEvent();
			if (clickEvent != null
					&& clickEvent.getAction() == ClickEvent.Action.RUN_COMMAND
					&& clickEvent.getValue() != null
					&& clickEvent.getValue().startsWith("/requeue")) {
				return true;
			}
		}
		for (IChatComponent sibling : component.getSiblings()) {
			if (hasRequeueClickEvent(sibling)) {
				return true;
			}
		}
		return false;
	}

	@EventTarget
	public void onReceivePacket(EventReceivePacket event) {

		if (autoPlaySetting.isToggled() && ServerUtils.isMinemen() && event.getPacket() instanceof S02PacketChat) {

			S02PacketChat chatPacket = (S02PacketChat) event.getPacket();
			if (hasRequeueClickEvent(chatPacket.getChatComponent())) {
				mc.addScheduledTask(() -> {
					if (mc.thePlayer != null) {
						mc.thePlayer.sendChatMessage("/requeue");
					}
				});
			}
		}
	}
}
