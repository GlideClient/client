package com.glideclient.module.hud;

import com.glideclient.module.hud.style.HUDStyle;
import com.glideclient.module.hud.style.StyleRegistry;
import com.glideclient.types.Rect;
import com.glideclient.types.Size;
import com.glideclient.util.DragElement;
import me.eldodebug.soar.Glide;
import me.eldodebug.soar.management.event.EventTarget;
import me.eldodebug.soar.management.event.impl.EventNVG;
import me.eldodebug.soar.management.language.TranslateText;
import me.eldodebug.soar.management.mods.Mod;
import me.eldodebug.soar.management.mods.ModCategory;
import me.eldodebug.soar.management.mods.impl.InternalSettingsMod;

public abstract class HUDModule extends Mod {
    protected final DragElement element = new DragElement();
    private final Size contentSize = new Size();
    private float scale = 1f;

    public HUDModule(String icon, TranslateText nameTranslate, TranslateText descriptionTranslate, String alias, boolean restricted) {
        super(icon, nameTranslate, descriptionTranslate, ModCategory.HUD, alias, restricted);
        setPos(100f, 100f);
    }

    public abstract void measure();

    protected abstract void draw(HUDContext ctx);

    public void draw() {
        measure();
        drawMeasured();
    }

    public final void drawMeasured() {
        Rect bounds = element.bounds();
        float scaledWidth = bounds.width;
        float scaledHeight = bounds.height;
        bounds.setSize(contentSize);

        Glide.getInstance().getNanoVGManager().save();
        try {
            Glide.getInstance().getNanoVGManager().scale(bounds.x, bounds.y, scale);
            draw(new HUDContext(this, Glide.getInstance().getNanoVGManager(), getStyle()));
        } finally {
            Glide.getInstance().getNanoVGManager().restore();
            bounds.setSize(scaledWidth, scaledHeight);
        }
    }

    public final DragElement element() {
        return element;
    }

    public final HUDStyle getStyle() {
        return StyleRegistry.getStyle(InternalSettingsMod.getInstance().getModThemeSetting().getOption().getTranslate());
    }

    protected void setPos(float x, float y) {
        this.element.bounds().setPosition(x, y);
    }

    protected void setSize(Size size) {
        contentSize.set(size);
        this.element.bounds().setSize(size.width * scale, size.height * scale);
    }

    protected void setBounds(Rect bounds) {
        setPos(bounds.x, bounds.y);
        setSize(new Size(bounds.width, bounds.height));
    }

    public final float getScale() {
        return scale;
    }

    public final void setScale(float scale) {
        this.scale = Math.max(0.2f, Math.min(5f, scale));
        element.bounds().setSize(contentSize.width * this.scale, contentSize.height * this.scale);
    }
}
