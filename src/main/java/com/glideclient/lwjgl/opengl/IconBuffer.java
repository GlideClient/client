package com.glideclient.lwjgl.opengl;

import java.nio.ByteBuffer;

public class IconBuffer {
    public final ByteBuffer buffer;
    public final int width;
    public final int height;

    public IconBuffer(ByteBuffer buffer, int width, int height) {
        this.buffer = buffer;
        this.width = width;
        this.height = height;
    }
}
