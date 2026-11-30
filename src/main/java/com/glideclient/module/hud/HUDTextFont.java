package com.glideclient.module.hud;

import me.eldodebug.soar.management.mods.impl.InternalSettingsMod;
import me.eldodebug.soar.management.nanovg.font.Font;
import me.eldodebug.soar.management.nanovg.font.Fonts;

public enum HUDTextFont {
    REGULAR(Fonts.REGULAR),
    MEDIUM(Fonts.MEDIUM),
    SEMIBOLD(Fonts.SEMIBOLD);

    private final Font font;

    HUDTextFont(Font font) {
        this.font = font;
    }

    public Font resolve() {
        return InternalSettingsMod.getInstance().getMCHUDFont().isToggled() ? Fonts.MOJANGLES : font;
    }
}
