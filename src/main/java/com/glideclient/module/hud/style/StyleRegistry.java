package com.glideclient.module.hud.style;

import me.eldodebug.soar.management.language.TranslateText;

import java.util.HashMap;
import java.util.Map;

public class StyleRegistry {
    private static final Map<TranslateText, HUDStyle> styles = new HashMap<>();

    static {
        styles.put(TranslateText.NORMAL, new StyleNormal());
        styles.put(TranslateText.GLOW, new StyleGlow());
        styles.put(TranslateText.OUTLINE, new StyleOutline());
        styles.put(TranslateText.VANILLA, new StyleVanilla());
        styles.put(TranslateText.OUTLINE_GLOW, new StyleOutlineGlow());
        styles.put(TranslateText.VANILLA_GLOW, new StyleVanillaGlow());
        styles.put(TranslateText.SHADOW, new StyleShadow());
        styles.put(TranslateText.DARK, new StyleDark());
        styles.put(TranslateText.LIGHT, new StyleLight());
        styles.put(TranslateText.RECT, new StyleRect());
        styles.put(TranslateText.MODERN, new StyleModern());
        styles.put(TranslateText.TEXT, new StyleText());
        styles.put(TranslateText.GRADIENT_SIMPLE, new StyleGradient());
    }

    public static HUDStyle getStyle(TranslateText name) {
        return styles.get(name);
    }
}
