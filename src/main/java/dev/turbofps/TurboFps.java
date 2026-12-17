package dev.turbofps;

import net.fabricmc.api.ClientModInitializer;

public class TurboFps implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        Config.load();
    }
}
