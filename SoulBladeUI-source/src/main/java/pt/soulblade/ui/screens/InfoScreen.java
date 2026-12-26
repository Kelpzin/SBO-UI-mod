package pt.soulblade.ui.screens;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

import java.util.List;
import java.util.function.Supplier;

/** A titled, scrollable list of live text rows. Also used for "not available" modules. */
final class InfoScreen extends SoulScreen {
    record Row(Component label, String value, float progress) {
        static Row text(Component label) { return new Row(label, "", -1); }
        static Row of(String key, String value) {
            return new Row(Component.translatable("soulbladeui." + key), value, -1);
        }
    }

    private final Supplier<List<Row>> rows;
    private int scroll;
    private float shown;

    InfoScreen(String id, Supplier<List<Row>> rows) {
        super(Component.translatable("module.soulbladeui." + id));
        this.rows = rows;
    }

    @Override
    protected void renderContent(GuiGraphics g, int mx, int my, float partial) {
        int w = Math.min(280, width - 20), x = (width - w) / 2, h = height - 40;
        Ui.panel(g, x, 30, w, h, Ui.LINE);
        List<Row> list = rows.get();
        scroll = Math.max(0, Math.min(scroll, list.size() - (h - 8) / 16));
        shown = Ui.approach(shown, 1, delta);
        int y = 36;
        for (int i = scroll; i < list.size() && y + 14 < 30 + h; i++, y += 16) {
            Row r = list.get(i);
            g.drawString(font, r.label(), x + 8, y, r.value().isEmpty() ? Ui.MUTED : Ui.TEXT);
            g.drawString(font, r.value(), x + w - 8 - font.width(r.value()), y, Ui.CYAN);
            if (r.progress() >= 0) Ui.bar(g, x + 8, y + 10, w - 16, r.progress() * shown, Ui.CYAN);
        }
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double amount) {
        scroll -= (int) Math.signum(amount);
        return true;
    }
}
