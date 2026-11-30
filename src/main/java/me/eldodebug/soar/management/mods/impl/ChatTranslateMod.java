package me.eldodebug.soar.management.mods.impl;

import java.util.ArrayList;
import java.util.Arrays;

import me.eldodebug.soar.Glide;
import me.eldodebug.soar.management.event.EventTarget;
import me.eldodebug.soar.management.event.impl.EventReceivePacket;
import me.eldodebug.soar.management.language.TranslateText;
import me.eldodebug.soar.management.mods.Mod;
import me.eldodebug.soar.management.mods.ModCategory;
import me.eldodebug.soar.management.mods.settings.impl.BooleanSetting;
import me.eldodebug.soar.management.mods.settings.impl.ComboSetting;
import me.eldodebug.soar.management.mods.settings.impl.combo.Option;
import me.eldodebug.soar.management.nanovg.font.Icons;
import me.eldodebug.soar.management.notification.NotificationManager;
import net.minecraft.event.ClickEvent;
import net.minecraft.event.HoverEvent;
import net.minecraft.network.play.server.S02PacketChat;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatStyle;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.ResourceLocation;

public class ChatTranslateMod extends Mod {

	// todo: fix since microsoft killed their api

	private static ChatTranslateMod instance;
	
	private ComboSetting languageSetting = new ComboSetting(TranslateText.LANGUAGE, this, TranslateText.JAPANESE, new ArrayList<Option>(Arrays.asList(
			new Option(TranslateText.JAPANESE), new Option(TranslateText.ENGLISH), new Option(TranslateText.CHINESE), new Option(TranslateText.POLISH))));
	private BooleanSetting translateCommandsSetting = new BooleanSetting(TranslateText.TRANSLATE_COMMANDS, this, false);
	private BooleanSetting translateDirectMessagesSetting = new BooleanSetting(TranslateText.TRANSLATE_DIRECT_MESSAGES, this, false);
	
	public ChatTranslateMod() {
		super(Icons.TRANSLATE_24, TranslateText.CHAT_TRANSLATE, TranslateText.CHAT_TRANSLATE_DESCRIPTION, ModCategory.OTHER, "", false);
		instance = this;
	}

	@EventTarget
	public void onReceivePacket(EventReceivePacket event) {
		
		if(event.getPacket() instanceof S02PacketChat) {
			
			S02PacketChat chatPacket = (S02PacketChat)event.getPacket();
			IChatComponent component = chatPacket.getChatComponent();
			if(component == null) {
				return;
			}
			final String chatMessage = component.getUnformattedText();
            
            if(chatMessage.replaceAll(" ", "").isEmpty() || chatPacket.getType() == 2) {
            	return;
            }
            
			IChatComponent translate = new ChatComponentText(" [" + String.valueOf('\u270E') + "]").setChatStyle(new ChatStyle().setColor(EnumChatFormatting.GREEN).setChatClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, ".soarcmd translate " + chatMessage))
					.setChatHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new ChatComponentText(TranslateText.CLICK_TO_TRANSLATE.getText()))));
			final IChatComponent finalComponent = component.appendSibling(translate);
            
			event.setCancelled(true);
            
			mc.addScheduledTask(() -> {
				if(mc.ingameGUI != null) {
					mc.ingameGUI.getChatGUI().printChatMessage(finalComponent);
				}
			});
		}
	}

	private static final ResourceLocation UNAVAILABLE_ICON = new ResourceLocation("soar/UI/notification_fail_warning_image.png");

	@Override
	public void onEnable() {
		super.onEnable();
		NotificationManager notificationManager = Glide.getInstance().getNotificationManager();
		if (notificationManager != null) {
			notificationManager.post(
					TranslateText.CHAT_TRANSLATE.getText(),
					"Chat Translate is temporarily unavailable.",
					UNAVAILABLE_ICON
			);
		}
		this.setToggled(false);
	}

	public static ChatTranslateMod getInstance() {
		return instance;
	}

	public ComboSetting getLanguageSetting() {
		return languageSetting;
	}

	public BooleanSetting getTranslateCommandsSetting() {
		return translateCommandsSetting;
	}

	public BooleanSetting getTranslateDirectMessagesSetting() {
		return translateDirectMessagesSetting;
	}
}
