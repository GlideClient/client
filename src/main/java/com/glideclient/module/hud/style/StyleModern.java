package com.glideclient.module.hud.style;

import com.glideclient.module.hud.HUDContext;
import com.glideclient.module.hud.HUDTextAlignment;
import com.glideclient.types.Rect;
import eu.shoroa.contrib.render.Blur;
import me.eldodebug.soar.Glide;
import me.eldodebug.soar.management.color.AccentColor;
import me.eldodebug.soar.management.nanovg.font.Fonts;
import me.eldodebug.soar.management.nanovg.font.Font;

public class StyleModern implements HUDStyle {
    @Override
    public void drawBackground(HUDContext ctx, Rect bounds) {
        Blur.drawBlurRounded(bounds.x, bounds.y, bounds.width, bounds.height, 6f);
        ctx.renderer.drawShadow(bounds.x, bounds.y, bounds.width, bounds.height, 6, 8);
        ctx.renderer.drawRoundedRect(bounds.x, bounds.y, bounds.width, bounds.height, 6, 0x6E000000);
        ctx.renderer.drawOutlineRoundedRect(bounds.x, bounds.y, bounds.width, bounds.height, 6, 0.5f, 0x50FFFFFF);
    }

    @Override
    public void drawText(HUDContext ctx, float x, float y, String text, float size, Font font, HUDTextAlignment alignment) {
        ctx.renderer.drawText(text, x, y, 0x00FFFFFF | (210 << 24), size, font, alignment.nanoVGAlignment());
    }

    @Override
    public void drawIcon(HUDContext ctx, float x, float y, String icon, float size) {
        ctx.renderer.drawText(icon, x, y, 0x00FFFFFF | (210 << 24), size, Fonts.LEGACYICON);
    }
}
