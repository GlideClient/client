package me.eldodebug.soar.gui.modmenu.category.impl.game.impl.bird;

import net.minecraft.util.ResourceLocation;

public class BirdSkin {

	public static final BirdSkin DEFAULT = fromFolder("default", "Default", "soar/games/bird");

	public final String id, displayName;
	public final ResourceLocation birdUp, birdMid, birdDown, birdShadow;
	public final ResourceLocation pipeCap, pipeBody, ground, background;
	public final ResourceLocation playButton, exitButton, scoreCard, highScoreStar, highScoreStarBlank, title;

	public BirdSkin(String id, String displayName, ResourceLocation birdUp, ResourceLocation birdMid, ResourceLocation birdDown, ResourceLocation birdShadow, ResourceLocation pipeCap, ResourceLocation pipeBody, ResourceLocation ground, ResourceLocation background, ResourceLocation playButton, ResourceLocation exitButton, ResourceLocation scoreCard, ResourceLocation highScoreStar, ResourceLocation highScoreStarBlank, ResourceLocation title) {
		this.id = id;
		this.displayName = displayName;
		this.birdUp = birdUp;
		this.birdMid = birdMid;
		this.birdDown = birdDown;
		this.birdShadow = birdShadow;
		this.pipeCap = pipeCap;
		this.pipeBody = pipeBody;
		this.ground = ground;
		this.background = background;
		this.playButton = playButton;
		this.exitButton = exitButton;
		this.scoreCard = scoreCard;
		this.highScoreStar = highScoreStar;
		this.highScoreStarBlank = highScoreStarBlank;
		this.title = title;
	}

	public static BirdSkin fromFolder(String id, String displayName, String basePath) {
		String dir = basePath.endsWith("/") ? basePath : (basePath + "/");
		return new BirdSkin(id, displayName, new ResourceLocation(dir + "bird_up.png"), new ResourceLocation(dir + "bird_mid.png"), new ResourceLocation(dir + "bird_down.png"), new ResourceLocation(dir + "shadow_bird.png"), new ResourceLocation(dir + "pipe_cap.png"), new ResourceLocation(dir + "pipe_body.png"), new ResourceLocation(dir + "ground.png"), new ResourceLocation(dir + "background.png"), new ResourceLocation(dir + "play_button.png"), new ResourceLocation(dir + "exit_button.png"), new ResourceLocation(dir + "rectangle_background.png"), new ResourceLocation(dir + "high_score_star_text.png"), new ResourceLocation(dir + "high_score_star_blank.png"), new ResourceLocation(dir + "title.png"));
	}

	public BirdSkin withBirdSprites(String id, String displayName, ResourceLocation birdUp, ResourceLocation birdMid, ResourceLocation birdDown, ResourceLocation birdShadow) {
		return new BirdSkin(id, displayName, birdUp, birdMid, birdDown, birdShadow != null ? birdShadow : this.birdShadow, pipeCap, pipeBody, ground, background, playButton, exitButton, scoreCard, highScoreStar, highScoreStarBlank, title);
	}

	public ResourceLocation getBirdFrame(int frameIndex) {
		int idx = ((frameIndex % 3) + 3) % 3;
		return idx == 0 ? birdUp : (idx == 1 ? birdMid : birdDown);
	}
}
