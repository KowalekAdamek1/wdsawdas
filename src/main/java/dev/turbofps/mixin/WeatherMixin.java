package dev.turbofps.mixin;

import dev.turbofps.Config;
import net.minecraft.client.render.WeatherRendering;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(WeatherRendering.class)
public class WeatherMixin {
    @Inject(method = {"renderPrecipitation", "addParticlesAndSound"}, at = @At("HEAD"), cancellable = true)
    private void turbofps$skip(CallbackInfo ci) {
        if (Config.get().noWeather) ci.cancel();
    }
}
