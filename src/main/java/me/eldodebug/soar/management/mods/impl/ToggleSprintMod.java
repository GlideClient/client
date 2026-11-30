package me.eldodebug.soar.management.mods.impl;

import me.eldodebug.soar.management.event.impl.EventNVG;
import me.eldodebug.soar.management.nanovg.font.Icons;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

import me.eldodebug.soar.management.event.EventTarget;
import me.eldodebug.soar.management.event.impl.EventRender2D;
import me.eldodebug.soar.management.event.impl.EventTick;
import me.eldodebug.soar.management.event.impl.EventUpdate;
import me.eldodebug.soar.management.language.TranslateText;
import me.eldodebug.soar.management.mods.SimpleHUDMod;
import me.eldodebug.soar.management.mods.settings.impl.BooleanSetting;
import net.minecraft.client.settings.KeyBinding;

public class ToggleSprintMod extends SimpleHUDMod {

	private BooleanSetting hudSetting = new BooleanSetting(TranslateText.HUD, this, true);
	private BooleanSetting alwaysSetting = new BooleanSetting(TranslateText.ALWAYS, this, false);

	private long startTime;
	private boolean wasDown;
	
	private State state;
	
	public ToggleSprintMod() {
		super(Icons.PERSON_ARROW_RIGHT_24, TranslateText.TOGGLE_SPRINT, TranslateText.TOGGLE_SPRINT_DESCRIPTION, "", false);
	}
	
	@Override
	public void setup() {
		state = State.WALK;
	}

	@EventTarget
	public void onRender2D(EventNVG event) {
		
		if(hudSetting.isToggled()) {
			this.draw();
		}
		
		this.setDraggable(hudSetting.isToggled());
	}
	
	@EventTarget
	public void onUpdate(EventUpdate event) {
		KeyBinding.setKeyBindState(mc.gameSettings.keyBindSprint.getKeyCode(), state.equals(State.HELD) || state.equals(State.TOGGLED) || alwaysSetting.isToggled());
	}
	
	@EventTarget
	public void onTick(EventTick event) {
		if(mc.thePlayer == null) {
			return;
		}
		
		int keyCode = mc.gameSettings.keyBindSprint.getKeyCode();
		boolean down;
		if(keyCode < 0) {
			int button = keyCode + 100;
			down = button >= 0 && button < Mouse.getButtonCount() && Mouse.isButtonDown(button);
		} else {
			down = keyCode > 0 && keyCode < Keyboard.KEYBOARD_SIZE && Keyboard.isKeyDown(keyCode);
		}
		
		if(alwaysSetting.isToggled() || mc.currentScreen != null) {
			return;
		}
		
		if(down) {
			if(!wasDown) {
				
				startTime = System.currentTimeMillis();
				
				if(state.equals(State.TOGGLED)) {
					state = State.HELD;
				}else {
					state = State.TOGGLED;
				}
			}else if((System.currentTimeMillis() - startTime) > 250) {
				state = State.HELD;
			}
		}else if(state.equals(State.HELD) && mc.thePlayer.isSprinting()) {
			state = State.VANILLA;
		}else if((state.equals(State.VANILLA) || state.equals(State.HELD)) && !mc.thePlayer.isSprinting()) {
			state = State.WALK;
		}
		
		wasDown = down;
	}
	
	@Override
	public String getText() {
		
		String prefix = "Sprinting";
		
		if(alwaysSetting.isToggled()) {
			return prefix + " (Always)";
		}
		
		if(state.equals(State.WALK)) {
			return "Walking";
		}
		
		return prefix + " (" + state.name + ")";
	}
	
	private  enum State {
		WALK("Walking"), VANILLA("Vanilla"), HELD("Key Held"), TOGGLED("Toggled");
		
		private String name;
		
		private State(String name) {
			this.name = name;
		}
	}
}
