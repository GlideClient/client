package me.eldodebug.soar.gui.modmenu.category.impl.game.impl.bird;

import java.awt.Color;

import me.eldodebug.soar.management.nanovg.NanoVGManager;
import me.eldodebug.soar.management.nanovg.font.Fonts;
import me.eldodebug.soar.utils.mouse.MouseUtils;

public class BirdOverlays {

	private static final Color GOLD_COLOR = new Color(255, 208, 46);
	private static final Color HUD_SHADOW = new Color(0, 0, 0, 140);
	private static final Color OVERLAY_SCRIM = new Color(0, 0, 0, 130);
	private static final Color TITLE_SHADOW = new Color(0, 0, 0, 170);
	private static final Color TITLE_COLOR = new Color(255, 72, 88);
	private static final Color LABEL_SHADOW = new Color(0, 0, 0, 110);
	private static final Color LABEL_COLOR = new Color(255, 255, 255, 210);

	private static final float TITLE_W = 140.0F;
	private static final float TITLE_H = TITLE_W * (55.0F / 161.0F);
	private static final float CARD_W = 124.0F;
	private static final float CARD_H = 74.0F;
	private static final float STAR_W = 44.0F;
	private static final float STAR_H = STAR_W * (238.0F / 246.0F);
	private static final float BTN_W = 58.0F;
	private static final float BTN_H = 29.0F;
	private static final float BTN_GAP = 8.0F;
	private static final long DEATH_FLASH_MS = 180L;

	private float startExitProgress = 0.0F;
	private float playBtnX, playBtnY, exitBtnX, exitBtnY;

	private int cachedPromptAlpha = 255;
	private Color cachedPromptColor = Color.WHITE;
	private Color cachedPromptShadow = OVERLAY_SCRIM;
	private int cachedFlashAlpha = -1;
	private Color cachedFlashColor = Color.WHITE;

	public void resetStartOverlay() {
		startExitProgress = 0.0F;
	}

	public void updateStartOverlay(boolean isStarted, float dt) {
		if (isStarted && startExitProgress < 1.0F) {
			startExitProgress = Math.min(1.0F, startExitProgress + dt * 2.8F);
		}
	}

	public boolean isStartVisible() {
		return startExitProgress < 1.0F;
	}

	public void renderHud(NanoVGManager nvg, int x, int y, int width, int score, int prevBest) {
		String text = String.valueOf(score);
		nvg.drawCenteredText(text, x + (width * 0.5F) + 1.0F, y + 19.0F, HUD_SHADOW, 18.0F, Fonts.SEMIBOLD);
		nvg.drawCenteredText(text, x + (width * 0.5F), y + 18.0F, (prevBest > 0 && score > prevBest) ? GOLD_COLOR : Color.WHITE, 18.0F, Fonts.SEMIBOLD);
	}

	public void renderStartOverlay(NanoVGManager nvg, int x, int y, int width, int height, float groundH, BirdSkin skin) {
		float cx = x + (width * 0.5F);
		float ease = startExitProgress * startExitProgress * startExitProgress;

		nvg.drawImage(skin.title, cx - (TITLE_W * 0.5F), (y + 18.0F) - (TITLE_H + 36.0F) * ease, TITLE_W, TITLE_H);

		float promptY = (y + (height - groundH) - 16.0F) + (groundH + 28.0F) * ease;
		int alpha = Math.max(0, Math.min(255, (int) ((1.0F - startExitProgress) * 255.0F)));
		if (alpha != cachedPromptAlpha) {
			cachedPromptAlpha = alpha;
			cachedPromptColor = new Color(255, 255, 255, alpha);
			cachedPromptShadow = new Color(0, 0, 0, Math.min(130, (int) (alpha * (130.0F / 255.0F))));
		}
		nvg.drawCenteredText("Press SPACE or CLICK to start!", cx + 0.8F, promptY + 0.8F, cachedPromptShadow, 8.5F, Fonts.MEDIUM);
		nvg.drawCenteredText("Press SPACE or CLICK to start!", cx, promptY, cachedPromptColor, 8.5F, Fonts.MEDIUM);
	}

	public void renderDeathFlash(NanoVGManager nvg, int x, int y, int width, int height, long deathTime) {
		long elapsed = System.currentTimeMillis() - deathTime;
		if (elapsed < DEATH_FLASH_MS) {
			int alpha = (int) ((1.0F - (elapsed / (float) DEATH_FLASH_MS)) * 120.0F);
			if (alpha != cachedFlashAlpha) {
				cachedFlashAlpha = alpha;
				cachedFlashColor = new Color(255, 255, 255, alpha);
			}
			nvg.drawRect(x, y, width, height, cachedFlashColor);
		}
	}

	public void renderDeathOverlay(NanoVGManager nvg, int x, int y, int width, int height, float groundH, int score, int bestScore, boolean isNewBest, boolean canRestart, int mouseX, int mouseY, BirdSkin skin) {
		nvg.drawRect(x, y, width, height, OVERLAY_SCRIM);

		float cx = x + (width * 0.5F);
		float cardX = cx - (CARD_W * 0.5F);
		float cardY = y + ((height - groundH) * 0.5F) - (CARD_H * 0.5F) + 2.0F;

		nvg.drawCenteredText("Game Over", cx + 1.5F, (cardY - 18.0F) + 1.5F, TITLE_SHADOW, 24.0F, Fonts.BANGERS);
		nvg.drawCenteredText("Game Over", cx, cardY - 18.0F, TITLE_COLOR, 24.0F, Fonts.BANGERS);

		nvg.drawImage(skin.scoreCard, cardX, cardY, CARD_W, CARD_H);
		nvg.drawImage(isNewBest ? skin.highScoreStar : skin.highScoreStarBlank, cardX + 34.0F - (STAR_W * 0.5F), cardY + ((CARD_H - STAR_H) * 0.5F), STAR_W, STAR_H);

		float rightX = cardX + 90.0F;
		String bestStr = String.valueOf(bestScore);
		String scoreStr = String.valueOf(score);

		nvg.drawCenteredText("Best", rightX + 0.6F, cardY + 17.6F, LABEL_SHADOW, 8.0F, Fonts.MEDIUM);
		nvg.drawCenteredText("Best", rightX, cardY + 17.0F, LABEL_COLOR, 8.0F, Fonts.MEDIUM);
		nvg.drawCenteredText(bestStr, rightX + 0.8F, cardY + 29.8F, LABEL_SHADOW, 14.0F, Fonts.SEMIBOLD);
		nvg.drawCenteredText(bestStr, rightX, cardY + 29.0F, Color.WHITE, 14.0F, Fonts.SEMIBOLD);

		nvg.drawCenteredText("Score", rightX + 0.6F, cardY + 46.6F, LABEL_SHADOW, 8.0F, Fonts.MEDIUM);
		nvg.drawCenteredText("Score", rightX, cardY + 46.0F, LABEL_COLOR, 8.0F, Fonts.MEDIUM);
		nvg.drawCenteredText(scoreStr, rightX + 0.8F, cardY + 58.8F, LABEL_SHADOW, 14.0F, Fonts.SEMIBOLD);
		nvg.drawCenteredText(scoreStr, rightX, cardY + 58.0F, isNewBest ? GOLD_COLOR : Color.WHITE, 14.0F, Fonts.SEMIBOLD);

		exitBtnX = cx - ((BTN_W * 2.0F + BTN_GAP) * 0.5F);
		exitBtnY = cardY + CARD_H + 10.0F;
		playBtnX = exitBtnX + BTN_W + BTN_GAP;
		playBtnY = exitBtnY;

		nvg.drawImage(skin.exitButton, exitBtnX, exitBtnY + (isExitHovered(mouseX, mouseY) ? -1.0F : 0.0F), BTN_W, BTN_H);
		nvg.drawImage(skin.playButton, playBtnX, playBtnY + ((canRestart && isPlayHovered(mouseX, mouseY)) ? -1.0F : 0.0F), BTN_W, BTN_H);
	}

	public boolean isPlayHovered(int mouseX, int mouseY) {
		return MouseUtils.isInside(mouseX, mouseY, playBtnX, playBtnY, BTN_W, BTN_H);
	}

	public boolean isExitHovered(int mouseX, int mouseY) {
		return MouseUtils.isInside(mouseX, mouseY, exitBtnX, exitBtnY, BTN_W, BTN_H);
	}
}
