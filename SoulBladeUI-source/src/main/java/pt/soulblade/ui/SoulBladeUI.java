package pt.soulblade.ui;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import pt.soulblade.ui.client.ClientSetup;
import pt.soulblade.ui.core.SoulConfig;

@Mod(SoulBladeUI.ID)
public final class SoulBladeUI {
    public static final String ID = "soulbladeui";

    public SoulBladeUI() {
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> {
            ModLoadingContext.get().registerConfig(ModConfig.Type.CLIENT, SoulConfig.SPEC);
            ClientSetup.init();
        });
    }
}
