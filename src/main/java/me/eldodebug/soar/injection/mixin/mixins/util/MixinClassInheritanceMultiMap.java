package me.eldodebug.soar.injection.mixin.mixins.util;

import java.util.Collections;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.util.ClassInheritanceMultiMap;

@Mixin(ClassInheritanceMultiMap.class)
public class MixinClassInheritanceMultiMap {

    @Shadow
    @Final
    @Mutable
    private static Set<Class<?>> field_181158_a;

    @Inject(method = "<clinit>", at = @At("RETURN"))
    private static void makeAllKnownThreadSafe(CallbackInfo ci) {
        field_181158_a = Collections.newSetFromMap(new ConcurrentHashMap<Class<?>, Boolean>());
    }
}
