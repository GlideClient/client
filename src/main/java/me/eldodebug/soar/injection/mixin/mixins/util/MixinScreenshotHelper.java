package me.eldodebug.soar.injection.mixin.mixins.util;

import java.io.File;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import me.eldodebug.soar.management.mods.impl.AsyncScreenshotMod;
import me.eldodebug.soar.management.mods.impl.asyncscreenshot.AsyncScreenshots;
import net.minecraft.client.shader.Framebuffer;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.ScreenShotHelper;

@Mixin(ScreenShotHelper.class)
public class MixinScreenshotHelper {

    @Inject(method = "saveScreenshot(Ljava/io/File;Ljava/lang/String;IILnet/minecraft/client/shader/Framebuffer;)Lnet/minecraft/util/IChatComponent;", at = @At("HEAD"), cancellable = true)
    private static void screenshotManager(File gameDirectory, String screenshotName, int width, int height, Framebuffer buffer, CallbackInfoReturnable<IChatComponent> cir) {

        if (AsyncScreenshotMod.getInstance().isToggled()) {
            AsyncScreenshots.requestScreenshot();
            cir.setReturnValue(null);
        }
    }

    @Overwrite
    private static File getTimestampedPNGFileForDirectory(File gameDirectory) {
        return AsyncScreenshots.getTimestampedPNGFileForDirectory();
    }
}
