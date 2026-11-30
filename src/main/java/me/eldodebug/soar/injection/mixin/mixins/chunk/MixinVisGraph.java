package me.eldodebug.soar.injection.mixin.mixins.chunk;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

import me.eldodebug.soar.injection.interfaces.IMixinVisGraph;
import net.minecraft.client.renderer.chunk.VisGraph;

@Mixin(VisGraph.class)
public class MixinVisGraph implements IMixinVisGraph {

    @Unique
    private boolean limitScan;

    @Override
    public void setLimitScan(boolean limitScan) {
        this.limitScan = limitScan;
    }
}
