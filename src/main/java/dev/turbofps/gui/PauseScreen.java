package dev.turbofps.gui;

import dev.turbofps.State;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.GameMenuScreen;
import net.minecraft.client.gui.screen.OpenToLanScreen;
import net.minecraft.client.gui.screen.StatsScreen;
import net.minecraft.client.gui.screen.advancement.AdvancementsScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.text.Text;

public class PauseScreen extends FlatScreen {
    public PauseScreen() {
        super("Menu pauzy");
    }

    @Override
    protected void draw(DrawContext context) {
        int w = 220;
        int x = (width - w) / 2;
        int y = Math.max(8, height / 2 - 112);
        context.fill(x - 10, y, x + w + 10, y + 224, PANEL);
        context.fill(x - 10, y, x + w + 10, y + 2, ACCENT);
        context.drawCenteredTextWithShadow(textRenderer, "TurboFPS  •  " + client.getCurrentFps() + " FPS", width / 2, y + 12, ACCENT);
        int half = (w - 4) / 2;
        int row = y + 28;

        button(context, x, row, w, 22, "Wróć do gry", false, () -> client.setScreen(null));
        row += 26;
        button(context, x, row, half, 22, "Grafika / FPS", false, () -> client.setScreen(new VideoScreen(this)));
        button(context, x + half + 4, row, half, 22, "Dźwięki", false, () -> client.setScreen(new SoundScreen(this)));
        row += 26;
        button(context, x, row, w, 22, "Wszystkie opcje", false, () -> client.setScreen(new OptionsScreen(this, client.options)));
        row += 26;
        button(context, x, row, half, 22, "Osiągnięcia", false, () ->
                client.setScreen(new AdvancementsScreen(client.player.networkHandler.getAdvancementHandler(), this)));
        button(context, x + half + 4, row, half, 22, "Statystyki", false, () ->
                client.setScreen(new StatsScreen(this, client.player.getStatHandler())));
        row += 26;
        if (client.isIntegratedServerRunning() && !client.getServer().isRemote()) {
            button(context, x, row, w, 22, "Udostępnij w LAN", false, () -> client.setScreen(new OpenToLanScreen(this)));
            row += 26;
        }
        button(context, x, row, w, 22, "Oryginalne menu", false, () -> {
            State.allowVanilla = true;
            client.setScreen(new GameMenuScreen(true));
        });
        row += 26;
        button(context, x, row, w, 22, client.isInSingleplayer() ? "Zapisz i wyjdź" : "Rozłącz", false,
                () -> client.disconnect(Text.translatable("multiplayer.status.quitting")));
    }
}
