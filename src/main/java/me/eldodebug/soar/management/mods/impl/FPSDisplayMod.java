package me.eldodebug.soar.management.mods.impl;

import com.glideclient.event.EventSkia;
import com.glideclient.ui.Align;
import com.glideclient.ui.Renderer;
import io.github.humbleui.skija.Paint;
import me.eldodebug.soar.Glide;
import me.eldodebug.soar.management.event.EventTarget;
import me.eldodebug.soar.management.event.impl.EventNVG;
import me.eldodebug.soar.management.language.TranslateText;
import me.eldodebug.soar.management.mods.SimpleHUDMod;
import me.eldodebug.soar.management.mods.settings.impl.BooleanSetting;
import me.eldodebug.soar.management.nanovg.NanoVGManager;
import me.eldodebug.soar.management.nanovg.font.Fonts;
import me.eldodebug.soar.management.nanovg.font.Icons;
import me.eldodebug.soar.management.nanovg.font.LegacyIcon;
import me.eldodebug.soar.types.Size;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;

public class FPSDisplayMod extends SimpleHUDMod {
    private final BooleanSetting iconSetting = new BooleanSetting(TranslateText.ICON, this, true);

    public FPSDisplayMod() {
        super(Icons.FPS_30_24, TranslateText.FPS_DISPLAY, TranslateText.FPS_DISPLAY_DESCRIPTION, "", false);
    }

    @EventTarget
    public void onRender2D(EventNVG event) {
//        this.draw();
    }

    @EventTarget
    public void onSkia(EventSkia event) {
        float scale = new ScaledResolution(mc).getScaleFactor();

        Renderer.scale(scale, scale);
        boolean hasIcon = getIcon() != null;
        Size iconBounds = Renderer.getTextBounds(getIcon(), com.glideclient.ui.Fonts.LEGACYICON, 9.5F);
        float addX = hasIcon ? iconBounds.width + 4 : 0;
        if (getText() != null) {
            Size textBounds = Renderer.getTextBounds(this.getText(), com.glideclient.ui.Fonts.SEMIBOLD, 9);
            float bgWidth = (textBounds.width + 10) + addX;

            try (Paint p = new Paint()) {
                p.setColor(0x80000000);
                Renderer.drawRect(getX(), getY(), bgWidth, 18, p);
                p.setColor(0xFFFFFFFF);
                Renderer.drawText(this.getText(), getX() + 5.5F + addX, getY() + 5.5F, com.glideclient.ui.Fonts.SEMIBOLD, 9, Align.TOP_LEFT, p);

                if (hasIcon) {
                    Renderer.drawText(this.getIcon(), getX() + 5.5F, getY() + 4F, com.glideclient.ui.Fonts.LEGACYICON, 10, Align.TOP_LEFT, p);
//					this.drawText(getIcon(), 5.5F, 4F, 10.4F, Fonts.LEGACYICON);
                }
            }

//            this.drawBackground(bgWidth, 18);
//            this.drawText(this.getText(), 5.5F + addX, 5.5F, 9, getHudFont(1));

            this.setWidth((int) bgWidth);
            this.setHeight(18);
        }
        Renderer.scale(1f / scale, 1f / scale);
    }

    @Override
    public String getText() {
        return Minecraft.getDebugFPS() + " FPS";
    }

    @Override
    public String getIcon() {
        return iconSetting.isToggled() ? LegacyIcon.MONITOR : null;
    }
}
