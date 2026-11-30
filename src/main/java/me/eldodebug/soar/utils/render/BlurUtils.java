package me.eldodebug.soar.utils.render;

import me.eldodebug.soar.injection.interfaces.IMixinMinecraft;
import me.eldodebug.soar.injection.interfaces.IMixinShaderGroup;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.shader.Framebuffer;
import net.minecraft.client.shader.ShaderGroup;
import net.minecraft.util.ResourceLocation;

public class BlurUtils {

	private static final ResourceLocation BLUR_AREA = new ResourceLocation("shaders/post/blurArea.json");
	private static final Minecraft mc = Minecraft.getMinecraft();

	private static ShaderGroup blurShader;
	private static Framebuffer buffer;

    private static float lastScale = 0;
    private static float lastScaleWidth = 0;
    private static float lastScaleHeight = 0;

    private static void reinitShader() {
		if (buffer != null) {
			buffer.deleteFramebuffer();
			buffer = null;
		}
		if (blurShader != null) {
			blurShader.deleteShaderGroup();
			blurShader = null;
		}
		try {
			buffer = new Framebuffer(Math.max(mc.displayWidth, 1), Math.max(mc.displayHeight, 1), true);
			buffer.setFramebufferColor(0.0F, 0.0F, 0.0F, 0.0F);
			blurShader = new ShaderGroup(mc.getTextureManager(), mc.getResourceManager(), mc.getFramebuffer(), BLUR_AREA);
			blurShader.createBindFramebuffers(Math.max(mc.displayWidth, 1), Math.max(mc.displayHeight, 1));
		} catch (Exception e) {
			e.printStackTrace();
		}
    }

    public static void drawBlurScreen(float radius) {

    	ScaledResolution sr = new ScaledResolution(mc);

        int factor = sr.getScaleFactor();
        int factor2 = sr.getScaledWidth();
        int factor3 = sr.getScaledHeight();
        int x = 0;
        int y = 0;
        int width = sr.getScaledWidth();
        int height = sr.getScaledHeight();

        if (blurShader == null || lastScale != factor || lastScaleWidth != factor2 || lastScaleHeight != factor3) {
            reinitShader();
        }

        lastScale = factor;
        lastScaleWidth = factor2;
        lastScaleHeight = factor3;

        if (blurShader == null) {
            return;
        }

        ((IMixinShaderGroup)blurShader).getListShaders().get(0).getShaderManager().getShaderUniform("BlurXY").set(x * (sr.getScaleFactor() / 2.0F), (factor3 - height) * (sr.getScaleFactor() / 2.0F));
        ((IMixinShaderGroup)blurShader).getListShaders().get(1).getShaderManager().getShaderUniform("BlurXY").set(x * (sr.getScaleFactor() / 2.0F), (factor3 - height) * (sr.getScaleFactor() / 2.0F));
        ((IMixinShaderGroup)blurShader).getListShaders().get(0).getShaderManager().getShaderUniform("BlurCoord").set((width - x) * (sr.getScaleFactor() / 2.0F), (height - y) * (sr.getScaleFactor() / 2.0F));
        ((IMixinShaderGroup)blurShader).getListShaders().get(1).getShaderManager().getShaderUniform("BlurCoord").set((width - x) * (sr.getScaleFactor() / 2.0F), (height - y) * (sr.getScaleFactor() / 2.0F));
        ((IMixinShaderGroup)blurShader).getListShaders().get(0).getShaderManager().getShaderUniform("Radius").set(radius);
        ((IMixinShaderGroup)blurShader).getListShaders().get(1).getShaderManager().getShaderUniform("Radius").set(radius);
        blurShader.loadShaderGroup(((IMixinMinecraft)mc).getTimer().renderPartialTicks);
        mc.getFramebuffer().bindFramebuffer(true);
    }
}
