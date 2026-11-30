package me.eldodebug.soar.management.mods.impl;

import me.eldodebug.soar.management.language.TranslateText;
import me.eldodebug.soar.management.mods.Mod;
import me.eldodebug.soar.management.mods.ModCategory;
import me.eldodebug.soar.management.nanovg.font.Icons;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderPlayer;
import net.minecraft.util.ResourceLocation;

public class EarsMod extends Mod {

	private static final ResourceLocation LEFT_EAR_TEXTURE = new ResourceLocation("soar/cosmetics/ears/blackcatleft.png");
	private static final ResourceLocation RIGHT_EAR_TEXTURE = new ResourceLocation("soar/cosmetics/ears/blackcatright.png");

	private static EarsMod instance;

	public EarsMod() {
		super(Icons.DUAL_SCREEN_MIRROR_24, TranslateText.EARS, TranslateText.EARS_DESCRIPTION, ModCategory.PLAYER, "cosmetic", false);

		instance = this;
	}


	public static void drawLeft(AbstractClientPlayer entitylivingbaseIn, float partialTicks, RenderPlayer playerRenderer) {
		playerRenderer.bindTexture(LEFT_EAR_TEXTURE);
		int i = 0;
		float f = entitylivingbaseIn.prevRotationYaw + (entitylivingbaseIn.rotationYaw - entitylivingbaseIn.prevRotationYaw) * partialTicks - (entitylivingbaseIn.prevRenderYawOffset + (entitylivingbaseIn.renderYawOffset - entitylivingbaseIn.prevRenderYawOffset) * partialTicks);
		float f1 = entitylivingbaseIn.prevRotationPitch + (entitylivingbaseIn.rotationPitch - entitylivingbaseIn.prevRotationPitch) * partialTicks;
		GlStateManager.pushMatrix();
		setup(f, f1, i);
		float f2 = 1.3333334F;
		GlStateManager.scale(f2, f2, f2);
		if(entitylivingbaseIn.isSneaking()){
			GlStateManager.translate(0, .2F, 0.0F);
		}

		playerRenderer.getMainModel().renderDeadmau5Head(0.0625F);
		GlStateManager.popMatrix();
	}

	public static void drawRight(AbstractClientPlayer entitylivingbaseIn, float pt, RenderPlayer playerRenderer) {
		playerRenderer.bindTexture(RIGHT_EAR_TEXTURE);
		int i = 1;
		float f = entitylivingbaseIn.prevRotationYaw + (entitylivingbaseIn.rotationYaw - entitylivingbaseIn.prevRotationYaw) * pt - (entitylivingbaseIn.prevRenderYawOffset + (entitylivingbaseIn.renderYawOffset - entitylivingbaseIn.prevRenderYawOffset) * pt);
		float f1 = entitylivingbaseIn.prevRotationPitch + (entitylivingbaseIn.rotationPitch - entitylivingbaseIn.prevRotationPitch) * pt;
		GlStateManager.pushMatrix();
		setup(f, f1, i);
		float f2 = 1.3333334F;
		GlStateManager.scale(f2, f2, f2);
		if(entitylivingbaseIn.isSneaking()){
			GlStateManager.translate(0, .2F, 0.0F);
		}
		playerRenderer.getMainModel().renderDeadmau5Head(0.0625F);
		GlStateManager.popMatrix();
	}

	public static void setup(float f, float f1, float i){
		GlStateManager.rotate(f, 0.0F, 1.0F, 0.0F);
		GlStateManager.rotate(f1, 1.0F, 0.0F, 0.0F);
		GlStateManager.translate(0.375F * (i * 2F - 1F), 0.0F, 0.0F);
		GlStateManager.translate(0.0F, -0.375F, 0.0F);
		GlStateManager.rotate(-f1, 1.0F, 0.0F, 0.0F);
		GlStateManager.rotate(-f, 0.0F, 1.0F, 0.0F);
	}

	public static EarsMod getInstance() {
		return instance;
	}
}
