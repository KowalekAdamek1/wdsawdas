package dev.turbofps.mixin;

import dev.turbofps.Config;
import net.minecraft.client.world.ClientWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientWorld.class)
public class ClientWorldMixin {
    @Inject(method = {"addBlockBreakParticles", "spawnBlockBreakingParticle"}, at = @At("HEAD"), cancellable = true)
    private void turbofps$noBreak(CallbackInfo ci) {
        if (Config.get().noBreakParticles) ci.cancel();
    }
}
