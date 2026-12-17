package dev.turbofps.gui;

import dev.turbofps.Config;
import dev.turbofps.State;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.sound.WeightedSoundSet;
import net.minecraft.registry.Registries;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Wyciszanie pojedynczych dźwięków. */
public class SoundScreen extends FlatScreen {
    private static final String[] TABS = {"Wszystkie", "Ostatnio słyszane", "Wyciszone"};
    private static final int ROW_H = 24;

    private record Entry(String id, String name) {}

    private final Screen parent;
    private final List<Entry> all = new ArrayList<>();
    private List<Entry> shown = new ArrayList<>();
    private String query = "";
    private int tab = 0;
    private int scroll = 0;

    public SoundScreen(Screen parent) {
        super("Dźwięki");
        this.parent = parent;
    }

    @Override
    protected void init() {
        if (all.isEmpty()) {
            for (Identifier id : Registries.SOUND_EVENT.getIds()) {
                all.add(entry(id.toString()));
            }
            all.sort((a, b) -> a.id.compareTo(b.id));
        }
        int w = Math.min(420, width - 16);
        TextFieldWidget search = new TextFieldWidget(textRenderer, (width - w) / 2, 50, w, 18, Text.literal("Szukaj"));
        search.setMaxLength(80);
        search.setPlaceholder(Text.literal("Szukaj, np. wagonik albo minecart"));
        search.setText(query);
        search.setChangedListener(text -> {
            query = text;
            filter();
        });
        addDrawableChild(search);
        setInitialFocus(search);
        filter();
    }

    private Entry entry(String id) {
        String name = id;
        WeightedSoundSet set = client.getSoundManager().get(Identifier.of(id));
        if (set != null && set.getSubtitle() != null) name = set.getSubtitle().getString();
        return new Entry(id, name);
    }

    private void filter() {
        String q = query.toLowerCase(Locale.ROOT).trim();
        List<Entry> source = all;
        if (tab == 1) {
            source = new ArrayList<>();
            synchronized (State.recentSounds) {
                for (String id : State.recentSounds) source.add(entry(id));
            }
        }
        shown = new ArrayList<>();
        for (Entry e : source) {
            if (tab == 2 && !Config.get().mutedSounds.contains(e.id)) continue;
            if (q.isEmpty() || e.id.contains(q) || e.name.toLowerCase(Locale.ROOT).contains(q)) shown.add(e);
        }
        scroll = 0;
    }

    @Override
    protected void draw(DrawContext context) {
        int w = Math.min(420, width - 16);
        int x = (width - w) / 2;
        context.fill(x - 4, 4, x + w + 4, height - 4, PANEL);
        context.drawTextWithShadow(textRenderer, "Dźwięki — kliknij, aby wyciszyć", x + 4, 12, ACCENT);

        int tw = w / TABS.length;
        for (int i = 0; i < TABS.length; i++) {
            int index = i;
            button(context, x + i * tw, 28, tw - 2, 18, TABS[i], tab == i, () -> {
                tab = index;
                filter();
            });
        }

        int top = 74;
        int visible = Math.max(1, (height - 34 - top) / ROW_H);
        scroll = Math.max(0, Math.min(scroll, shown.size() - visible));
        for (int i = scroll; i < Math.min(shown.size(), scroll + visible); i++) {
            Entry e = shown.get(i);
            int y = top + (i - scroll) * ROW_H;
            boolean muted = Config.get().mutedSounds.contains(e.id);
            context.drawTextWithShadow(textRenderer, textRenderer.trimToWidth(e.name, w - 90), x + 4, y + 3, muted ? GRAY : WHITE);
            context.drawTextWithShadow(textRenderer, textRenderer.trimToWidth(e.id, w - 90), x + 4, y + 13, 0xFF6B7486);
            button(context, x + w - 80, y + 2, 78, 20, muted ? "Wyciszony" : "Gra", muted, () -> {
                if (!Config.get().mutedSounds.remove(e.id)) Config.get().mutedSounds.add(e.id);
            });
        }

        int third = w / 3;
        button(context, x, height - 28, third - 2, 20, "Wycisz widoczne", false,
                () -> shown.forEach(e -> Config.get().mutedSounds.add(e.id)));
        button(context, x + third, height - 28, third - 2, 20, "Włącz widoczne", false,
                () -> shown.forEach(e -> Config.get().mutedSounds.remove(e.id)));
        button(context, x + 2 * third, height - 28, third - 2, 20, "Gotowe", false, this::close);
    }

    @Override
    public boolean mouseScrolled(double x, double y, double horizontal, double vertical) {
        scroll -= (int) Math.signum(vertical) * 2;
        return true;
    }

    @Override
    public void removed() {
        Config.save();
    }

    @Override
    public void close() {
        client.setScreen(parent);
    }
}
