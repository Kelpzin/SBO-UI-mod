package pt.soulblade.ui.integration;

import net.minecraft.world.entity.player.Player;
import net.minecraftforge.fml.ModList;

import java.lang.reflect.Method;
import java.util.List;
import java.util.OptionalInt;

/** Read-only, optional access to SAO Cardinal's client data. Absent data means "unavailable". */
public final class SaoData {
    private static final String LEVEL = "com.saocardinal.level.SaoLevelClient";

    private static Object call(String cls, String method, Class<?>[] types, Object... args) {
        if (!ModList.get().isLoaded("saocardinal")) return null;
        try {
            return Class.forName(cls).getMethod(method, types).invoke(null, args);
        } catch (ReflectiveOperationException | RuntimeException ex) {
            return null;
        }
    }

    private static Object levelValue(String method) {
        return call(LEVEL, method, new Class<?>[0]);
    }

    public static OptionalInt level(Player p) {
        if (!Boolean.TRUE.equals(levelValue("isSynced")) || !Boolean.TRUE.equals(levelValue("isLevelSystemEnabled"))) {
            return OptionalInt.empty();
        }
        Object v = call(LEVEL, "getDisplayLevel", new Class<?>[]{Player.class}, p);
        return v instanceof Integer i ? OptionalInt.of(i) : OptionalInt.empty();
    }

    public static int xp() { return levelValue("getXp") instanceof Integer i ? i : 0; }

    public static int xpToNext() { return levelValue("getXpToNext") instanceof Integer i ? i : 0; }

    public static List<String> party() {
        Object v = call("com.saocardinal.party.SaoPartyClient", "getMembers", new Class<?>[0]);
        if (!(v instanceof List<?> members)) return List.of();
        return members.stream().map(SaoData::memberName).toList();
    }

    private static String memberName(Object member) {
        for (var c : member.getClass().getRecordComponents()) {
            if (c.getType() == String.class) {
                try {
                    Method m = c.getAccessor();
                    m.setAccessible(true);
                    return (String) m.invoke(member);
                } catch (ReflectiveOperationException ex) {
                    break;
                }
            }
        }
        return "?";
    }
}
