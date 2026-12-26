package pt.soulblade.ui.screens;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import org.lwjgl.glfw.GLFW;
import pt.soulblade.ui.SoulBladeUI;
import pt.soulblade.ui.api.ModuleRegistry;
import pt.soulblade.ui.client.ClientSetup;
import pt.soulblade.ui.core.SoulSounds;

import java.util.ArrayList;
import java.util.List;

public final class DashboardScreen extends SoulScreen {
    private final List<ModuleRegistry.Module> modules = new ArrayList<>(ModuleRegistry.all());
    private final float[] hover = new float[modules.size()];
    private int selected = -1, lastMx = -1, lastMy = -1;
    private int cols, cardW, cardH, left, top;
    private boolean openSound;
    private long exitStart;
    private int opening = -1;
    private boolean closing, done;

    public DashboardScreen() {
        super(Component.literal("SOUL BLADE ONLINE"));
    }

    @Override
    protected void init() {
        cols = width >= 420 ? 4 : 3;
        int rows = (modules.size() + cols - 1) / cols;
        cardW = Math.min(100, (width - 20) / cols - 6);
        cardH = Math.min(64, (height - 36) / rows - 6);
        left = (width - cols * (cardW + 6) + 6) / 2;
        top = Math.max(30, (height - rows * (cardH + 6)) / 2 + 8);
        if (!openSound) {
            openSound = true;
            SoulSounds.OPEN.play();
        }
    }

    private int cardAt(double mx, double my) {
        for (int i = 0; i < modules.size(); i++) {
            if (Ui.inside(mx, my, left + i % cols * (cardW + 6), top + i / cols * (cardH + 6), cardW, cardH)) return i;
        }
        return -1;
    }

    @Override
    protected void renderContent(GuiGraphics g, int mx, int my, float partial) {
        if (mx != lastMx || my != lastMy) {
            int at = cardAt(mx, my);
            if (at >= 0 && at != selected) SoulSounds.HOVER.play();
            selected = at;
            lastMx = mx;
            lastMy = my;
        }
        float out = exitStart == 0 ? 0 : Ui.ease((System.nanoTime() - exitStart) / 1e9F, 0.18F);
        if (exitStart != 0 && out >= 1 && !done) {
            done = true;
            // Change screens after this frame, never in the middle of rendering it.
            minecraft.tell(() -> minecraft.setScreen(closing ? null : modules.get(opening).screen().get()));
        }
        for (int i = 0; i < modules.size(); i++) {
            ModuleRegistry.Module m = modules.get(i);
            hover[i] = Ui.approach(hover[i], i == selected ? 1 : 0, delta);
            float in = Math.max(0, Math.min(1, (age() - i * 0.025F) / 0.18F));
            boolean chosen = i == opening;
            if (out >= 1 && !chosen) continue;
            int slide = Math.round((1 - in) * 10 + (chosen ? 0 : out * 24));
            int x = left + i % cols * (cardW + 6);
            int y = top + i / cols * (cardH + 6) + slide - Math.round(hover[i] * 2);
            g.pose().pushPose();
            if (chosen) {
                float grow = 1 + 0.12F * out;
                g.pose().translate(x + cardW / 2F, y + cardH / 2F, 10);
                g.pose().scale(grow, grow, 1);
                g.pose().translate(-x - cardW / 2F, -y - cardH / 2F, 0);
                g.renderOutline(x - 2, y - 2, cardW + 4, cardH + 4, Ui.alpha(Ui.CYAN, 1 - out * 0.5F));
            }
            Ui.panel(g, x, y, cardW, cardH, Ui.mix(Ui.LINE, Ui.CYAN, hover[i]));
            g.fill(x + 1, y + 1, x + cardW - 1, y + cardH - 1, Ui.mix(0x004FD8FF, 0x224FD8FF, hover[i]));

            int icon = Math.max(16, Math.min(24, cardH - 28));
            g.blit(new ResourceLocation(SoulBladeUI.ID, "textures/gui/icons/" + m.id() + ".png"),
                    x + (cardW - icon) / 2, y + 4, icon, icon, 0, 0, 32, 32, 32, 32);
            g.drawCenteredString(font, Component.translatable("module.soulbladeui." + m.id()),
                    x + cardW / 2, y + icon + 7, Ui.mix(Ui.TEXT, Ui.CYAN, hover[i]));
            Component desc = Component.translatable("module.soulbladeui." + m.id() + ".desc");
            if (cardH >= 52 && font.width(desc) <= cardW - 6) {
                g.drawCenteredString(font, desc, x + cardW / 2, y + icon + 18, Ui.MUTED);
            }
            g.pose().popPose();
        }
    }

    private void open(int index) {
        if (index < 0 || exitStart != 0) return;
        SoulSounds.SELECT.play();
        opening = index;
        exitStart = System.nanoTime();
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        int at = cardAt(mx, my);
        if (button == 0 && at >= 0) {
            open(at);
            return true;
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (ClientSetup.OPEN.matches(key, scan)) {
            onClose();
            return true;
        }
        int step = switch (key) {
            case GLFW.GLFW_KEY_LEFT -> -1;
            case GLFW.GLFW_KEY_RIGHT -> 1;
            case GLFW.GLFW_KEY_UP -> -cols;
            case GLFW.GLFW_KEY_DOWN -> cols;
            default -> 0;
        };
        if (step != 0) {
            selected = selected < 0 ? 0 : Math.floorMod(selected + step, modules.size());
            SoulSounds.HOVER.play();
            return true;
        }
        if (key == GLFW.GLFW_KEY_ENTER) {
            open(selected);
            return true;
        }
        return super.keyPressed(key, scan, mods);
    }

    @Override
    public void onClose() {
        if (exitStart == 0) {
            SoulSounds.CLOSE.play();
            closing = true;
            exitStart = System.nanoTime();
        }
    }
}
