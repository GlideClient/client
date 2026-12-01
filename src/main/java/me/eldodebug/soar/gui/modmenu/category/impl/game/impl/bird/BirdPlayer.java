package me.eldodebug.soar.gui.modmenu.category.impl.game.impl.bird;

import me.eldodebug.soar.gui.modmenu.category.impl.game.GameScene;
import me.eldodebug.soar.management.nanovg.NanoVGManager;

public class BirdPlayer {

	private static final float GRAVITY = 720.0F;
	private static final float JUMP_VELOCITY = -220.0F;
	private static final float MAX_FALL_SPEED = 360.0F;
	private static final float SIZE = 18.0F;
	private static final float HALF_SIZE = SIZE * 0.5F;
	private static final float HITBOX_INSET = 2.5F;
	private static final float FLAP_TILT_RAD = (float) Math.toRadians(-26.0);

	public float posX, posY, motionY, rotationPitch;
	private float flapTime, bobPhase;

	public void resetIdle(int sceneX, int sceneW, float playableH) {
		posX = sceneX + Math.max(44.0F, sceneW * 0.22F);
		posY = playableH * 0.5F;
		motionY = 0.0F;
		rotationPitch = 0.0F;
		flapTime = 0.0F;
		bobPhase = 0.0F;
	}

	public void resetStart(int sceneX, int sceneW, float playableH) {
		posX = sceneX + Math.max(44.0F, sceneW * 0.22F);
		posY = playableH * 0.5F;
		motionY = JUMP_VELOCITY;
		rotationPitch = FLAP_TILT_RAD;
		flapTime = 0.0F;
	}

	public void flap() {
		motionY = JUMP_VELOCITY;
	}

	public void updateIdle(int sceneX, int sceneW, float playableH, float dt) {
		bobPhase += dt * 4.5F;
		flapTime += dt;
		posX = sceneX + Math.max(44.0F, sceneW * 0.22F);
		posY = playableH * 0.5F + (float) Math.sin(bobPhase) * 5.0F;
		rotationPitch = (float) Math.cos(bobPhase) * 0.12F;
	}

	public boolean onUpdate(float playableH, float dt) {
		motionY = Math.min(MAX_FALL_SPEED, motionY + GRAVITY * dt);
		posY += motionY * dt;
		flapTime += dt;

		if (posY < HALF_SIZE) {
			posY = HALF_SIZE;
			if (motionY < 0.0F) {
				motionY = 0.0F;
			}
		}

		rotationPitch = GameScene.anim(rotationPitch, motionY < 0.0F ? FLAP_TILT_RAD : (float) Math.toRadians(-26.0 + Math.min(1.0F, motionY / MAX_FALL_SPEED) * 96.0), 12.0F, dt);

		if (posY + HALF_SIZE - HITBOX_INSET >= playableH) {
			posY = playableH - HALF_SIZE + HITBOX_INSET;
			return true;
		}
		return false;
	}

	public void renderBird(NanoVGManager nvg, int sceneY, BirdSkin skin) {
		float drawX = posX - HALF_SIZE;
		float drawY = sceneY + posY - HALF_SIZE;

		nvg.save();
		nvg.rotate(drawX + 2.0F, drawY + 2.5F, SIZE, SIZE, rotationPitch);
		nvg.drawImage(skin.birdShadow, drawX + 2.0F, drawY + 2.5F, SIZE, SIZE);
		nvg.restore();

		nvg.save();
		nvg.rotate(drawX, drawY, SIZE, SIZE, rotationPitch);
		nvg.drawImage(skin.getBirdFrame((int) (flapTime * 10.0F)), drawX, drawY, SIZE, SIZE);
		nvg.restore();
	}

	public float getHitLeft() {
		return posX - HALF_SIZE + HITBOX_INSET;
	}

	public float getHitRight() {
		return posX + HALF_SIZE - HITBOX_INSET;
	}

	public float getHitTop(int sceneY) {
		return sceneY + posY - HALF_SIZE + HITBOX_INSET;
	}

	public float getHitBottom(int sceneY) {
		return sceneY + posY + HALF_SIZE - HITBOX_INSET;
	}
}
