package dev.turbofps.mixin;

import dev.turbofps.Config;
import dev.turbofps.State;
import dev.turbofps.gui.PauseScreen;
import dev.turbofps.gui.VideoScreen;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.GameMenuScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.option.VideoOptionsScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MinecraftClient.class)
public class ClientMixin {
    @ModifyVariable(method = "setScreen", at = @At("HEAD"), argsOnly = true)
    private Screen turbofps$replaceScreen(Screen screen) {
        if (State.allowVanilla) {
            State.allowVanilla = false;
            return screen;
        }
        MinecraftClient client = (MinecraftClient) (Object) this;
        if (screen instanceof GameMenuScreen menu && menu.shouldShowMenu()
                && Config.get().customPause && client.world != null) {
            return new PauseScreen();
        }
        if (screen instanceof VideoOptionsScreen) {
            return new VideoScreen(client.currentScreen);
        }
        return screen;
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void turbofps$tick(CallbackInfo ci) {
        State.tick((MinecraftClient) (Object) this);
    }
}
