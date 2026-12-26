package pt.soulblade.ui.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.client.settings.KeyConflictContext;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.lwjgl.glfw.GLFW;
import pt.soulblade.ui.core.SoulConfig;
import pt.soulblade.ui.integration.SaoCardinalBridge;
import pt.soulblade.ui.screens.DashboardScreen;
import pt.soulblade.ui.screens.Modules;
import pt.soulblade.ui.screens.SoulInventoryScreen;

public final class ClientSetup {
    public static final KeyMapping OPEN = new KeyMapping("key.soulbladeui.dashboard",
            KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_Y,
            "key.categories.soulbladeui");

    public static void init() {
        FMLJavaModLoadingContext.get().getModEventBus()
                .addListener((RegisterKeyMappingsEvent e) -> e.register(OPEN));
        Modules.registerDefaults();
        MinecraftForge.EVENT_BUS.addListener(ClientSetup::onTick);
        MinecraftForge.EVENT_BUS.addListener(ClientSetup::onScreenOpening);
    }

    private static void onTick(TickEvent.ClientTickEvent e) {
        if (e.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        if (ModList.get().isLoaded("saocardinal")) SaoCardinalBridge.tick();
        while (OPEN.consumeClick()) {
            if (mc.screen == null) mc.setScreen(new DashboardScreen());
        }
    }

    private static void onScreenOpening(ScreenEvent.Opening e) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null && !mc.player.isCreative() && SoulConfig.REPLACE_INVENTORY.get()
                && e.getNewScreen() != null && e.getNewScreen().getClass() == InventoryScreen.class) {
            e.setNewScreen(new SoulInventoryScreen(mc.player, false));
        }
    }
}
