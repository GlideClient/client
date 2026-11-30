package me.eldodebug.soar.utils.buffer;

import java.nio.FloatBuffer;

import org.lwjgl.nanovg.NVGLUFramebuffer;
import org.lwjgl.nanovg.NVGPaint;
import org.lwjgl.nanovg.NanoVG;
import org.lwjgl.nanovg.NanoVGGL2;
import org.lwjgl.opengl.GL11;
import org.lwjgl3.BufferUtils;

import me.eldodebug.soar.Glide;
import me.eldodebug.soar.management.nanovg.NanoVGManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;

public class ScreenStencil {

	private final Minecraft mc = Minecraft.getMinecraft();
	private final FloatBuffer clearColorBuffer = BufferUtils.createFloatBuffer(16);

	private int fbWidth, fbHeight;
	private NVGLUFramebuffer fb;

	public void wrap(Runnable task, float x, float y, float width, float height, float radius, float alpha) {

		ScaledResolution sr = new ScaledResolution(mc);
		NanoVGManager nvg = Glide.getInstance().getNanoVGManager();
		int factor = sr.getScaleFactor();

		if(fbWidth != mc.displayWidth || fbHeight != mc.displayHeight) {
			close();
		}

		if (fb == null) {
			fbWidth = mc.displayWidth;
			fbHeight = mc.displayHeight;
			fb = NanoVGGL2.nvgluCreateFramebuffer(nvg.getContext(), mc.displayWidth, mc.displayHeight, 0);
		}

		NanoVGGL2.nvgluBindFramebuffer(nvg.getContext(), fb);

		GL11.glViewport(0, 0, mc.displayWidth, mc.displayHeight);

		clearColorBuffer.clear();
		GL11.glGetFloat(GL11.GL_COLOR_CLEAR_VALUE, clearColorBuffer);

		GL11.glClearColor(0, 0, 0, 0);
		GL11.glClear(GL11.GL_COLOR_BUFFER_BIT);

		GL11.glClearColor(clearColorBuffer.get(0), clearColorBuffer.get(1), clearColorBuffer.get(2), clearColorBuffer.get(3));

		nvg.setupAndDraw(task);

		mc.getFramebuffer().bindFramebuffer(true);

		nvg.setupAndDraw(() -> {

			NVGPaint paint = nvg.getAvailablePaint();

			NanoVG.nvgGlobalAlpha(nvg.getContext(), alpha);
			NanoVG.nvgBeginPath(nvg.getContext());
			NanoVG.nvgRoundedRect(nvg.getContext(), x * factor, y * factor, width * factor, height * factor, radius * factor);
			NanoVG.nvgFillPaint(nvg.getContext(), NanoVG.nvgImagePattern(nvg.getContext(), 0, 0, mc.displayWidth,  mc.displayHeight, 0, fb.image(), 1, paint));
			NanoVG.nvgFill(nvg.getContext());
		}, false);
	}

	public void wrap(Runnable task, float x, float y, float width, float height, float radius) {
		wrap(task, x, y, width, height, radius, 1);
	}

	public void close() {

		NanoVGManager nvg = Glide.getInstance().getNanoVGManager();

		if(fb != null) {
			NanoVGGL2.nvgluDeleteFramebuffer(nvg.getContext(), fb);
			fb = null;
		}
	}
}
