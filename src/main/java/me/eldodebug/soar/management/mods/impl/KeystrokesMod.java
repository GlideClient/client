package me.eldodebug.soar.management.mods.impl;

import me.eldodebug.soar.management.event.impl.EventNVG;
import me.eldodebug.soar.management.nanovg.font.Icons;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

import me.eldodebug.soar.Glide;
import me.eldodebug.soar.management.event.EventTarget;
import me.eldodebug.soar.management.event.impl.EventRender2D;
import me.eldodebug.soar.management.language.TranslateText;
import me.eldodebug.soar.management.mods.HUDMod;
import me.eldodebug.soar.management.mods.settings.impl.BooleanSetting;
import me.eldodebug.soar.management.nanovg.NanoVGManager;
import me.eldodebug.soar.management.nanovg.font.Fonts;
import me.eldodebug.soar.utils.animation.simple.SimpleAnimation;

import java.awt.*;

public class KeystrokesMod extends HUDMod {

	private BooleanSetting spaceSetting = new BooleanSetting(TranslateText.SPACE, this, true);
	private BooleanSetting unmarkedSetting = new BooleanSetting(TranslateText.UNMARKED, this, false);
	
	private SimpleAnimation[] animations = new SimpleAnimation[5];
	
	public KeystrokesMod() {
		super(Icons.KEYBOARD_24, TranslateText.KEYSTROKES, TranslateText.KEYSTROKES_DESCRIPTION, "", false);
		
	    for (int i = 0; i < 5; i++) {
	        animations[i] = new SimpleAnimation();
	    }
	}
	
	private boolean isKeyBindDown(int keyCode) {
		if(keyCode < 0) {
			int button = keyCode + 100;
			return button >= 0 && button < Mouse.getButtonCount() && Mouse.isButtonDown(button);
		}
		return keyCode > 0 && keyCode < Keyboard.KEYBOARD_SIZE && Keyboard.isKeyDown(keyCode);
	}

	private String getKeyDisplayName(int keyCode) {
		if(keyCode < 0) {
			int button = keyCode + 100;
			String name = button >= 0 ? Mouse.getButtonName(button) : null;
			return name != null ? name : ("M" + (button + 1));
		}
		String name = keyCode > 0 && keyCode < Keyboard.KEYBOARD_SIZE ? Keyboard.getKeyName(keyCode) : null;
		return name != null ? name : "";
	}

	@EventTarget
	public void onRender2D(EventNVG event) {
		boolean openGui = mc.currentScreen != null;
		
		animations[0].setAnimation(!openGui && isKeyBindDown(mc.gameSettings.keyBindForward.getKeyCode()) ? 1.0F : 0.0F, 16);
		animations[1].setAnimation(!openGui && isKeyBindDown(mc.gameSettings.keyBindLeft.getKeyCode()) ? 1.0F : 0.0F, 16);
		animations[2].setAnimation(!openGui && isKeyBindDown(mc.gameSettings.keyBindBack.getKeyCode()) ? 1.0F : 0.0F, 16);
		animations[3].setAnimation(!openGui && isKeyBindDown(mc.gameSettings.keyBindRight.getKeyCode()) ? 1.0F : 0.0F, 16);
		animations[4].setAnimation(!openGui && isKeyBindDown(mc.gameSettings.keyBindJump.getKeyCode()) ? 1.0F : 0.0F, 16);
		
		// W
		this.drawBackground(32, 0, 28, 28);
		
		// A
		this.drawBackground(0, 32, 28, 28);
		
		// S
		this.drawBackground(32, 32, 28, 28);
		
		// D
		this.drawBackground(64, 32, 28, 28);

		// W
		this.save();
		this.scale(32, 0, 28, 28, animations[0].getValue());
		this.drawHighlight(32, 0, 28, 28, 6, this.getFontColor((int) (120 * animations[0].getValue())));
		this.restore();
		
		// A
		this.save();
		this.scale(0, 32, 28, 28, animations[1].getValue());
		this.drawHighlight(0, 32, 28, 28, 6, this.getFontColor((int) (120 * animations[1].getValue())));
		this.restore();
		
		// S
		this.save();
		this.scale(32, 32, 28, 28, animations[2].getValue());
		this.drawHighlight(32, 32, 28, 28, 6, this.getFontColor((int) (120 * animations[2].getValue())));
		this.restore();
		
		// D
		this.save();
		this.scale(64, 32, 28, 28, animations[3].getValue());
		this.drawHighlight(64, 32, 28, 28, 6, this.getFontColor((int) (120 * animations[3].getValue())));
		this.restore();
		
		if(!unmarkedSetting.isToggled()) {
			this.drawCenteredText(getKeyDisplayName(mc.gameSettings.keyBindForward.getKeyCode()), 32 + (28 / 2), (28 / 2) + 1, 12, getHudFont(1));
			this.drawCenteredText(getKeyDisplayName(mc.gameSettings.keyBindLeft.getKeyCode()), 0 + (28 / 2), 32 + (28 / 2) + 1, 12, getHudFont(1));
			this.drawCenteredText(getKeyDisplayName(mc.gameSettings.keyBindBack.getKeyCode()), 32 + (28 / 2), 32 + (28 / 2) + 1, 12, getHudFont(1));
			this.drawCenteredText(getKeyDisplayName(mc.gameSettings.keyBindRight.getKeyCode()), 64 + (28 / 2), 32 + (28 / 2) + 1, 12, getHudFont(1));
		}
		
		if(spaceSetting.isToggled()) {
			
			this.drawBackground(0, 64, (28 * 3) + 8, 22);
			
			this.save();
			this.scale(0, 64, (28 * 3) + 8, 22, animations[4].getValue());
			this.drawHighlight(0, 64, (28 * 3) + 8, 22, 6, this.getFontColor((int) (120 * animations[4].getValue())));
			this.restore();
			
			if(!unmarkedSetting.isToggled()) {
				this.drawRoundedRect(10, 74F, (26 * 3) - 6, 2, 1);
			}
		}
		
		this.setWidth(28 * 3 + 8);
		this.setHeight(spaceSetting.isToggled() ? 64 + 22 : 32 + 28);
	}
	private void drawHighlight(float addX, float addY, float width, float height, float radius, Color color){
		boolean rect = InternalSettingsMod.getInstance().getModThemeSetting().getOption().getTranslate().equals(TranslateText.RECT);
		if (!rect) this.drawRoundedRect(addX, addY, width, height, radius, color); else  this.drawRect(addX, addY, width, height, color);
	}
}
