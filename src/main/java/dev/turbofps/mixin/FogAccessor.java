package dev.turbofps.mixin;

import net.minecraft.client.render.fog.FogRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(FogRenderer.class)
public interface FogAccessor {
    @Accessor("fogEnabled")
    static void turbofps$setFogEnabled(boolean enabled) {
        throw new AssertionError();
    }
}
