package dev.turbofps.mixin;

import dev.turbofps.Config;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.InactivityFpsLimiter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(InactivityFpsLimiter.class)
public class FpsLimiterMixin {
    @Inject(method = "update", at = @At("RETURN"), cancellable = true)
    private void turbofps$unfocused(CallbackInfoReturnable<Integer> cir) {
        int limit = Config.get().unfocusedFps;
        if (limit > 0 && !MinecraftClient.getInstance().isWindowFocused()) {
            cir.setReturnValue(Math.min(limit, cir.getReturnValue()));
        }
    }
}
