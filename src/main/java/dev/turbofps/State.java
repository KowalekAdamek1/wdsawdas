package dev.turbofps;

import dev.turbofps.mixin.FogAccessor;
import net.minecraft.client.MinecraftClient;

import java.util.ArrayDeque;
import java.util.Deque;

/** Stan działania (nie jest zapisywany). */
public final class State {
    /** true = następne setScreen ma otworzyć oryginalny ekran Minecrafta */
    public static boolean allowVanilla = false;

    public static final Deque<String> recentSounds = new ArrayDeque<>();

    private static int ticks = 0;
    private static boolean fogApplied = false;

    public static void heard(String id) {
        synchronized (recentSounds) {
            recentSounds.remove(id);
            recentSounds.addFirst(id);
            while (recentSounds.size() > 40) recentSounds.removeLast();
        }
    }

    /** Auto FPS: co 10 sekund dopasowuje render distance do celu. */
    public static void tick(MinecraftClient client) {
        Config c = Config.get();
        if (!fogApplied && client.world != null) {
            fogApplied = true;
            if (c.noFog) FogAccessor.turbofps$setFogEnabled(false);
        }
        if (!c.autoFps || client.world == null || client.currentScreen != null || !client.isWindowFocused()) {
            ticks = 0;
            return;
        }
        if (++ticks < 200) return;
        ticks = 0;
        int fps = client.getCurrentFps();
        int distance = client.options.getViewDistance().getValue();
        if (fps < c.autoTarget * 0.9 && distance > 2) {
            client.options.getViewDistance().setValue(distance - 1);
        } else if (fps > c.autoTarget * 1.4 && distance < c.autoMaxDistance) {
            client.options.getViewDistance().setValue(distance + 1);
        }
    }
}
