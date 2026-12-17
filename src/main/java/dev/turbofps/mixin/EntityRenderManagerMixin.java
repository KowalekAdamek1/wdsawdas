package dev.turbofps.mixin;

import dev.turbofps.Config;
import net.minecraft.client.render.Frustum;
import net.minecraft.client.render.entity.EntityRenderManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.decoration.ItemFrameEntity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityRenderManager.class)
public class EntityRenderManagerMixin {
    @Inject(method = "shouldRender", at = @At("HEAD"), cancellable = true)
    private void turbofps$cull(Entity entity, Frustum frustum, double camX, double camY, double camZ,
                               CallbackInfoReturnable<Boolean> cir) {
        Config c = Config.get();
        int max;
        if (entity instanceof PlayerEntity) max = c.playerDistance;
        else if (entity instanceof ItemEntity) max = c.itemDistance;
        else if (entity instanceof ExperienceOrbEntity) max = c.xpDistance;
        else if (entity instanceof ArmorStandEntity) max = c.armorStandDistance;
        else if (entity instanceof ItemFrameEntity) max = c.itemFrameDistance;
        else max = c.mobDistance;
        if (max > 0 && entity.squaredDistanceTo(camX, camY, camZ) > (double) max * max) {
            cir.setReturnValue(false);
        }
    }
}
