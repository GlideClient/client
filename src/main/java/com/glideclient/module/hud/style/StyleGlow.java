package com.glideclient.module.hud.style;

import com.glideclient.module.hud.HUDContext;
import com.glideclient.module.hud.HUDTextAlignment;
import com.glideclient.types.Rect;
import eu.shoroa.contrib.render.Blur;
import me.eldodebug.soar.Glide;
import me.eldodebug.soar.management.color.AccentColor;
import me.eldodebug.soar.management.nanovg.font.Fonts;
import me.eldodebug.soar.management.nanovg.font.Font;

public class StyleGlow implements HUDStyle {
    @Override
    public void drawBackground(HUDContext ctx, Rect bounds) {
        AccentColor accent = Glide.getInstance().getColorManager().getCurrentColor();
        Blur.drawBlurRounded(bounds.x, bounds.y, bounds.width, bounds.height, 6f);
        ctx.renderer.drawGradientShadow(bounds.x, bounds.y, bounds.width, bounds.height, 6, accent.getColor1(), accent.getColor2());
        ctx.renderer.drawGradientRoundedRect(bounds.x, bounds.y, bounds.width, bounds.height, 6, accent.getColor1(), accent.getColor2());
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
