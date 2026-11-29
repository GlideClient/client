package me.eldodebug.soar.injection.mixin.mixins.settings;

import com.glideclient.lwjgl.input.Keyboard;
import com.glideclient.lwjgl.input.Mouse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

import net.minecraft.client.settings.GameSettings;
import net.minecraft.client.settings.KeyBinding;

@Mixin(GameSettings.class)
public class MixinGameSettings {

    @Overwrite
    public static boolean isKeyDown(KeyBinding key) {
    	
        int keyCode = key.getKeyCode();
        
        if (keyCode != 0 && keyCode < 256) {
            return keyCode < 0 ? Mouse.isButtonDown(keyCode + 100) : Keyboard.isKeyDown(keyCode);
        } else {
            return false;
        }
    }
}
