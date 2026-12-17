package dev.turbofps;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Set;

/** Ustawienia moda, zapisywane w config/turbofps.json */
public class Config {
    public boolean customPause = true;
    public boolean showFps = true;

    // odległości w blokach, 0 = bez limitu
    public int itemDistance = 0;
    public int xpDistance = 0;
    public int armorStandDistance = 0;
    public int itemFrameDistance = 0;
    public int mobDistance = 0;
    public int playerDistance = 0;
    public int blockEntityDistance = 0;

    public int particlePercent = 100;
    public boolean noExplosions = false;
    public boolean noSmoke = false;
    public boolean noBreakParticles = false;

    public boolean noWeather = false;
    public boolean noSky = false;
    public boolean noFog = false;
    public boolean noAnimations = false;
    public boolean noNametags = false;
    public boolean noScoreboard = false;
    public boolean noBossBar = false;
    public boolean noEffectIcons = false;
    public boolean noScreenOverlays = false;
    public boolean noFireOverlay = false;
    public boolean noToasts = false;

    public int unfocusedFps = 15;
    public boolean autoFps = false;
    public int autoTarget = 60;
    public int autoMaxDistance = 12;

    public Set<String> mutedSounds = new HashSet<>();

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static Config instance = new Config();

    public static Config get() {
        return instance;
    }

    private static Path path() {
        return FabricLoader.getInstance().getConfigDir().resolve("turbofps.json");
    }

    public static void load() {
        try {
            if (Files.exists(path())) {
                Config c = GSON.fromJson(Files.readString(path()), Config.class);
                if (c != null) instance = c;
            }
        } catch (IOException | RuntimeException e) {
            System.err.println("[TurboFPS] Nie można wczytać configu: " + e);
        }
        if (instance.mutedSounds == null) instance.mutedSounds = new HashSet<>();
    }

    public static void save() {
        try {
            Files.writeString(path(), GSON.toJson(instance));
        } catch (IOException e) {
            System.err.println("[TurboFPS] Nie można zapisać configu: " + e);
        }
    }
}
