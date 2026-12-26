package pt.soulblade.ui.screens;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import pt.soulblade.ui.core.SoulConfig;

/** Design tokens, drawing helpers and time-based easing. */
final class Ui {
    static final int BG = 0xC0070B16, PANEL = 0xD0101729, SLOT = 0xB0050912, LINE = 0xFF2A4A73,
            CYAN = 0xFF4FD8FF, GOLD = 0xFFD9B46A, TEXT = 0xFFE6EEFF, MUTED = 0xFF8C9AB8;

    static void panel(GuiGraphics g, int x, int y, int w, int h, int border) {
        g.fill(x, y, x + w, y + h, PANEL);
        g.renderOutline(x, y, w, h, border);
        g.fill(x, y, x + 8, y + 1, GOLD);
        g.fill(x, y, x + 1, y + 8, GOLD);
        g.fill(x + w - 8, y + h - 1, x + w, y + h, GOLD);
        g.fill(x + w - 1, y + h - 8, x + w, y + h, GOLD);
    }

    static void button(GuiGraphics g, Font font, int x, int y, int w, Component label, float hover) {
        panel(g, x, y, w, 16, mix(LINE, CYAN, hover));
        g.drawCenteredString(font, label, x + w / 2, y + 4, mix(MUTED, TEXT, hover));
    }

    static void bar(GuiGraphics g, int x, int y, int w, float progress, int color) {
        g.fill(x, y, x + w, y + 4, SLOT);
        g.fill(x, y, x + Math.round(w * Math.max(0, Math.min(1, progress))), y + 4, color);
    }

    static boolean inside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && my >= y && mx < x + w && my < y + h;
    }

    static int mix(int a, int b, float t) {
        int out = 0;
        for (int s = 0; s <= 24; s += 8) {
            int ca = a >>> s & 255, cb = b >>> s & 255;
            out |= Math.round(ca + (cb - ca) * t) << s;
        }
        return out;
    }

    /** 0..1 ease-out progress for an animation that started "age" seconds ago. */
    static float ease(float age, float duration) {
        if (!SoulConfig.ANIMATIONS.get()) return 1;
        float t = Math.max(0, Math.min(1, age / duration));
        return 1 - (1 - t) * (1 - t) * (1 - t);
    }

    static int alpha(int color, float a) {
        return color & 0x00FFFFFF | Math.round((color >>> 24) * Math.max(0, Math.min(1, a))) << 24;
    }

    static float approach(float value, float target, float seconds) {
        if (!SoulConfig.ANIMATIONS.get()) return target;
        return value + (target - value) * (1F - (float) Math.exp(-14F * seconds));
    }
}
