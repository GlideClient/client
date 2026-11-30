package com.glideclient.ui;

import com.glideclient.render.skia.font.FontSource;
import com.glideclient.render.skia.font.SimpleFont;
import com.glideclient.render.skia.font.VariableFont;
import me.eldodebug.soar.utils.IOUtils;
import net.minecraft.util.ResourceLocation;

import java.util.HashMap;
import java.util.Map;

public class Fonts {
    private static Map<String, FontSource> fonts = new HashMap<>();

    private static final String PATH = "soar/fonts/";

    public static final SimpleFont FALLBACK = newSimple(PATH + "fallback.ttf");
    public static final SimpleFont REGULAR = newSimple(PATH + "inter/Inter-Regular.ttf");
    public static final SimpleFont MEDIUM = newSimple(PATH + "inter/Inter-Medium.ttf");
    public static final SimpleFont SEMIBOLD = newSimple(PATH + "inter/Inter-SemiBold.ttf");
    public static final SimpleFont LEGACYICON = newSimple(PATH + "Icon.ttf");
    public static final SimpleFont GLICONIC = newSimple(PATH + "Gliconic.ttf");
    public static final SimpleFont ICON_OUTLINE = newSimple(PATH + "FluentSystemIcons-Regular.ttf");
    public static final SimpleFont ICON_FILLED = newSimple(PATH + "FluentSystemIcons-Filled.ttf");
    public static final SimpleFont MOJANGLES = newSimple(PATH + "mojangles.ttf");
    public static final SimpleFont UNIFONT = newSimple(PATH + "unifont/unifont.otf");
    public static final SimpleFont BANGERS = newSimple(PATH + "Bangers.ttf");


    private static SimpleFont newSimple(String path) {
        fonts.put(path, new SimpleFont());
        return (SimpleFont) fonts.get(path);
    }

    private static VariableFont newVariable(String path) {
        fonts.put(path, new VariableFont());
        return (VariableFont) fonts.get(path);
    }

    public static void load() {
        fonts.forEach((path, font) -> {
            font.init(IOUtils.resourceToByteBuffer(new ResourceLocation(path)));
        });
    }
}
