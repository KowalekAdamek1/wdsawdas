package dev.turbofps.mixin;

import dev.turbofps.Config;
import net.minecraft.client.texture.SpriteAtlasTexture;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SpriteAtlasTexture.class)
public class AtlasMixin {
    @Inject(method = {"tickAnimatedSprites"}, at = @At("HEAD"), cancellable = true)
    private void turbofps$skip(CallbackInfo ci) {
        if (Config.get().noAnimations) ci.cancel();
    }
}
