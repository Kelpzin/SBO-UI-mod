package pt.soulblade.ui.core;

import net.minecraftforge.common.ForgeConfigSpec;

public final class SoulConfig {
    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.BooleanValue SOUNDS, ANIMATIONS, REPLACE_INVENTORY;

    static {
        ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();
        SOUNDS = b.define("sounds", true);
        ANIMATIONS = b.define("animations", true);
        REPLACE_INVENTORY = b.define("replaceVanillaInventory", true);
        SPEC = b.build();
    }
}
