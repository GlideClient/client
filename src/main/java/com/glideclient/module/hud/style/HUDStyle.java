package com.glideclient.module.hud.style;

import com.glideclient.module.hud.HUDContext;
import com.glideclient.module.hud.HUDTextFont;
import com.glideclient.types.Rect;
import me.eldodebug.soar.management.nanovg.font.Font;

public interface HUDStyle {
    void drawBackground(HUDContext ctx, Rect bounds);

    void drawText(HUDContext ctx, float x, float y, String text, float size, Font font);

    default void drawText(HUDContext ctx, float x, float y, String text, float size, HUDTextFont font) {
        drawText(ctx, x, y, text, size, font.resolve());
    }

    default void drawText(HUDContext ctx, float x, float y, String text, float size) {
        drawText(ctx, x, y, text, size, HUDTextFont.REGULAR);
    }

    void drawIcon(HUDContext ctx, float x, float y, String icon, float size);
}
