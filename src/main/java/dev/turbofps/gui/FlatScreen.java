package dev.turbofps.gui;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;

/** Wspólna baza: płaskie, własne przyciski rysowane bez tekstur Minecrafta. */
public abstract class FlatScreen extends Screen {
    protected static final int ACCENT = 0xFF33D69F;
    protected static final int PANEL = 0xE0161A22;
    protected static final int BUTTON = 0xFF232A36;
    protected static final int HOVER = 0xFF313B4C;
    protected static final int WHITE = 0xFFFFFFFF;
    protected static final int GRAY = 0xFF9AA4B5;

    private record Hit(int x, int y, int w, int h, Runnable action) {}

    private final List<Hit> hits = new ArrayList<>();
    protected int mouseX;
    protected int mouseY;

    protected FlatScreen(String title) {
        super(Text.literal(title));
    }

    @Override
    public void renderBackground(DrawContext context, int mx, int my, float delta) {
        context.fill(0, 0, width, height, client.world == null ? 0xFF0D1016 : 0xA0080A0E);
    }

    @Override
    public void render(DrawContext context, int mx, int my, float delta) {
        mouseX = mx;
        mouseY = my;
        hits.clear();
        draw(context);
        super.render(context, mx, my, delta);
    }

    protected abstract void draw(DrawContext context);

    protected boolean hovered(int x, int y, int w, int h) {
        return mouseX >= x && mouseX < x + w && mouseY >= y && mouseY < y + h;
    }

    protected void button(DrawContext context, int x, int y, int w, int h, String label, boolean active, Runnable action) {
        context.fill(x, y, x + w, y + h, hovered(x, y, w, h) ? HOVER : BUTTON);
        if (active) context.fill(x, y + h - 2, x + w, y + h, ACCENT);
        context.drawCenteredTextWithShadow(textRenderer, label, x + w / 2, y + (h - 8) / 2, active ? ACCENT : WHITE);
        hits.add(new Hit(x, y, w, h, action));
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        if (super.mouseClicked(click, doubled)) return true;
        if (click.button() != 0) return false;
        for (Hit hit : hits) {
            if (hovered(hit.x, hit.y, hit.w, hit.h)) {
                hit.action.run();
                return true;
            }
        }
        return false;
    }
}
