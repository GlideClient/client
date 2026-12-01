package me.eldodebug.soar.gui.modmenu.category.impl.game.impl;

import org.lwjgl.input.Keyboard;

import me.eldodebug.soar.Glide;
import me.eldodebug.soar.gui.modmenu.category.impl.GamesCategory;
import me.eldodebug.soar.gui.modmenu.category.impl.game.GameScene;
import me.eldodebug.soar.gui.modmenu.category.impl.game.impl.bird.BirdOverlays;
import me.eldodebug.soar.gui.modmenu.category.impl.game.impl.bird.BirdPlayer;
import me.eldodebug.soar.gui.modmenu.category.impl.game.impl.bird.BirdSkin;
import me.eldodebug.soar.gui.modmenu.category.impl.game.impl.bird.PipeManager;
import me.eldodebug.soar.management.color.palette.ColorType;
import me.eldodebug.soar.management.nanovg.NanoVGManager;
import me.eldodebug.soar.management.nanovg.font.LegacyIcon;
import me.eldodebug.soar.utils.mouse.MouseUtils;

public class BirdScene extends GameScene {

	private static final float MAX_DELTA_TIME = 0.05F;
	private static final float GROUND_HEIGHT = 16.0F;
	private static final float GROUND_TILE_WIDTH = 64.0F;
	private static final long RESTART_COOLDOWN_MS = 400L;

	private final BirdPlayer player = new BirdPlayer();
	private final PipeManager pipes = new PipeManager();
	private final BirdOverlays overlays = new BirdOverlays();

	private BirdSkin currentSkin = BirdSkin.DEFAULT;

	private int posX, posY, width, height;
	private int score, bestScore, prevBest;
	private boolean isNewBest, isStarted, isDead;
	private long deathTime, lastFrameNanos;
	private float groundOffset;

	public BirdScene(GamesCategory parent) {
		super(parent, "Flappy Glide", "A classic, ruined by breadcat </3", LegacyIcon.PLAY);
	}

	public BirdSkin getSkin() {
		return currentSkin;
	}

	public void setSkin(BirdSkin skin) {
		if (skin != null) {
			currentSkin = skin;
		}
	}

	@Override
	public void initGui() {
		updateBounds();
		lastFrameNanos = System.nanoTime();
		if (!isStarted && !isDead) {
			player.resetIdle(posX, width, height - GROUND_HEIGHT);
		}
	}

	private void updateBounds() {
		posX = this.getX();
		posY = this.getY();
		width = this.getWidth();
		height = this.getHeight();
	}

	private float nextDeltaTime() {
		long now = System.nanoTime();
		if (lastFrameNanos == 0L) {
			lastFrameNanos = now;
			return 0.0F;
		}
		float dt = (now - lastFrameNanos) / 1_000_000_000.0F;
		lastFrameNanos = now;
		return Math.max(0.0F, Math.min(dt, MAX_DELTA_TIME));
	}

	@Override
	public void drawScreen(int mouseX, int mouseY, float partialTicks) {
		updateBounds();
		float dt = nextDeltaTime();

		NanoVGManager nvg = Glide.getInstance().getNanoVGManager();

		onUpdate(dt);

		nvg.save();
		nvg.scissor(posX, posY, width, height);
		nvg.drawImage(currentSkin.background, posX, posY, width, height);

		if (isStarted || isDead) {
			pipes.renderPipes(nvg, posX, posY, width, posY + height - GROUND_HEIGHT, currentSkin);
			renderGround(nvg);
			player.renderBird(nvg, posY, currentSkin);
			if (isStarted) {
				overlays.renderHud(nvg, posX, posY, width, score, prevBest);
			}
		} else {
			renderGround(nvg);
			player.updateIdle(posX, width, height - GROUND_HEIGHT, dt);
			player.renderBird(nvg, posY, currentSkin);
		}

		if (isDead) {
			overlays.renderDeathFlash(nvg, posX, posY, width, height, deathTime);
			overlays.renderDeathOverlay(nvg, posX, posY, width, height, GROUND_HEIGHT, score, bestScore, isNewBest, (System.currentTimeMillis() - deathTime >= RESTART_COOLDOWN_MS), mouseX, mouseY, currentSkin);
		} else {
			overlays.updateStartOverlay(isStarted, dt);
			if (overlays.isStartVisible()) {
				overlays.renderStartOverlay(nvg, posX, posY, width, height, GROUND_HEIGHT, currentSkin);
			}
		}

		nvg.restore();
		nvg.drawOutlineRoundedRect(posX, posY, width, height, 10, 8, Glide.getInstance().getColorManager().getPalette().getBackgroundColor(ColorType.NORMAL));
	}

	private void onUpdate(float dt) {
		if (!isStarted) {
			if (!isDead) {
				groundOffset = (groundOffset + PipeManager.BASE_SPEED * 0.5F * dt) % GROUND_TILE_WIDTH;
			}
			return;
		}

		float playableH = height - GROUND_HEIGHT;
		pipes.onUpdate(posX, width, playableH, score, dt);
		groundOffset = (groundOffset + pipes.moveSpeed * dt) % GROUND_TILE_WIDTH;

		if (player.onUpdate(playableH, dt)) {
			onDeath();
			return;
		}

		int gained = pipes.collectPoints(player);
		if (gained > 0) {
			score += gained;
			if (score > bestScore) {
				bestScore = score;
				isNewBest = true;
			}
		}

		if (pipes.checkCollision(player, posY)) {
			onDeath();
		}
	}

	private void renderGround(NanoVGManager nvg) {
		for (float gx = posX - groundOffset; gx < posX + width + GROUND_TILE_WIDTH; gx += GROUND_TILE_WIDTH) {
			nvg.drawImage(currentSkin.ground, gx, posY + height - GROUND_HEIGHT, GROUND_TILE_WIDTH, GROUND_HEIGHT);
		}
	}

	@Override
	public void mouseClicked(int mouseX, int mouseY, int mouseButton) {
		if (mouseButton != 0) {
			return;
		}
		if (isDead) {
			if (overlays.isPlayHovered(mouseX, mouseY)) {
				onFlap();
			} else if (overlays.isExitHovered(mouseX, mouseY)) {
				isDead = false;
				isStarted = false;
				overlays.resetStartOverlay();
				getParent().exitCurrentScene();
			}
			return;
		}
		if (MouseUtils.isInside(mouseX, mouseY, posX, posY, width, height)) {
			onFlap();
		}
	}

	@Override
	public void keyTyped(char typedChar, int keyCode) {
		switch (keyCode) {
			case Keyboard.KEY_SPACE:
			case Keyboard.KEY_UP:
			case Keyboard.KEY_W:
			case Keyboard.KEY_RETURN:
				onFlap();
				break;
		}
	}

	private void onDeath() {
		deathTime = System.currentTimeMillis();
		isDead = true;
		isStarted = false;
	}

	private void onFlap() {
		if (!isStarted) {
			if (isDead && (System.currentTimeMillis() - deathTime < RESTART_COOLDOWN_MS)) {
				return;
			}
			startGame();
		} else {
			player.flap();
		}
	}

	private void startGame() {
		float playableH = Math.max(120.0F, height - GROUND_HEIGHT);
		pipes.reset(posX, width, playableH);
		prevBest = bestScore;
		score = 0;
		isNewBest = false;
		player.resetStart(posX, width, playableH);
		isDead = false;
		isStarted = true;
		lastFrameNanos = System.nanoTime();
	}
}
