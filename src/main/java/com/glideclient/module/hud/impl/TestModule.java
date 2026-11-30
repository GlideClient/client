package com.glideclient.module.hud.impl;

import com.glideclient.module.hud.SimpleHUDModule;
import me.eldodebug.soar.management.language.TranslateText;
import me.eldodebug.soar.management.nanovg.font.Icons;
import me.eldodebug.soar.management.nanovg.font.LegacyIcon;
import net.minecraft.client.Minecraft;

public class TestModule extends SimpleHUDModule {
    public TestModule() {
        super(Icons.FPS_30_24, TranslateText.TEXT, TranslateText.APPEARANCE_DESCRIPTION, "hud_test", false);
        setPos(10, 10);
    }

    @Override
    public String getText() {
        return Minecraft.getDebugFPS() + " FPS";
    }

    @Override
    public String getIcon() {
        return LegacyIcon.MONITOR;
    }
}
