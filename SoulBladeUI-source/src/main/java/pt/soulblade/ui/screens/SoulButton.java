package pt.soulblade.ui.screens;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

/** Themed button with a hover transition. */
final class SoulButton extends Button {
    private float hover;
    private long last = System.nanoTime();

    SoulButton(int x, int y, int w, Component label, OnPress action) {
        super(x, y, w, 16, label, action, DEFAULT_NARRATION);
    }

    @Override
    public void renderWidget(GuiGraphics g, int mx, int my, float partial) {
        long now = System.nanoTime();
        hover = Ui.approach(hover, isHoveredOrFocused() ? 1 : 0, Math.min(0.1F, (now - last) / 1e9F));
        last = now;
        Ui.button(g, Minecraft.getInstance().font, getX(), getY(), width, getMessage(), hover);
    }
}
