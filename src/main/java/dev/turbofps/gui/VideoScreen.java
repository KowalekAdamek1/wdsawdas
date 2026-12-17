package dev.turbofps.gui;

import dev.turbofps.Config;
import dev.turbofps.State;
import dev.turbofps.mixin.FogAccessor;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.option.VideoOptionsScreen;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.option.SimpleOption;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import java.util.function.IntFunction;
import java.util.function.IntSupplier;
import java.util.function.Supplier;

public class VideoScreen extends FlatScreen {
    /** Wiersz ustawienia. Przełącznik: slider=false. */
    private record Row(String name, boolean slider, int min, int max, int step,
                       IntSupplier get, IntConsumer set, IntFunction<String> label) {}

    private static final String[] TABS = {"Presety", "Świat", "Encje", "Efekty", "HUD", "Ekran"};
    private static final int ROW_H = 22;

    private final Screen parent;
    private final List<Row> rows = new ArrayList<>();
    private int tab = 0;
    private int scroll = 0;
    private Row dragging;
    private int sliderX;
    private int sliderW;
    private final int startMipmap;
    private final boolean startLeaves;

    public VideoScreen(Screen parent) {
        super("Grafika i FPS");
        this.parent = parent;
        GameOptions o = MinecraftClient.getInstance().options;
        startMipmap = o.getMipmapLevels().getValue();
        startLeaves = o.getCutoutLeaves().getValue();
    }

    @Override
    protected void init() {
        build();
    }

    // ---------- budowanie listy ustawień ----------

    private void toggle(String name, BooleanSupplier get, Consumer<Boolean> set) {
        rows.add(new Row(name, false, 0, 1, 1, () -> get.getAsBoolean() ? 1 : 0, v -> set.accept(v == 1),
                v -> v == 1 ? "TAK" : "NIE"));
    }

    private void option(String name, Supplier<SimpleOption<Boolean>> option) {
        toggle(name, () -> option.get().getValue(), v -> option.get().setValue(v));
    }

    private void slider(String name, int min, int max, int step, IntSupplier get, IntConsumer set, IntFunction<String> label) {
        rows.add(new Row(name, true, min, max, step, get, set, label));
    }

    private void intOption(String name, SimpleOption<Integer> option, int min, int max, IntFunction<String> label) {
        slider(name, min, max, 1, option::getValue, option::setValue, label);
    }

    private void percentOption(String name, SimpleOption<Double> option, int min, int max) {
        slider(name, min, max, 5, () -> (int) Math.round(option.getValue() * 100), v -> option.setValue(v / 100.0), v -> v + "%");
    }

    /** Opcja typu enum: kliknięcie przełącza na kolejną wartość. */
    private <T> void cycle(String name, SimpleOption<T> option, String... names) {
        Object[] values = ((Enum<?>) option.getValue()).getDeclaringClass().getEnumConstants();
        rows.add(new Row(name, false, 0, values.length - 1, 1,
                () -> ((Enum<?>) option.getValue()).ordinal(),
                v -> setEnum(option, values[v]),
                v -> v < names.length ? names[v] : String.valueOf(values[v])));
    }

    @SuppressWarnings("unchecked")
    private static <T> void setEnum(SimpleOption<T> option, Object value) {
        option.setValue((T) value);
    }

    private void distance(String name, IntSupplier get, IntConsumer set) {
        slider(name, 0, 128, 8, get, set, v -> v == 0 ? "bez limitu" : v + " bl.");
    }

    private void build() {
        rows.clear();
        scroll = 0;
        Config c = Config.get();
        GameOptions o = client.options;
        switch (tab) {
            case 0 -> {
                toggle("Auto FPS (samo zmienia render distance)", () -> c.autoFps, v -> c.autoFps = v);
                slider("Auto FPS: cel", 30, 240, 10, () -> c.autoTarget, v -> c.autoTarget = v, v -> v + " FPS");
                slider("Auto FPS: maks. render distance", 4, 32, 1, () -> c.autoMaxDistance, v -> c.autoMaxDistance = v, String::valueOf);
                toggle("Własne menu ESC", () -> c.customPause, v -> c.customPause = v);
            }
            case 1 -> {
                intOption("Render distance", o.getViewDistance(), 2, 32, v -> v + " chunków");
                intOption("Simulation distance", o.getSimulationDistance(), 5, 32, v -> v + " chunków");
                cycle("Aktualizacja chunków", o.getChunkBuilderMode(), "w tle", "przy graczu", "w pobliżu");
                intOption("Mieszanie biomów", o.getBiomeBlendRadius(), 0, 7, String::valueOf);
                intOption("Mipmapy", o.getMipmapLevels(), 0, 4, String::valueOf);
                option("Gładkie oświetlenie", o::getAo);
                option("Ładne liście", o::getCutoutLeaves);
                cycle("Chmury", o.getCloudRenderMode(), "wyłączone", "szybkie", "ładne");
                intOption("Zasięg pogody", o.getWeatherRadius(), 3, 10, String::valueOf);
                toggle("Wyłącz deszcz i śnieg", () -> c.noWeather, v -> c.noWeather = v);
                toggle("Wyłącz słońce, księżyc i gwiazdy", () -> c.noSky, v -> c.noSky = v);
                toggle("Wyłącz mgłę", () -> c.noFog, v -> c.noFog = v);
                toggle("Wyłącz animacje tekstur", () -> c.noAnimations, v -> c.noAnimations = v);
            }
            case 2 -> {
                percentOption("Zasięg encji (vanilla)", o.getEntityDistanceScaling(), 50, 500);
                option("Cienie encji", o::getEntityShadows);
                distance("Przedmioty na ziemi", () -> c.itemDistance, v -> c.itemDistance = v);
                distance("Kulki XP", () -> c.xpDistance, v -> c.xpDistance = v);
                distance("Stojaki na zbroję", () -> c.armorStandDistance, v -> c.armorStandDistance = v);
                distance("Ramki", () -> c.itemFrameDistance, v -> c.itemFrameDistance = v);
                distance("Moby i pozostałe", () -> c.mobDistance, v -> c.mobDistance = v);
                distance("Gracze", () -> c.playerDistance, v -> c.playerDistance = v);
                distance("Skrzynie, tabliczki itp.", () -> c.blockEntityDistance, v -> c.blockEntityDistance = v);
                toggle("Ukryj nazwy (poza graczami)", () -> c.noNametags, v -> c.noNametags = v);
            }
            case 3 -> {
                cycle("Cząsteczki (vanilla)", o.getParticles(), "wszystkie", "mniej", "minimum");
                slider("Ile cząsteczek pokazywać", 0, 100, 10, () -> c.particlePercent, v -> c.particlePercent = v, v -> v + "%");
                toggle("Wyłącz cząsteczki wybuchów", () -> c.noExplosions, v -> c.noExplosions = v);
                toggle("Wyłącz dym", () -> c.noSmoke, v -> c.noSmoke = v);
                toggle("Wyłącz cząsteczki kopania", () -> c.noBreakParticles, v -> c.noBreakParticles = v);
                option("Bujanie kamery", o::getBobView);
                percentOption("Efekty zniekształceń", o.getDistortionEffectScale(), 0, 100);
                percentOption("Efekty zmiany FOV", o.getFovEffectScale(), 0, 100);
            }
            case 4 -> {
                toggle("Licznik FPS", () -> c.showFps, v -> c.showFps = v);
                option("Winieta", o::getVignette);
                toggle("Ukryj scoreboard", () -> c.noScoreboard, v -> c.noScoreboard = v);
                toggle("Ukryj bossbar", () -> c.noBossBar, v -> c.noBossBar = v);
                toggle("Ukryj ikony efektów", () -> c.noEffectIcons, v -> c.noEffectIcons = v);
                toggle("Ukryj nakładki (dynia, portal, śnieg)", () -> c.noScreenOverlays, v -> c.noScreenOverlays = v);
                toggle("Ukryj ogień na ekranie", () -> c.noFireOverlay, v -> c.noFireOverlay = v);
                toggle("Wyłącz powiadomienia (toasty)", () -> c.noToasts, v -> c.noToasts = v);
                intOption("Rozmycie tła menu", o.getMenuBackgroundBlurriness(), 0, 10, String::valueOf);
            }
            default -> {
                slider("Limit FPS", 10, 260, 10, () -> o.getMaxFps().getValue(), v -> o.getMaxFps().setValue(v),
                        v -> v >= 260 ? "bez limitu" : v + " FPS");
                option("VSync", o::getEnableVsync);
                option("Pełny ekran", o::getFullscreen);
                slider("FPS gdy gra w tle", 0, 60, 5, () -> c.unfocusedFps, v -> c.unfocusedFps = v,
                        v -> v == 0 ? "bez zmian" : v + " FPS");
                percentOption("Jasność", o.getGamma(), 0, 100);
            }
        }
    }

    // ---------- presety ----------

    private void preset(int level) {
        Config c = Config.get();
        GameOptions o = client.options;
        boolean max = level == 0;
        boolean mid = level == 1;
        o.getViewDistance().setValue(max ? 6 : mid ? 10 : 16);
        o.getSimulationDistance().setValue(max ? 5 : mid ? 8 : 12);
        o.getMaxFps().setValue(260);
        o.getEnableVsync().setValue(false);
        o.getEntityShadows().setValue(!max);
        o.getAo().setValue(!max);
        o.getCutoutLeaves().setValue(!max);
        o.getVignette().setValue(!max);
        o.getBiomeBlendRadius().setValue(max ? 0 : mid ? 1 : 3);
        o.getMipmapLevels().setValue(max ? 0 : 4);
        o.getWeatherRadius().setValue(max ? 3 : mid ? 5 : 10);
        o.getEntityDistanceScaling().setValue(max ? 0.5 : 1.0);
        cycleTo(o.getCloudRenderMode(), max ? 0 : mid ? 1 : 2);
        cycleTo(o.getParticles(), max ? 2 : mid ? 1 : 0);

        c.itemDistance = max ? 24 : mid ? 48 : 0;
        c.xpDistance = max ? 16 : mid ? 32 : 0;
        c.armorStandDistance = max ? 32 : mid ? 64 : 0;
        c.itemFrameDistance = max ? 24 : mid ? 48 : 0;
        c.mobDistance = max ? 48 : mid ? 80 : 0;
        c.playerDistance = 0;
        c.blockEntityDistance = max ? 32 : mid ? 64 : 0;
        c.particlePercent = max ? 30 : mid ? 70 : 100;
        c.noExplosions = max;
        c.noSmoke = max;
        c.noBreakParticles = max;
        c.noWeather = max;
        c.noSky = max;
        c.noFog = max;
        c.noAnimations = max;
        build();
    }

    private <T> void cycleTo(SimpleOption<T> option, int index) {
        setEnum(option, ((Enum<?>) option.getValue()).getDeclaringClass().getEnumConstants()[index]);
    }

    // ---------- rysowanie i sterowanie ----------

    @Override
    protected void draw(DrawContext context) {
        int w = Math.min(420, width - 16);
        int x = (width - w) / 2;
        context.fill(x - 4, 4, x + w + 4, height - 4, PANEL);
        context.drawTextWithShadow(textRenderer, "Grafika i FPS", x + 4, 12, ACCENT);
        String fps = client.getCurrentFps() + " FPS";
        context.drawTextWithShadow(textRenderer, fps, x + w - textRenderer.getWidth(fps) - 4, 12, WHITE);

        int tw = w / TABS.length;
        for (int i = 0; i < TABS.length; i++) {
            int index = i;
            button(context, x + i * tw, 28, tw - 2, 18, TABS[i], tab == i, () -> {
                tab = index;
                build();
            });
        }

        int top = 52;
        if (tab == 0) {
            int third = w / 3;
            String[] names = {"MAX FPS", "Balans", "Jakość"};
            for (int i = 0; i < 3; i++) {
                int level = i;
                button(context, x + i * third, top, third - 2, 24, names[i], false, () -> preset(level));
            }
            top += 30;
        }

        int bottom = height - 34;
        int visible = Math.max(1, (bottom - top) / ROW_H);
        scroll = Math.max(0, Math.min(scroll, rows.size() - visible));
        sliderW = Math.min(140, w / 3);
        sliderX = x + w - sliderW - 4;
        for (int i = scroll; i < Math.min(rows.size(), scroll + visible); i++) {
            Row row = rows.get(i);
            int y = top + (i - scroll) * ROW_H;
            context.drawTextWithShadow(textRenderer, row.name, x + 4, y + 6, GRAY);
            int value = row.get.getAsInt();
            String label = row.label.apply(value);
            if (row.slider) {
                context.fill(sliderX, y + 2, sliderX + sliderW, y + 20, BUTTON);
                double part = Math.max(0, Math.min(1, (value - row.min) / (double) (row.max - row.min)));
                context.fill(sliderX, y + 18, sliderX + (int) (part * sliderW), y + 20, ACCENT);
                context.drawCenteredTextWithShadow(textRenderer, label, sliderX + sliderW / 2, y + 6, WHITE);
            } else {
                boolean on = row.max == 1 && value == 1;
                button(context, sliderX, y + 2, sliderW, 18, label, on,
                        () -> row.set.accept(value >= row.max ? 0 : value + 1));
            }
        }

        int third = w / 3;
        button(context, x, height - 28, third - 2, 20, "Dźwięki", false, () -> client.setScreen(new SoundScreen(this)));
        button(context, x + third, height - 28, third - 2, 20, "Oryginalne opcje", false, () -> {
            State.allowVanilla = true;
            client.setScreen(new VideoOptionsScreen(this, client, client.options));
        });
        button(context, x + 2 * third, height - 28, third - 2, 20, "Gotowe", false, this::close);
    }

    private void drag(Row row) {
        double part = Math.max(0, Math.min(1, (mouseX - sliderX) / (double) sliderW));
        int steps = (int) Math.round(part * (row.max - row.min) / row.step);
        int value = Math.min(row.max, row.min + steps * row.step);
        if (value != row.get.getAsInt()) row.set.accept(value);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        int top = tab == 0 ? 82 : 52;
        if (click.button() == 0 && mouseX >= sliderX && mouseX <= sliderX + sliderW
                && mouseY >= top && mouseY < height - 34) {
            int index = scroll + (mouseY - top) / ROW_H;
            if (index < rows.size() && rows.get(index).slider) {
                dragging = rows.get(index);
                drag(dragging);
                return true;
            }
        }
        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean mouseDragged(Click click, double deltaX, double deltaY) {
        if (dragging != null) {
            drag(dragging);
            return true;
        }
        return super.mouseDragged(click, deltaX, deltaY);
    }

    @Override
    public boolean mouseReleased(Click click) {
        dragging = null;
        return super.mouseReleased(click);
    }

    @Override
    public boolean mouseScrolled(double x, double y, double horizontal, double vertical) {
        scroll -= (int) Math.signum(vertical);
        return true;
    }

    @Override
    public void removed() {
        Config.save();
        client.options.write();
        FogAccessor.turbofps$setFogEnabled(!Config.get().noFog);
    }

    @Override
    public void close() {
        int mipmap = client.options.getMipmapLevels().getValue();
        if (mipmap != startMipmap) {
            client.setMipmapLevels(mipmap);
            client.reloadResourcesConcurrently();
        }
        if (client.world != null && client.options.getCutoutLeaves().getValue() != startLeaves) {
            client.worldRenderer.reload();
        }
        client.setScreen(parent);
    }
}
