package pt.soulblade.ui.integration;

import com.mojang.logging.LogUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import pt.soulblade.ui.screens.DashboardScreen;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;

/**
 * Appends a category to SAO Cardinal 5.1.0's floating ESC menu. The menu rebuilds its
 * category list on each open, so the entry is re-added from the client tick. No mixin, no JAR edits.
 */
public final class SaoCardinalBridge {
    private static final String MENU = "com.saocardinal.menu.SaoFloatingMenu";
    private static boolean failed;
    private static Method isOpen, close;
    private static Field categories;
    private static Object entry;

    @SuppressWarnings("unchecked")
    public static void tick() {
        if (failed) return;
        try {
            if (categories == null) init();
            if (!(boolean) isOpen.invoke(null)) return;
            List<Object> list = (List<Object>) categories.get(null);
            if (list.isEmpty()) return;
            if (entry == null) entry = createEntry(list.get(0));
            if (!list.contains(entry)) list.add(entry);
        } catch (ReflectiveOperationException | RuntimeException ex) {
            failed = true;
            LogUtils.getLogger().error("SoulBladeUI: SAO Cardinal integration disabled, use the keybind", ex);
        }
    }

    private static void init() throws ReflectiveOperationException {
        Class<?> menu = Class.forName(MENU);
        isOpen = menu.getMethod("isOpen");
        close = menu.getMethod("close", Minecraft.class);
        categories = menu.getDeclaredField("categories");
        categories.setAccessible(true);
    }

    private static Object createEntry(Object sample) throws ReflectiveOperationException {
        Method iconId = sample.getClass().getDeclaredMethod("iconId");
        iconId.setAccessible(true);
        int icon = (int) iconId.invoke(sample);
        Object none = Class.forName(MENU + "$Cascade").getField("NONE").get(null);

        Runnable open = () -> {
            Minecraft mc = Minecraft.getInstance();
            mc.tell(() -> {
                try {
                    close.invoke(null, mc);
                } catch (ReflectiveOperationException ex) {
                    LogUtils.getLogger().warn("Could not close the SAO menu", ex);
                }
                mc.setScreen(new DashboardScreen());
            });
        };
        Component label = Component.literal("Soul Blade Online");
        Object sub = construct(MENU + "$SubItem", label, icon, open, false, none);
        return construct(MENU + "$Category", label, icon, List.of(sub));
    }

    private static Object construct(String name, Object... args) throws ReflectiveOperationException {
        Constructor<?> c = Class.forName(name).getDeclaredConstructors()[0];
        c.setAccessible(true);
        return c.newInstance(args);
    }
}
