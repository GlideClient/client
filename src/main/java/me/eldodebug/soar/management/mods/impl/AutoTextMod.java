package me.eldodebug.soar.management.mods.impl;

import me.eldodebug.soar.management.nanovg.font.Icons;
import org.lwjgl.input.Keyboard;

import me.eldodebug.soar.management.event.EventTarget;
import me.eldodebug.soar.management.event.impl.EventKey;
import me.eldodebug.soar.management.language.TranslateText;
import me.eldodebug.soar.management.mods.Mod;
import me.eldodebug.soar.management.mods.ModCategory;
import me.eldodebug.soar.management.mods.settings.impl.KeybindSetting;
import me.eldodebug.soar.management.mods.settings.impl.TextSetting;

public class AutoTextMod extends Mod {

	private KeybindSetting text1KeybindSetting = new KeybindSetting(TranslateText.TEXT_1_KEY, this, Keyboard.KEY_NONE);
	private TextSetting text1Setting = new TextSetting(TranslateText.TEXT_1, this, "");
	private KeybindSetting text2KeybindSetting = new KeybindSetting(TranslateText.TEXT_2_KEY, this, Keyboard.KEY_NONE);
	private TextSetting text2Setting = new TextSetting(TranslateText.TEXT_2, this, "");
	private KeybindSetting text3KeybindSetting = new KeybindSetting(TranslateText.TEXT_3_KEY, this, Keyboard.KEY_NONE);
	private TextSetting text3Setting = new TextSetting(TranslateText.TEXT_3, this, "");
	
	public AutoTextMod() {
		super(Icons.TEXT_ADD_T_24,TranslateText.AUTO_TEXT, TranslateText.AUTO_TEXT_DESCRIPTION, ModCategory.PLAYER,"messagetexthotkeymacro", false);
	}

	@EventTarget
	public void onKey(EventKey event) {
		int keyCode = event.getKeyCode();
		if(keyCode == Keyboard.KEY_NONE || mc.thePlayer == null) {
			return;
		}
		
		if(keyCode == text1KeybindSetting.getKeyCode() && !text1Setting.getText().isEmpty()) {
			mc.thePlayer.sendChatMessage(text1Setting.getText());
		}
		
		if(keyCode == text2KeybindSetting.getKeyCode() && !text2Setting.getText().isEmpty()) {
			mc.thePlayer.sendChatMessage(text2Setting.getText());
		}
		
		if(keyCode == text3KeybindSetting.getKeyCode() && !text3Setting.getText().isEmpty()) {
			mc.thePlayer.sendChatMessage(text3Setting.getText());
		}
	}
}
