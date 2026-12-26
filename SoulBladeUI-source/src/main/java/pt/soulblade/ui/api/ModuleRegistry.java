package pt.soulblade.ui.api;

import net.minecraft.client.gui.screens.Screen;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;

/** Dashboard modules. Registering an existing id replaces it, which is how integrations plug in. */
public final class ModuleRegistry {
    public record Module(String id, Supplier<Screen> screen) {}

    private static final Map<String, Module> MODULES = new LinkedHashMap<>();

    public static void register(String id, Supplier<Screen> screen) {
        MODULES.put(id, new Module(id, screen));
    }

    public static Collection<Module> all() {
        return MODULES.values();
    }
}
