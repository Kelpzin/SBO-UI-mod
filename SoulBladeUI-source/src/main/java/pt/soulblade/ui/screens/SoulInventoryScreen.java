package pt.soulblade.ui.screens;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fml.util.ObfuscationReflectionHelper;
import pt.soulblade.ui.api.RarityApi;
import pt.soulblade.ui.client.ClientSetup;
import pt.soulblade.ui.core.SoulConfig;
import pt.soulblade.ui.core.SoulSounds;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

/**
 * Inventory and equipment over the player's real InventoryMenu, so clicks, drags, shift-clicks and
 * drops are vanilla's own. Slots are moved while the screen is open and restored when it closes.
 */
public final class SoulInventoryScreen extends AbstractContainerScreen<InventoryMenu> {
    private static final Field X = ObfuscationReflectionHelper.findField(Slot.class, "f_40220_");
    private static final Field Y = ObfuscationReflectionHelper.findField(Slot.class, "f_40221_");

    private final boolean equipment;
    private final List<int[]> original = new ArrayList<>();
    private final float[] hover = new float[3];
    private long last = System.nanoTime();
    private float fade, healthShown;
    private final float[] glow = new float[128];
    private final long opened = System.nanoTime();
    private Slot tooltipSlot;
    private long tooltipStart;
    private int baseTop;
    private float dt;

    public SoulInventoryScreen(LocalPlayer player, boolean equipment) {
        super(player.inventoryMenu, player.getInventory(),
                Component.translatable("module.soulbladeui." + (equipment ? "equipment" : "inventory")));
        this.equipment = equipment;
        imageWidth = 316;
        imageHeight = 198;
    }

    @Override
    protected void init() {
        super.init();
        baseTop = topPos = Math.max(28, (height - imageHeight) / 2 + 10);
        restore();
        int mainHand = 36 + minecraft.player.getInventory().selected;
        for (int i = 0; i < menu.slots.size(); i++) {
            Slot s = menu.slots.get(i);
            original.add(new int[]{s.x, s.y});
            if (i == 0) move(s, 270, 21);
            else if (i <= 4) move(s, 206 + (i - 1) % 2 * 18, 12 + (i - 1) / 2 * 18);
            else if (i <= 8) move(s, 10, 16 + (i - 5) * 20);
            else if (i <= 35) move(s, 146 + (i - 9) % 9 * 18, 70 + (i - 9) / 9 * 18);
            else if (equipment && i == mainHand) move(s, 108, 56);
            else if (i <= 44) move(s, 146 + (i - 36) * 18, 132);
            else if (i == 45) move(s, 108, 76);
            else if (i < 64) move(s, 146 + (i - 46) % 9 * 18, 158 + (i - 46) / 9 * 18);
        }
    }

    private static void move(Slot s, int x, int y) {
        try {
            X.setInt(s, x);
            Y.setInt(s, y);
        } catch (IllegalAccessException ex) {
            throw new IllegalStateException(ex);
        }
    }

    private void restore() {
        for (int i = 0; i < original.size() && i < menu.slots.size(); i++) {
            move(menu.slots.get(i), original.get(i)[0], original.get(i)[1]);
        }
        original.clear();
    }

    @Override
    public void removed() {
        restore();
        super.removed();
    }

    @Override
    public void containerTick() {
        if (minecraft.gameMode.hasInfiniteItems()) minecraft.player.closeContainer();
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float partial) {
        long now = System.nanoTime();
        dt = Math.min(0.1F, (now - last) / 1e9F);
        last = now;
        fade = Ui.approach(fade, 1, dt);
        for (int i = 0; i < 3; i++) hover[i] = Ui.approach(hover[i], buttonAt(mx, my) == i ? 1 : 0, dt);
        // Moving topPos (not just the drawing) keeps clicks and tooltips aligned during the slide.
        topPos = baseTop + Math.round((1 - Ui.ease((now - opened) / 1e9F, 0.22F)) * 16);
        g.fill(0, 0, width, height, Ui.mix(0x00070B16, Ui.BG, fade));
        super.render(g, mx, my, partial);
        renderTooltip(g, mx, my);
    }

    @Override
    protected void renderTooltip(GuiGraphics g, int mx, int my) {
        if (hoveredSlot != tooltipSlot) {
            tooltipSlot = hoveredSlot;
            tooltipStart = System.nanoTime();
        }
        float in = Ui.ease((System.nanoTime() - tooltipStart) / 1e9F, 0.14F);
        g.pose().pushPose();
        g.pose().translate((1 - in) * 8, 0, 0);
        super.renderTooltip(g, mx, my);
        g.pose().popPose();
    }

    private int buttonX(int i) {
        return i == 0 ? 6 : width / 2 - 82 + (i - 1) * 84;
    }

    private int buttonAt(double mx, double my) {
        for (int i = 0; i < 3; i++) {
            if (Ui.inside(mx, my, buttonX(i), 6, i == 0 ? 52 : 80, 16)) return i;
        }
        return -1;
    }

    @Override
    protected void renderBg(GuiGraphics g, float partial, int mx, int my) {
        String[] keys = {"gui.back", "module.soulbladeui.inventory", "module.soulbladeui.equipment"};
        for (int i = 0; i < 3; i++) {
            boolean active = i == (equipment ? 2 : 1);
            Ui.button(g, font, buttonX(i), 6, i == 0 ? 52 : 80, Component.translatable(keys[i]),
                    active ? 1 : hover[i]);
        }
        int x = leftPos, y = topPos;
        var p = minecraft.player;
        Ui.panel(g, x, y, imageWidth, imageHeight, Ui.LINE);
        Ui.panel(g, x + 30, y + 6, 74, 112, Ui.LINE);
        InventoryScreen.renderEntityInInventoryFollowsMouse(g, x + 67, y + 110, 48,
                x + 67 - mx, y + 35 - my, p);

        for (Slot s : menu.slots) {
            ItemStack stack = s.getItem();
            boolean held = s.index == 36 + p.getInventory().selected;
            int border = held ? Ui.GOLD : Ui.LINE;
            if (!stack.isEmpty()) {
                RarityApi.Rarity r = RarityApi.of(stack);
                if (r != RarityApi.Rarity.COMMON) border = r.color;
            }
            g.fill(x + s.x - 1, y + s.y - 1, x + s.x + 17, y + s.y + 17, Ui.SLOT);
            int i = Math.min(s.index, glow.length - 1);
            glow[i] = Ui.approach(glow[i], s == hoveredSlot ? 1 : 0, dt);
            int sx = x + s.x - 1, sy = y + s.y - 1;
            g.renderOutline(sx, sy, 18, 18, Ui.mix(border, Ui.CYAN, glow[i]));
            if (glow[i] > 0.02F) g.renderOutline(sx - 1, sy - 1, 20, 20, Ui.alpha(Ui.CYAN, glow[i] * 0.5F));
            if (!stack.isEmpty()) rarityEffect(g, sx, sy, RarityApi.of(stack));
        }

        g.drawString(font, Component.translatable("container.crafting"), x + 146, y + 16, Ui.MUTED);
        g.drawString(font, "→", x + 252, y + 25, Ui.CYAN);
        g.drawString(font, font.plainSubstrByWidth(p.getGameProfile().getName(), 130), x + 10, y + 126, Ui.GOLD);
        line(g, "stat.health", String.format("%.0f / %.0f", p.getHealth(), p.getMaxHealth()), 138);
        healthShown = Ui.approach(healthShown, p.getHealth() / p.getMaxHealth(), dt);
        Ui.bar(g, x + 10, y + 147, 100, healthShown, 0xFFE0556A);
        line(g, "stat.defense", Integer.toString(p.getArmorValue()), 154);
        line(g, "stat.level", Integer.toString(p.experienceLevel), 166);
        if (equipment && hoveredSlot != null && hoveredSlot.hasItem()) {
            RarityApi.Rarity r = RarityApi.of(hoveredSlot.getItem());
            g.drawString(font, Component.translatable("rarity.soulbladeui." + r.name().toLowerCase(java.util.Locale.ROOT)),
                    x + 10, y + 178, r.color);
        }
    }

    /** Pulsing halo from Epic up; a light runs round the border for Legendary and Mythic. */
    private void rarityEffect(GuiGraphics g, int x, int y, RarityApi.Rarity r) {
        if (!SoulConfig.ANIMATIONS.get() || r.ordinal() < RarityApi.Rarity.EPIC.ordinal()) return;
        double time = System.nanoTime() / 1e9;
        g.renderOutline(x - 1, y - 1, 20, 20, Ui.alpha(r.color, 0.25F + 0.25F * (float) Math.sin(time * 3)));
        if (r == RarityApi.Rarity.EPIC) return;
        int d = (int) (time * 36 % 68), side = d / 17, step = d % 17;
        int px = side == 0 ? x + step : side == 1 ? x + 17 : side == 2 ? x + 17 - step : x;
        int py = side == 0 ? y : side == 1 ? y + step : side == 2 ? y + 17 : y + 17 - step;
        g.fill(px, py, px + 1, py + 1, 0xFFFFFFFF);
    }

    private void line(GuiGraphics g, String key, String value, int dy) {
        g.drawString(font, Component.translatable("soulbladeui." + key).append(": " + value),
                leftPos + 10, topPos + dy, Ui.TEXT);
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mx, int my) {}

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        int at = buttonAt(mx, my);
        if (button == 0 && at >= 0 && menu.getCarried().isEmpty()) {
            SoulSounds.TAB.play();
            LocalPlayer p = minecraft.player;
            p.closeContainer();
            minecraft.setScreen(at == 0 ? new DashboardScreen() : new SoulInventoryScreen(p, at == 2));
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
        return super.keyPressed(key, scan, mods);
    }
}
