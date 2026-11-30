package com.glideclient.module.hud.style;

import com.glideclient.module.hud.HUDContext;
import com.glideclient.module.hud.HUDTextFont;
import com.glideclient.module.hud.HUDTextAlignment;
import com.glideclient.types.Rect;
import me.eldodebug.soar.management.nanovg.font.Font;

public interface HUDStyle {
    void drawBackground(HUDContext ctx, Rect bounds);

    default void drawBackground(HUDContext ctx, float x, float y, float width, float height) {
        drawBackground(ctx, new Rect(x, y, width, height));
    }

    void drawText(HUDContext ctx, float x, float y, String text, float size, Font font, HUDTextAlignment alignment);

    default void drawText(HUDContext ctx, float x, float y, String text, float size, Font font) {
        drawText(ctx, x, y, text, size, font, HUDTextAlignment.LEFT);
    }

    default void drawText(HUDContext ctx, float x, float y, String text, float size, HUDTextFont font) {
        drawText(ctx, x, y, text, size, font.resolve(), HUDTextAlignment.LEFT);
    }

    default void drawText(HUDContext ctx, float x, float y, String text, float size, HUDTextFont font, HUDTextAlignment alignment) {
        drawText(ctx, x, y, text, size, font.resolve(), alignment);
    }

    default void drawText(HUDContext ctx, float x, float y, String text, float size) {
        drawText(ctx, x, y, text, size, HUDTextFont.REGULAR);
    }

    void drawIcon(HUDContext ctx, float x, float y, String icon, float size);
}
