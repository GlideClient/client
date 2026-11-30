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

    public HUDModule(String icon, TranslateText nameTranslate, TranslateText descriptionTranslate, String alias, boolean restricted) {
        super(icon, nameTranslate, descriptionTranslate, ModCategory.HUD, alias, restricted);
    }

    public abstract void measure();

    protected abstract void draw(HUDContext ctx);

    public void draw() {
        measure();
        draw(new HUDContext(this, Glide.getInstance().getNanoVGManager(), getStyle()));
    }

    public final HUDStyle getStyle() {
        return StyleRegistry.getStyle(InternalSettingsMod.getInstance().getModThemeSetting().getOption().getTranslate());
    }

    protected void setPos(float x, float y) {
        this.element.bounds().setPosition(x, y);
    }

    protected void setSize(Size size) {
        this.element.bounds().setSize(size);
    }

    protected void setBounds(Rect bounds) {
        this.element.bounds().set(bounds);
    }
}
