package me.eldodebug.soar.management.mods.impl.asyncscreenshot;

import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.IntBuffer;
import java.text.SimpleDateFormat;
import java.util.Date;

import javax.imageio.ImageIO;

import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

import me.eldodebug.soar.Glide;
import me.eldodebug.soar.management.event.impl.EventRenderNotification;
import me.eldodebug.soar.management.mods.impl.AsyncScreenshotMod;
import me.eldodebug.soar.management.notification.NotificationManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.shader.Framebuffer;

public class AsyncScreenshots extends Thread {

    private static volatile boolean pendingCapture = false;
    private static IntBuffer pixelBuffer;

    private final int width, height;
    private final int[] pixelValues;

    public AsyncScreenshots(int width, int height, int[] pixelValues) {
        this.width = width;
        this.height = height;
        this.pixelValues = pixelValues;
    }

    public static void requestScreenshot() {
        pendingCapture = true;
    }

    public static boolean isPendingCapture() {
        return pendingCapture;
    }

    public static void capturePendingScreenshot(Minecraft mc) {
        if (!pendingCapture) {
            return;
        }
        pendingCapture = false;

        Framebuffer buffer = mc.getFramebuffer();
        int width = mc.displayWidth;
        int height = mc.displayHeight;

        if (OpenGlHelper.isFramebufferEnabled()) {
            width = buffer.framebufferTextureWidth;
            height = buffer.framebufferTextureHeight;
        }

        int scale = width * height;
        if (pixelBuffer == null || pixelBuffer.capacity() < scale) {
            pixelBuffer = BufferUtils.createIntBuffer(scale);
        }

        int[] pixels = new int[scale];

        GL11.glPixelStorei(GL11.GL_PACK_ALIGNMENT, 1);
        GL11.glPixelStorei(GL11.GL_UNPACK_ALIGNMENT, 1);
        pixelBuffer.clear();

        if (OpenGlHelper.isFramebufferEnabled()) {
            GlStateManager.bindTexture(buffer.framebufferTexture);
            GL11.glGetTexImage(GL11.GL_TEXTURE_2D, 0, GL12.GL_BGRA, GL12.GL_UNSIGNED_INT_8_8_8_8_REV, pixelBuffer);
        } else {
            GL11.glReadPixels(0, 0, width, height, GL12.GL_BGRA, GL12.GL_UNSIGNED_INT_8_8_8_8_REV, pixelBuffer);
        }

        pixelBuffer.get(pixels);
        new AsyncScreenshots(width, height, pixels).start();

        // Render notifications now that the clean framebuffer has been captured so there is no flicker
        new EventRenderNotification().call();
    }

    @Override
    public void run() {

        processPixelValues(pixelValues, width, height);
        File screenshot = getTimestampedPNGFileForDirectory();

        try {
            BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
            image.setRGB(0, 0, width, height, pixelValues, 0, width);
            ImageIO.write(image, "png", screenshot);

            if (AsyncScreenshotMod.getInstance().getMessageSetting().isToggled()) {
                Glide.getInstance().getNotificationManager().postScreenshot(screenshot);
            }

            if (AsyncScreenshotMod.getInstance().getClipboardSetting().isToggled()) {
                NotificationManager.copyScreenshotToClipboard(screenshot);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void processPixelValues(int[] pixels, int displayWidth, int displayHeight) {
        final int[] xValues = new int[displayWidth];
        for (int yValues = displayHeight >> 1, val = 0; val < yValues; ++val) {
            System.arraycopy(pixels, val * displayWidth, xValues, 0, displayWidth);
            System.arraycopy(
                pixels,
                (displayHeight - 1 - val) * displayWidth,
                pixels,
                val * displayWidth,
                displayWidth
            );
            System.arraycopy(xValues, 0, pixels, (displayHeight - 1 - val) * displayWidth, displayWidth);
        }
    }

    public static File getTimestampedPNGFileForDirectory() {

        String dateFormatting = new SimpleDateFormat("yyyy-MM-dd_HH.mm.ss").format(new Date());
        int screenshotCount = 1;
        File screenshot;

        while (true) {
            screenshot = new File(
                Glide.getInstance().getFileManager().getScreenshotDir(),
                dateFormatting + ((screenshotCount == 1) ? "" : ("_" + screenshotCount)) + ".png"
            );
            if (!screenshot.exists()) {
                break;
            }

            ++screenshotCount;
        }

        return screenshot;
    }

}
