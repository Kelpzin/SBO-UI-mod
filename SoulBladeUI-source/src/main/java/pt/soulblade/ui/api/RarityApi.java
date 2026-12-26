package pt.soulblade.ui.api;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import pt.soulblade.ui.SoulBladeUI;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;

/** Order of precedence: registered providers, item tags, the item's real vanilla rarity. */
public final class RarityApi {
    public enum Rarity {
        COMMON(0xFF8A93A6), UNCOMMON(0xFF5BE37A), RARE(0xFF3FA9FF),
        EPIC(0xFFB86BFF), LEGENDARY(0xFFE8B84B), MYTHIC(0xFFFF4D6D);

        public final int color;
        Rarity(int color) { this.color = color; }
    }

    private static final List<Function<ItemStack, Optional<Rarity>>> PROVIDERS = new ArrayList<>();

    public static void registerProvider(Function<ItemStack, Optional<Rarity>> provider) {
        PROVIDERS.add(provider);
    }

    public static Rarity of(ItemStack stack) {
        for (var provider : PROVIDERS) {
            Optional<Rarity> r = provider.apply(stack);
            if (r.isPresent()) return r.get();
        }
        Rarity[] all = Rarity.values();
        for (int i = all.length - 1; i >= 0; i--) {
            TagKey<Item> tag = TagKey.create(Registries.ITEM, new ResourceLocation(SoulBladeUI.ID,
                    "rarity/" + all[i].name().toLowerCase(java.util.Locale.ROOT)));
            if (stack.is(tag)) return all[i];
        }
        return switch (stack.getRarity().name()) {
            case "UNCOMMON" -> Rarity.UNCOMMON;
            case "RARE" -> Rarity.RARE;
            case "EPIC" -> Rarity.EPIC;
            default -> Rarity.COMMON;
        };
    }
}
