package dev.turbofps.mixin;

import dev.turbofps.Config;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityRenderer.class)
public class EntityRendererMixin {
    @Inject(method = "hasLabel", at = @At("HEAD"), cancellable = true)
    private void turbofps$nametags(Entity entity, double distanceSq, CallbackInfoReturnable<Boolean> cir) {
        if (Config.get().noNametags && !(entity instanceof PlayerEntity)) cir.setReturnValue(false);
    }
}
