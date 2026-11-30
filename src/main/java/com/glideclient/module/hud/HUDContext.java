package com.glideclient.module.hud;

import com.glideclient.module.hud.style.HUDStyle;
import me.eldodebug.soar.management.nanovg.NanoVGManager;

public class HUDContext {
    public final HUDModule module;
    public final NanoVGManager renderer;
    public final HUDStyle style;

    public HUDContext(HUDModule module, NanoVGManager renderer, HUDStyle style) {
        this.module = module;
        this.renderer = renderer;
        this.style = style;
    }
}
