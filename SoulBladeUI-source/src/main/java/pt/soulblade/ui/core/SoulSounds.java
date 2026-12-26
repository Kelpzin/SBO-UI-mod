package pt.soulblade.ui.core;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import pt.soulblade.ui.SoulBladeUI;

/** Sounds are not registered, so the client can join servers that lack this mod. */
public enum SoulSounds {
    OPEN, CLOSE, SELECT, CLICK, HOVER, TAB;

    private final SoundEvent event = SoundEvent.createVariableRangeEvent(
            new ResourceLocation(SoulBladeUI.ID, name().toLowerCase(java.util.Locale.ROOT)));

    public void play() {
        if (SoulConfig.SOUNDS.get()) {
            Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(event, 1.0F, 0.6F));
        }
    }
}
