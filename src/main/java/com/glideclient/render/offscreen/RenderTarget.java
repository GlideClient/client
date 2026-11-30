package com.glideclient.render.offscreen;

import net.minecraft.client.shader.Framebuffer;
import net.minecraft.client.Minecraft;

public class RenderTarget {
    private int width, height;
    private Framebuffer framebuffer;
    private boolean initialized, drawing;

    public RenderTarget(int width, int height) {
        this.width = width;
        this.height = height;
    }

    public void init() {
        if (initialized) {
            throw new IllegalStateException("Already initialized");
        }
        framebuffer = new Framebuffer(width, height, true);
        initialized = true;
    }

    public void begin() {
        if (!initialized) {
            throw new IllegalStateException("Not initialized");
        }
        if (drawing) {
            throw new IllegalStateException("Already drawing");
        }
        drawing = true;

        framebuffer.framebufferClear();
        framebuffer.bindFramebuffer(true);
    }

    public void end() {
        if (!initialized) {
            throw new IllegalStateException("Not initialized");
        }
        if (!drawing) {
            throw new IllegalStateException("Not drawing");
        }
        drawing = false;
        Minecraft.getMinecraft().getFramebuffer().bindFramebuffer(true);
    }

    public int getTextureID() {
        if (!initialized) {
            throw new IllegalStateException("Not initialized");
        }
        if (drawing) {
            throw new IllegalStateException("Still drawing");
        }
        return framebuffer.framebufferTexture;
    }

    public void destroy() {
        if (!initialized) {
            throw new IllegalStateException("Not initialized");
        }
        initialized = false;
        drawing = false;
        framebuffer.deleteFramebuffer();
    }

    public void resize(int width, int height) {
        if (!initialized) {
            throw new IllegalStateException("Not initialized");
        }
        if (drawing) {
            throw new IllegalStateException("Still drawing");
        }
        initialized = false;
        this.width = width;
        this.height = height;
        framebuffer.deleteFramebuffer();
        init();
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public boolean isInitialized() {
        return initialized;
    }
}
