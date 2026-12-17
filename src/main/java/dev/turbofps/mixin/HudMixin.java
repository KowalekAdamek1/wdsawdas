package dev.turbofps.mixin;

import dev.turbofps.Config;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.render.RenderTickCounter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameHud.class)
public class HudMixin {
    private static final String CTX = "(Lnet/minecraft/client/gui/DrawContext;Lnet/minecraft/client/render/RenderTickCounter;)V";

    @Inject(method = "render", at = @At("TAIL"))
    private void turbofps$fps(DrawContext context, RenderTickCounter counter, CallbackInfo ci) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (!Config.get().showFps || client.options.hudHidden) return;
        String text = client.getCurrentFps() + " FPS";
        int w = client.textRenderer.getWidth(text);
        context.fill(3, 3, w + 11, 16, 0x90000000);
        context.drawTextWithShadow(client.textRenderer, text, 7, 6, 0xFF55FFAA);
    }

    @Inject(method = "renderScoreboardSidebar" + CTX, at = @At("HEAD"), cancellable = true)
    private void turbofps$scoreboard(CallbackInfo ci) {
        if (Config.get().noScoreboard) ci.cancel();
    }

    @Inject(method = "renderBossBarHud", at = @At("HEAD"), cancellable = true)
    private void turbofps$bossbar(CallbackInfo ci) {
        if (Config.get().noBossBar) ci.cancel();
    }

    @Inject(method = "renderStatusEffectOverlay", at = @At("HEAD"), cancellable = true)
    private void turbofps$effects(CallbackInfo ci) {
        if (Config.get().noEffectIcons) ci.cancel();
    }

    @Inject(method = {"renderPortalOverlay", "renderNauseaOverlay", "renderOverlay"}, at = @At("HEAD"), cancellable = true)
    private void turbofps$overlays(CallbackInfo ci) {
        if (Config.get().noScreenOverlays) ci.cancel();
    }
}
