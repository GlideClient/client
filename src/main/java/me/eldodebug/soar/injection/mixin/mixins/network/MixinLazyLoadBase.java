package me.eldodebug.soar.injection.mixin.mixins.network;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

import net.minecraft.util.LazyLoadBase;

@Mixin(LazyLoadBase.class)
public abstract class MixinLazyLoadBase<T> {

    @Shadow 
    private boolean isLoaded;

    @Shadow 
    private T value;

    @Unique
    private volatile boolean glideLoaded;

    @Shadow 
    protected abstract T load();
    
    @Overwrite
    public T getValue() {
        if (!this.glideLoaded) {
            synchronized (this) {
                if (!this.glideLoaded) {
                    this.value = this.load();
                    this.isLoaded = true;
                    this.glideLoaded = true;
                }
            }
        }

        return this.value;
    }
}
