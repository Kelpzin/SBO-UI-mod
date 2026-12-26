package pt.soulblade.ui.screens;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import pt.soulblade.ui.client.ClientSetup;
import pt.soulblade.ui.core.SoulSounds;

/** Common header, back button and navigation. */
class SoulScreen extends Screen {
    private final long opened = System.nanoTime();
    private long last = opened;
    private float backHover;
    protected float delta;

    SoulScreen(Component title) {
        super(title);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    protected float age() {
        return (System.nanoTime() - opened) / 1e9F;
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float partial) {
        long now = System.nanoTime();
        delta = Math.min(0.1F, (now - last) / 1e9F);
        last = now;
        float in = Ui.ease(age(), 0.22F);
        g.fill(0, 0, width, height, Ui.alpha(Ui.BG, 0.4F + 0.6F * in));
        g.drawCenteredString(font, title, width / 2, 10, Ui.GOLD);
        int half = Math.round(60 * in);
        g.fill(width / 2 - half, 22, width / 2 + half, 23, Ui.LINE);
        backHover = Ui.approach(backHover, Ui.inside(mx, my, 6, 6, 52, 16) ? 1 : 0, delta);
        Ui.button(g, font, 6, 6, 52, Component.translatable("gui.back"), backHover);
        g.pose().pushPose();
        g.pose().translate(0, (1 - in) * 14, 0);
        renderContent(g, mx, my, partial);
        g.pose().popPose();
        super.render(g, mx, my, partial);
    }

    protected void renderContent(GuiGraphics g, int mx, int my, float partial) {}

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (button == 0 && Ui.inside(mx, my, 6, 6, 52, 16)) {
            SoulSounds.CLICK.play();
            onClose();
            return true;
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (ClientSetup.OPEN.matches(key, scan)) {
            minecraft.setScreen(null);
            return true;
        }
        return super.keyPressed(key, scan, mods);
    }

    @Override
    public void onClose() {
        SoulSounds.TAB.play();
        minecraft.setScreen(new DashboardScreen());
    }
}
