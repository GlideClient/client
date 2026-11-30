package me.eldodebug.soar.gui.gamemenus.backgrounds;

import me.eldodebug.soar.Glide;
import me.eldodebug.soar.gui.gamemenus.backgrounds.impl.*;
import me.eldodebug.soar.management.nanovg.NanoVGManager;
import me.eldodebug.soar.management.profile.mainmenu.impl.*;
import net.minecraft.client.gui.ScaledResolution;

public class BackgroundsHandler {

    private AbstractBackground currentBackground;
    private Background lastBackground;

    public BackgroundsHandler() {
        selectBackground(Glide.getInstance());
    }

    private void selectBackground(Glide instance) {

        Background background = instance.getProfileManager().getBackgroundManager().getCurrentBackground();

        if (background instanceof DefaultBackground) {
            currentBackground = new DefaultBackgroundRenderer();
        } else if (background instanceof CustomBackground) {
            currentBackground = new CustomBackgroundRenderer();
        } else if (background instanceof PanoramaBackground) {
            currentBackground = new PanoramaBackgroundRenderer();
        } else if (background instanceof ShaderBackground) {
            currentBackground = new ShaderBackgroundRenderer();
        }

        currentBackground.init();

        this.lastBackground = background;
    }

    public void update(float width, float height) {
        currentBackground.update(width, height);
    }

    public void draw(ScaledResolution sr, Glide instance, NanoVGManager nvg, float partialTicks) {
        Background currentBg = instance.getProfileManager().getBackgroundManager().getCurrentBackground();

        if (currentBg != lastBackground) {
            selectBackground(instance);
        }

        currentBackground.draw(sr, instance, nvg, partialTicks);
    }

}