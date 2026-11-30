package me.eldodebug.soar.management.mods.impl;

import me.eldodebug.soar.management.event.EventTarget;
import me.eldodebug.soar.management.event.impl.*;
import me.eldodebug.soar.management.language.TranslateText;
import me.eldodebug.soar.management.mods.HUDMod;
import me.eldodebug.soar.management.mods.impl.rearview.RearviewCamera;
import me.eldodebug.soar.management.mods.settings.impl.BooleanSetting;
import me.eldodebug.soar.management.mods.settings.impl.NumberSetting;
import me.eldodebug.soar.management.nanovg.font.Icons;
import me.eldodebug.soar.utils.TimerUtils;

public class RearviewMod extends HUDMod {

	private RearviewCamera rearviewCamera;
	private TimerUtils timer = new TimerUtils();
	
	private NumberSetting rearviewWidthSetting = new NumberSetting(TranslateText.WIDTH, this, 190, 10, 500, true);
	private NumberSetting rearviewHeightSetting = new NumberSetting(TranslateText.HEIGHT, this, 100, 10, 500, true);
	private NumberSetting fpsSetting = new NumberSetting(TranslateText.FPS, this, 60, 1, 120, true);
	private NumberSetting fovSetting = new NumberSetting(TranslateText.FOV, this, 70, 30, 120, true);
	private BooleanSetting lockCameraSetting = new BooleanSetting(TranslateText.LOCK_CAMERA, this, true);
	private NumberSetting alphaSetting = new NumberSetting(TranslateText.ALPHA, this, 1.0F, 0.0F, 1.0F, false);
	
	public RearviewMod() {
		super(Icons.EYE_TRACKING_24, TranslateText.REARVIEW, TranslateText.REARVIEW_DESCRIPTION, "", true);
	}

	private RearviewCamera getOrCreateCamera() {
		if(rearviewCamera == null) {
			rearviewCamera = new RearviewCamera();
		}
		return rearviewCamera;
	}

	@Override
	public void onDisable() {
		super.onDisable();
		if(rearviewCamera != null) {
			RearviewCamera camera = rearviewCamera;
			rearviewCamera = null;
			mc.addScheduledTask(camera::dispose);
		}
	}

	@EventTarget
	public void onRenderTick(EventRenderTick event) {
		if(mc.theWorld != null) {
			if(timer.delay((long) (1000 / fpsSetting.getValue()))) {
				getOrCreateCamera().updateMirror();
				timer.reset();
			}
		}
	}
	
	@EventTarget
	public void onRender2D(EventNVG event) {
		RearviewCamera camera = getOrCreateCamera();
		int width = (int) (rearviewWidthSetting.getValueInt() * this.getScale());
		int height = (int) (rearviewHeightSetting.getValueInt() * this.getScale());
		
		camera.setFov(fovSetting.getValueFloat());
		camera.setLockCamera(lockCameraSetting.isToggled());
		
		event.renderer().drawShadow(this.getX(), this.getY(), width, height, 6 * this.getScale());
		event.renderer().drawRoundedImage(camera.getTexture(), this.getX(), this.getY() + height, width, -height, 6 * this.getScale(), alphaSetting.getValueFloat());
		
		this.setWidth((int) (width / this.getScale()));
		this.setHeight((int) (height / this.getScale()));
	}
	
	@EventTarget
	public void onFireOverlay(EventFireOverlay event) {
		if(rearviewCamera != null && rearviewCamera.isRecording()) {
			event.setCancelled(true);
		}
	}
	
	@EventTarget
	public void onWaterOverlay(EventWaterOverlay event) {
		if(rearviewCamera != null && rearviewCamera.isRecording()) {
			event.setCancelled(true);
		}
	}
	
	@EventTarget
	public void onHurtCamera(EventHurtCamera event) {
        if (rearviewCamera != null && rearviewCamera.isRecording()) {
    		event.setIntensity(0);
        }
	}
	
	@EventTarget
	public void onRenderPumpkinOverlay(EventRenderPumpkinOverlay event) {
		if(rearviewCamera != null && rearviewCamera.isRecording()) {
			event.setCancelled(true);
		}
	}
}
