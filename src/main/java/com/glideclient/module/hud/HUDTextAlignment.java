package com.glideclient.module.hud;

import org.lwjgl.nanovg.NanoVG;

public enum HUDTextAlignment {
    LEFT(NanoVG.NVG_ALIGN_LEFT),
    CENTER(NanoVG.NVG_ALIGN_CENTER),
    RIGHT(NanoVG.NVG_ALIGN_RIGHT);

    private final int horizontalAlignment;

    HUDTextAlignment(int horizontalAlignment) {
        this.horizontalAlignment = horizontalAlignment;
    }

    public int nanoVGAlignment() {
        return horizontalAlignment | NanoVG.NVG_ALIGN_MIDDLE;
    }
}
