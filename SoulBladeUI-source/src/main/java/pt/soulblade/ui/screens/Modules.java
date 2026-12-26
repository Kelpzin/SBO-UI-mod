package pt.soulblade.ui.screens;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.advancements.AdvancementsScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraftforge.registries.ForgeRegistries;
import pt.soulblade.ui.api.ModuleRegistry;
import pt.soulblade.ui.integration.SaoData;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public final class Modules {
    public static void registerDefaults() {
        info("character", Modules::character);
        ModuleRegistry.register("inventory", () -> inventory(false));
        ModuleRegistry.register("equipment", () -> inventory(true));
        unavailable("skills");
        unavailable("classes");
        unavailable("quests");
        unavailable("guild");
        info("party", Modules::party);
        unavailable("professions");
        ModuleRegistry.register("achievements", () -> new AdvancementsScreen(
                Minecraft.getInstance().player.connection.getAdvancements()));
        info("social", Modules::social);
        ModuleRegistry.register("settings", SettingsScreen::new);
    }

    private static Screen inventory(boolean equipment) {
        var player = Minecraft.getInstance().player;
        if (player.isCreative()) {
            return new InfoScreen("inventory", () -> List.of(
                    InfoScreen.Row.text(Component.translatable("soulbladeui.creative"))));
        }
        return new SoulInventoryScreen(player, equipment);
    }

    private static void info(String id, Supplier<List<InfoScreen.Row>> rows) {
        ModuleRegistry.register(id, () -> new InfoScreen(id, rows));
    }

    private static void unavailable(String id) {
        info(id, () -> List.of(InfoScreen.Row.text(Component.translatable("soulbladeui.unavailable"))));
    }

    private static List<InfoScreen.Row> character() {
        var p = Minecraft.getInstance().player;
        List<InfoScreen.Row> out = new ArrayList<>();
        out.add(InfoScreen.Row.of("stat.name", p.getGameProfile().getName()));
        var level = SaoData.level(p);
        if (level.isPresent()) {
            out.add(InfoScreen.Row.of("stat.sao_level", Integer.toString(level.getAsInt())));
            int next = SaoData.xpToNext();
            if (next > 0) out.add(new InfoScreen.Row(Component.translatable("soulbladeui.stat.xp"),
                    SaoData.xp() + " / " + next, (float) SaoData.xp() / next));
        } else {
            out.add(new InfoScreen.Row(Component.translatable("soulbladeui.stat.level"),
                    Integer.toString(p.experienceLevel), p.experienceProgress));
        }
        out.add(new InfoScreen.Row(Component.translatable("soulbladeui.stat.health"),
                String.format("%.1f / %.1f", p.getHealth(), p.getMaxHealth()), p.getHealth() / p.getMaxHealth()));
        out.add(InfoScreen.Row.of("stat.defense", Integer.toString(p.getArmorValue())));
        for (Attribute a : List.of(Attributes.ARMOR_TOUGHNESS, Attributes.ATTACK_DAMAGE,
                Attributes.ATTACK_SPEED, Attributes.MOVEMENT_SPEED, Attributes.LUCK)) {
            add(out, a);
        }
        // Attributes from other mods (mana, strength...) show only if the server syncs them.
        for (Attribute a : ForgeRegistries.ATTRIBUTES) {
            var id = ForgeRegistries.ATTRIBUTES.getKey(a);
            if (id != null && !id.getNamespace().equals("minecraft") && !id.getNamespace().equals("forge")) add(out, a);
        }
        out.add(InfoScreen.Row.of("stat.class", "—"));
        out.add(InfoScreen.Row.of("stat.specialization", "—"));
        return out;
    }

    private static void add(List<InfoScreen.Row> out, Attribute a) {
        var instance = Minecraft.getInstance().player.getAttribute(a);
        if (instance != null) out.add(new InfoScreen.Row(Component.translatable(a.getDescriptionId()),
                String.format("%.2f", instance.getValue()), -1));
    }

    private static List<InfoScreen.Row> party() {
        List<String> members = SaoData.party();
        if (members.isEmpty()) return List.of(InfoScreen.Row.text(Component.translatable("soulbladeui.no_party")));
        return members.stream().map(n -> InfoScreen.Row.text(Component.literal(n))).toList();
    }

    private static List<InfoScreen.Row> social() {
        return Minecraft.getInstance().player.connection.getOnlinePlayers().stream()
                .map(i -> new InfoScreen.Row(Component.literal(i.getProfile().getName()), i.getLatency() + " ms", -1))
                .toList();
    }
}
