package com.glideclient.module.hud;

import me.eldodebug.soar.management.language.TranslateText;
import me.eldodebug.soar.management.mods.ModCategory;
import me.eldodebug.soar.Glide;
import me.eldodebug.soar.management.nanovg.font.Font;
import me.eldodebug.soar.management.nanovg.font.Fonts;
import com.glideclient.types.Size;

public class SimpleHUDModule extends HUDModule {
    private static final float HEIGHT = 18f;
    private static final float TEXT_SIZE = 9f;
    private static final float ICON_SIZE = 10.4f;
    private static final float HORIZONTAL_PADDING = 5f;
    private static final float ICON_TEXT_GAP = 4f;

    private String measuredText, measuredIcon;
    private float textX, textY, iconX, iconY;
    private Font measuredTextFont;

    public SimpleHUDModule(String icon, TranslateText nameTranslate, TranslateText descriptionTranslate, String alias, boolean restricted) {
        super(icon, nameTranslate, descriptionTranslate, alias, restricted);
    }

    @Override
    public void measure() {
        measuredText = getText();
        measuredIcon = getIcon();
        measuredTextFont = getTextFont().resolve();

        if (measuredText == null) {
            setSize(new Size(0f, 0f));
            return;
        }

        boolean hasIcon = measuredIcon != null;
        float iconWidth = hasIcon
                ? Glide.getInstance().getNanoVGManager().getTextWidth(measuredIcon, 9.5f, Fonts.LEGACYICON)
                : 0f;
        float iconAreaWidth = hasIcon ? iconWidth + ICON_TEXT_GAP : 0f;
        float textWidth = Glide.getInstance().getNanoVGManager().getTextWidth(measuredText, TEXT_SIZE, measuredTextFont);

        textX = HORIZONTAL_PADDING + iconAreaWidth;
        textY = 5.5f;
        iconX = HORIZONTAL_PADDING;
        iconY = 4f;
        setSize(new Size(textWidth + HORIZONTAL_PADDING * 2f + iconAreaWidth, HEIGHT));
    }

    @Override
    protected void draw(HUDContext ctx) {
        if (measuredText == null) {
            return;
        }

        ctx.style.drawBackground(ctx, element.bounds());
        ctx.style.drawText(ctx, element.bounds().x + textX, element.bounds().y + textY, measuredText, TEXT_SIZE, measuredTextFont);
        if (measuredIcon != null) {
            ctx.style.drawIcon(ctx, element.bounds().x + iconX, element.bounds().y + iconY, measuredIcon, ICON_SIZE);
        }
    }

    public String getText() {
        return null;
    }

    public String getIcon() {
        return null;
    }

    protected HUDTextFont getTextFont() {
        return HUDTextFont.REGULAR;
    }
}
