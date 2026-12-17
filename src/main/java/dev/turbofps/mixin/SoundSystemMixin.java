package dev.turbofps.mixin;

import dev.turbofps.Config;
import dev.turbofps.State;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.client.sound.SoundSystem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(SoundSystem.class)
public class SoundSystemMixin {
    @Inject(method = "play(Lnet/minecraft/client/sound/SoundInstance;)Lnet/minecraft/client/sound/SoundSystem$PlayResult;",
            at = @At("HEAD"))
    private void turbofps$remember(SoundInstance sound, CallbackInfoReturnable<SoundSystem.PlayResult> cir) {
        State.heard(sound.getId().toString());
    }

    // Głośność 0 działa też na dźwięki, które już lecą w pętli (np. wagonik).
    @Inject(method = "getAdjustedVolume(Lnet/minecraft/client/sound/SoundInstance;)F",
            at = @At("HEAD"), cancellable = true)
    private void turbofps$mute(SoundInstance sound, CallbackInfoReturnable<Float> cir) {
        if (Config.get().mutedSounds.contains(sound.getId().toString())) {
            cir.setReturnValue(0.0F);
        }
    }
}
