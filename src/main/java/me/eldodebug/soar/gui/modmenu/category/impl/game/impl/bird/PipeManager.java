package me.eldodebug.soar.gui.modmenu.category.impl.game.impl.bird;

import java.util.Random;

import me.eldodebug.soar.management.nanovg.NanoVGManager;

public class PipeManager {

	public static final float BASE_SPEED = 100.0F;
	private static final float MAX_SPEED = 165.0F;
	private static final float SPEED_PER_POINT = 2.2F;

	private static final float PIPE_WIDTH = 30.0F;
	private static final float PIPE_CAP_WIDTH = 34.0F;
	private static final float PIPE_CAP_OVERHANG = (PIPE_CAP_WIDTH - PIPE_WIDTH) * 0.5F;
	private static final float PIPE_CAP_HEIGHT = 12.0F;
	private static final float PIPE_GAP_HEIGHT = 74.0F;
	private static final float PIPE_SPACING = 150.0F;
	private static final int PIPE_COUNT = 4;

	private static final Random rand = new Random();

	private static class Pipe {
		float posX, gapTop;
		boolean scored;
	}

	private final Pipe[] pipes = new Pipe[PIPE_COUNT];
	public float moveSpeed = BASE_SPEED;

	public PipeManager() {
		for (int i = 0; i < PIPE_COUNT; i++) {
			pipes[i] = new Pipe();
		}
	}

	public void reset(int sceneX, int sceneW, float playableH) {
		for (int i = 0; i < PIPE_COUNT; i++) {
			pipes[i].posX = (sceneX + sceneW + 40.0F) + i * PIPE_SPACING;
			pipes[i].gapTop = nextGapTop(playableH);
			pipes[i].scored = false;
		}
		moveSpeed = BASE_SPEED;
	}

	public void onUpdate(int sceneX, int sceneW, float playableH, int score, float dt) {
		moveSpeed = Math.min(MAX_SPEED, BASE_SPEED + score * SPEED_PER_POINT);

		float rightmostX = sceneX;
		for (int i = 0; i < PIPE_COUNT; i++) {
			if (pipes[i].posX > rightmostX) {
				rightmostX = pipes[i].posX;
			}
		}

		for (int i = 0; i < PIPE_COUNT; i++) {
			Pipe pipe = pipes[i];
			pipe.posX -= moveSpeed * dt;
			if (pipe.posX + PIPE_CAP_WIDTH < sceneX) {
				pipe.posX = Math.max(rightmostX, sceneX + sceneW) + PIPE_SPACING;
				rightmostX = pipe.posX;
				pipe.gapTop = nextGapTop(playableH);
				pipe.scored = false;
			}
		}
	}

	public int collectPoints(BirdPlayer player) {
		int gained = 0;
		for (int i = 0; i < PIPE_COUNT; i++) {
			if (!pipes[i].scored && pipes[i].posX + (PIPE_WIDTH * 0.5F) < player.posX) {
				pipes[i].scored = true;
				gained++;
			}
		}
		return gained;
	}

	public boolean checkCollision(BirdPlayer player, int sceneY) {
		float hitLeft = player.getHitLeft();
		float hitRight = player.getHitRight();
		float hitTop = player.getHitTop(sceneY);
		float hitBottom = player.getHitBottom(sceneY);

		for (int i = 0; i < PIPE_COUNT; i++) {
			Pipe pipe = pipes[i];
			if (hitRight > pipe.posX && hitLeft < pipe.posX + PIPE_WIDTH) {
				if (hitTop < (sceneY + pipe.gapTop) || hitBottom > (sceneY + pipe.gapTop + PIPE_GAP_HEIGHT)) {
					return true;
				}
			}
		}
		return false;
	}

	public void renderPipes(NanoVGManager nvg, int sceneX, int sceneY, int sceneW, float playableBottom, BirdSkin skin) {
		for (int i = 0; i < PIPE_COUNT; i++) {
			Pipe pipe = pipes[i];
			if (pipe.posX + PIPE_CAP_WIDTH < sceneX || pipe.posX - 2.0F > sceneX + sceneW) {
				continue;
			}

			float capX = pipe.posX - PIPE_CAP_OVERHANG;

			if (pipe.gapTop > 0.0F) {
				if (pipe.gapTop > PIPE_CAP_HEIGHT) {
					nvg.drawImage(skin.pipeBody, pipe.posX, sceneY, PIPE_WIDTH, (pipe.gapTop - PIPE_CAP_HEIGHT) + 1.0F);
				}
				nvg.drawImage(skin.pipeCap, capX, sceneY + pipe.gapTop - PIPE_CAP_HEIGHT, PIPE_CAP_WIDTH, PIPE_CAP_HEIGHT);
			}

			float bottomY = sceneY + pipe.gapTop + PIPE_GAP_HEIGHT;
			float bottomH = Math.max(0.0F, playableBottom - bottomY);
			if (bottomH > 0.0F) {
				if (bottomH > PIPE_CAP_HEIGHT) {
					nvg.drawImage(skin.pipeBody, pipe.posX, (bottomY + PIPE_CAP_HEIGHT) - 1.0F, PIPE_WIDTH, (bottomH - PIPE_CAP_HEIGHT) + 1.0F);
				}
				nvg.drawImage(skin.pipeCap, capX, bottomY, PIPE_CAP_WIDTH, Math.min(PIPE_CAP_HEIGHT, bottomH));
			}
		}
	}

	private float nextGapTop(float playableH) {
		float margin = Math.max(22.0F, PIPE_CAP_HEIGHT + 10.0F);
		return margin + rand.nextFloat() * Math.max(0.0F, playableH - PIPE_GAP_HEIGHT - margin * 2.0F);
	}
}
