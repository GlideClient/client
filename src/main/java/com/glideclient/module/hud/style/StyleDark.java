package com.glideclient.module.hud.style;

import com.glideclient.module.hud.HUDContext;
import com.glideclient.module.hud.HUDTextAlignment;
import com.glideclient.types.Rect;
import eu.shoroa.contrib.render.Blur;
import me.eldodebug.soar.Glide;
import me.eldodebug.soar.management.color.AccentColor;
import me.eldodebug.soar.management.color.Theme;
import me.eldodebug.soar.management.nanovg.font.Fonts;
import me.eldodebug.soar.management.nanovg.font.Font;

public class StyleDark implements HUDStyle {
    @Override
    public void drawBackground(HUDContext ctx, Rect bounds) {
        Blur.drawBlurRounded(bounds.x, bounds.y, bounds.width, bounds.height, 6f);
        ctx.renderer.drawShadow(bounds.x, bounds.y, bounds.width, bounds.height, 6, 8);
        ctx.renderer.drawRoundedRect(bounds.x, bounds.y, bounds.width, bounds.height, 6, 0xDC141414);
    }

    @Override
    public void drawText(HUDContext ctx, float x, float y, String text, float size, Font font, HUDTextAlignment alignment) {
        ctx.renderer.drawText(text, x, y, Glide.getInstance().getColorManager().getCurrentColor().getInterpolateColor(210), size, font, alignment.nanoVGAlignment());
    }

    @Override
    public void drawIcon(HUDContext ctx, float x, float y, String icon, float size) {
        ctx.renderer.drawText(icon, x, y, Glide.getInstance().getColorManager().getCurrentColor().getInterpolateColor(210), size, Fonts.LEGACYICON);
    }
}
