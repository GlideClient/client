package me.eldodebug.soar.gui.gamemenus.backgrounds.impl;

import com.glideclient.render.offscreen.RenderTarget;
import eu.shoroa.contrib.shader.UIShader;
import eu.shoroa.contrib.shader.uniform.Uniform;
import me.eldodebug.soar.Glide;
import me.eldodebug.soar.management.nanovg.NanoVGManager;
import me.eldodebug.soar.management.profile.mainmenu.impl.ShaderBackground;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import org.lwjgl.Sys;
import org.lwjgl.input.Mouse;
import org.lwjgl.nanovg.NVGPaint;
import org.lwjgl.nanovg.NanoVG;
import org.lwjgl.nanovg.NanoVGGL2;
import org.lwjgl.opengl.Display;
import org.lwjgl.opengl.GL11;

import java.io.IOException;

public class ShaderBackgroundRenderer extends AbstractBackground {
    private RenderTarget target;
    private ShaderBackground bg;
    private final Minecraft mc = Minecraft.getMinecraft();
    private int nvgImage;
    private int imageTexture;
    private int imageWidth;
    private int imageHeight;
    private final long INIT_TIME = Sys.getTime();

    @Override
    public void init() {
        target = new RenderTarget(mc.displayWidth, mc.displayHeight);
        target.init();
    }

    @Override
    public void update(float width, float height) {
    }

    private void resizeTargetToDisplay(NanoVGManager nvg) {
        if (target.getWidth() != mc.displayWidth || target.getHeight() != mc.displayHeight) {
            if (nvgImage != 0) {
                NanoVG.nvgDeleteImage(nvg.getContext(), nvgImage);
                nvgImage = 0;
            }
            imageTexture = 0;
            imageWidth = 0;
            imageHeight = 0;
            target.resize(Math.max(1, mc.displayWidth), Math.max(1, mc.displayHeight));
        }
    }

    @Override
    public void draw(ScaledResolution sr, Glide instance, NanoVGManager nvg, float partialTicks) {
        float renderWidth = sr.getScaledWidth();
        float renderHeight = sr.getScaledHeight();
        resizeTargetToDisplay(nvg);

        ShaderBackground cbg = (ShaderBackground) instance.getProfileManager().getBackgroundManager().getCurrentBackground();
        if (!cbg.equals(this.bg)) {
            this.bg = cbg;
            try {
                bg.getShader().init();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }

        GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
        GL11.glDisable(GL11.GL_DEPTH_TEST);
        GL11.glDisable(GL11.GL_CULL_FACE);
        GL11.glDisable(GL11.GL_BLEND);
        GL11.glColorMask(true, true, true, true);
        target.begin();
        GlStateManager.matrixMode(GL11.GL_PROJECTION);
        GlStateManager.pushMatrix();
        GlStateManager.loadIdentity();
        GL11.glOrtho(0, renderWidth, renderHeight, 0, -1, 1);
        GlStateManager.matrixMode(GL11.GL_MODELVIEW);
        GlStateManager.pushMatrix();
        GlStateManager.loadIdentity();
        GL11.glClearColor(0, 0, 0, 1);
        GlStateManager.clear(GL11.GL_COLOR_BUFFER_BIT);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GL11.glColorMask(true, true, true, false);
        try {
            bg.getShader().attach();
            bg.getShader().uniform(Uniform.makeFloat("time", (float) (Sys.getTime() - INIT_TIME) / Sys.getTimerResolution()));
            bg.getShader().uniform(Uniform.makeVec2("resolution", target.getWidth(), target.getHeight()));
            bg.getShader().uniform(Uniform.makeVec2("mouse", (float) Mouse.getX() / Display.getWidth(), (float) (Display.getHeight() - Mouse.getY()) / Display.getHeight()));
            bg.getShader().rect(0, 0, renderWidth, renderHeight);
        } finally {
            bg.getShader().detach();
            GlStateManager.popMatrix();
            GlStateManager.matrixMode(GL11.GL_PROJECTION);
            GlStateManager.popMatrix();
            GlStateManager.matrixMode(GL11.GL_MODELVIEW);
            target.end();
            GL11.glPopAttrib();
        }

        int texture = target.getTextureID();
        if (imageTexture != texture || imageWidth != target.getWidth() || imageHeight != target.getHeight()) {
            if (nvgImage != 0) {
                NanoVG.nvgDeleteImage(nvg.getContext(), nvgImage);
            }
            nvgImage = NanoVGGL2.nvglCreateImageFromHandle(
                    nvg.getContext(), texture, target.getWidth(), target.getHeight(), NanoVG.NVG_IMAGE_FLIPY);
            imageTexture = texture;
            imageWidth = target.getWidth();
            imageHeight = target.getHeight();
        }

        nvg.setupAndDraw(() -> {
            NVGPaint p = nvg.getAvailablePaint();

            NanoVG.nvgImagePattern(nvg.getContext(), 0, 0, renderWidth, renderHeight, 0, nvgImage, 1, p);
            NanoVG.nvgBeginPath(nvg.getContext());
            NanoVG.nvgRect(nvg.getContext(), 0, 0, renderWidth, renderHeight);
            NanoVG.nvgFillPaint(nvg.getContext(), p);
            NanoVG.nvgFill(nvg.getContext());
            NanoVG.nvgClosePath(nvg.getContext());
        });
    }
}
