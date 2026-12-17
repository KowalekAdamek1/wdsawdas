package dev.turbofps.mixin;

import dev.turbofps.Config;
import net.minecraft.client.render.SkyRendering;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SkyRendering.class)
public class SkyMixin {
    @Inject(method = {"renderCelestialBodies"}, at = @At("HEAD"), cancellable = true)
    private void turbofps$skip(CallbackInfo ci) {
        if (Config.get().noSky) ci.cancel();
    }
}
