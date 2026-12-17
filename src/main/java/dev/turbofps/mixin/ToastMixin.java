package dev.turbofps.mixin;

import dev.turbofps.Config;
import net.minecraft.client.toast.ToastManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ToastManager.class)
public class ToastMixin {
    @Inject(method = {"add"}, at = @At("HEAD"), cancellable = true)
    private void turbofps$skip(CallbackInfo ci) {
        if (Config.get().noToasts) ci.cancel();
    }
}
