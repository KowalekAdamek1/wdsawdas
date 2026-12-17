package dev.turbofps.mixin;

import dev.turbofps.Config;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.block.entity.BlockEntityRenderManager;
import net.minecraft.client.render.block.entity.state.BlockEntityRenderState;
import net.minecraft.client.render.command.ModelCommandRenderer;
import net.minecraft.util.math.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockEntityRenderManager.class)
public class BlockEntityRenderManagerMixin {
    @Inject(method = "getRenderState", at = @At("HEAD"), cancellable = true)
    private void turbofps$cull(BlockEntity blockEntity, float tickProgress,
                               ModelCommandRenderer.CrumblingOverlayCommand crumbling,
                               CallbackInfoReturnable<BlockEntityRenderState> cir) {
        int max = Config.get().blockEntityDistance;
        if (max <= 0) return;
        BlockPos cam = MinecraftClient.getInstance().gameRenderer.getCamera().getBlockPos();
        BlockPos pos = blockEntity.getPos();
        double dx = pos.getX() - cam.getX();
        double dy = pos.getY() - cam.getY();
        double dz = pos.getZ() - cam.getZ();
        if (dx * dx + dy * dy + dz * dz > (double) max * max) cir.setReturnValue(null);
    }
}
