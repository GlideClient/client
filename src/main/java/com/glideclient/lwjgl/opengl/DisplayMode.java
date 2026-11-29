package com.glideclient.lwjgl.opengl;

import org.lwjgl.sdl.SDL_DisplayMode;

public class DisplayMode {
    private final int width;
    private final int height;
    private int refreshRate;
    private int bitsPerPixel;

    public DisplayMode(int width, int height) {
        this.width = width;
        this.height = height;

        this.refreshRate = 60;
        this.bitsPerPixel = 32;
    }

    public DisplayMode(int width, int height, int bitsPerPixel, int frequency) {
        this.width = width;
        this.height = height;
        this.bitsPerPixel = bitsPerPixel;
        this.refreshRate = frequency;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public int getFrequency() {
        return refreshRate;
    }

    public int getBitsPerPixel() {
        return bitsPerPixel;
    }

    public static DisplayMode wrapSDL(SDL_DisplayMode mode) {
        DisplayMode displayMode = new DisplayMode(mode.w(), mode.h());
        displayMode.refreshRate = (int) mode.refresh_rate();
        displayMode.bitsPerPixel = Integer.bitCount(mode.format());
        return displayMode;
    }
}
