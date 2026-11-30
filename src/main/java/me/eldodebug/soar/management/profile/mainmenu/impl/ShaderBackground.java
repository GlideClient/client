package me.eldodebug.soar.management.profile.mainmenu.impl;

import com.glideclient.render.offscreen.RenderTarget;
import eu.shoroa.contrib.shader.UIShader;
import eu.shoroa.contrib.shader.uniform.Uniform;
import me.eldodebug.soar.utils.animation.simple.SimpleAnimation;
import net.minecraft.client.renderer.GlStateManager;
import org.lwjgl.BufferUtils;
import org.lwjgl.Sys;
import org.lwjgl.opengl.GL11;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.file.Files;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.Display;

public class ShaderBackground extends Background {
    private UIShader shader;
    private SimpleAnimation trashAnimation = new SimpleAnimation();
    private File image, thumbnail = null;
    private static final RenderTarget THUMBNAIL_TARGET = new RenderTarget(120, 65);

    public ShaderBackground(int id, String name, File image) {
        super(id, name);
        this.image = image;
        this.shader = new UIShader("soar/shaders/vertex.vert", "file://" + image.getAbsolutePath());
    }

    public File getImage() {
        return image;
    }

    public SimpleAnimation getTrashAnimation() {
        return trashAnimation;
    }

    public UIShader getShader() {
        return shader;
    }

    public File getThumbnail() {
        if (thumbnail == null) {
            try {
                thumbnail = new File(Files.createTempDirectory("glide-thumbnails").toFile(), image.getAbsolutePath().hashCode() + ".png");

                if (!THUMBNAIL_TARGET.isInitialized())
                    THUMBNAIL_TARGET.init();

                UIShader previewShader = new UIShader("soar/shaders/vertex.vert", "file://" + image.getAbsolutePath());
                previewShader.init();
                try {
                    int w = THUMBNAIL_TARGET.getWidth();
                    int h = THUMBNAIL_TARGET.getHeight();
                    THUMBNAIL_TARGET.begin();
                    GlStateManager.matrixMode(GL11.GL_PROJECTION);
                    GlStateManager.pushMatrix();
                    GlStateManager.loadIdentity();
                    GL11.glOrtho(0, w, h, 0, -1, 1);
                    GlStateManager.matrixMode(GL11.GL_MODELVIEW);
                    GlStateManager.pushMatrix();
                    GlStateManager.loadIdentity();
                    GlStateManager.clearColor(0, 0, 0, 255);
                    GlStateManager.clear(GL11.GL_COLOR_BUFFER_BIT);
                    try {
                        previewShader.attach();
                        previewShader.uniform(Uniform.makeFloat("time", 0));
                        previewShader.uniform(Uniform.makeVec2("resolution", w, h));
                        previewShader.uniform(Uniform.makeVec2("mouse",
                                (float) Mouse.getX() / Math.max(1, Display.getWidth()),
                                (float) (Display.getHeight() - Mouse.getY()) / Math.max(1, Display.getHeight())));
                        previewShader.rect(0, 0, w, h);
                    } finally {
                        previewShader.detach();
                        GlStateManager.popMatrix();
                        GlStateManager.matrixMode(GL11.GL_PROJECTION);
                        GlStateManager.popMatrix();
                        GlStateManager.matrixMode(GL11.GL_MODELVIEW);
                        THUMBNAIL_TARGET.end();
                    }
                } finally {
                    previewShader.free();
                }

                int w = THUMBNAIL_TARGET.getWidth();
                int h = THUMBNAIL_TARGET.getHeight();

                ByteBuffer buf = BufferUtils.createByteBuffer(w * h * 4);
                int previousTexture = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
                GL11.glBindTexture(GL11.GL_TEXTURE_2D, THUMBNAIL_TARGET.getTextureID());
                GL11.glGetTexImage(GL11.GL_TEXTURE_2D, 0, GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, buf);
                GL11.glBindTexture(GL11.GL_TEXTURE_2D, previousTexture);

                BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
                for (int y = 0; y < h; y++)
                    for (int x = 0; x < w; x++) {
                        int i = ((h - 1 - y) * w + x) * 4;
                        out.setRGB(x, y, ((255) << 24) |
                                ((buf.get(i) & 255) << 16) | ((buf.get(i + 1) & 255) << 8) |
                                (buf.get(i + 2) & 255));
                    }

                ImageIO.write(out, "PNG", thumbnail);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
        return thumbnail;
    }
}
