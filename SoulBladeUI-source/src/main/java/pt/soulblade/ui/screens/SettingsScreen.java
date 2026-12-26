package pt.soulblade.ui.screens;

import net.minecraft.client.gui.screens.controls.KeyBindsScreen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraftforge.common.ForgeConfigSpec;
import pt.soulblade.ui.core.SoulConfig;
import pt.soulblade.ui.core.SoulSounds;

final class SettingsScreen extends SoulScreen {
    SettingsScreen() {
        super(Component.translatable("module.soulbladeui.settings"));
    }

    @Override
    protected void init() {
        toggle(40, "sounds", SoulConfig.SOUNDS);
        toggle(64, "animations", SoulConfig.ANIMATIONS);
        toggle(88, "replace_inventory", SoulConfig.REPLACE_INVENTORY);
        addRenderableWidget(new SoulButton(width / 2 - 110, 112, 220, Component.translatable("controls.keybinds"),
                btn -> minecraft.setScreen(new KeyBindsScreen(this, minecraft.options))));
    }

    private void toggle(int y, String key, ForgeConfigSpec.BooleanValue value) {
        addRenderableWidget(new SoulButton(width / 2 - 110, y, 220, label(key, value), b -> {
            value.set(!value.get());
            value.save();
            b.setMessage(label(key, value));
            SoulSounds.CLICK.play();
        }));
    }

    private static Component label(String key, ForgeConfigSpec.BooleanValue value) {
        return CommonComponents.optionStatus(Component.translatable("soulbladeui.option." + key), value.get());
    }
}
