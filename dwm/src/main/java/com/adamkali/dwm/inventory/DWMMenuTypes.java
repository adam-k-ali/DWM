package com.adamkali.dwm.inventory;

import com.adamkali.dwm.DWMReference;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;

public final class DWMMenuTypes {
    public static final MenuType<SatchelMenu> SATCHEL = Registry.register(
            BuiltInRegistries.MENU,
            Identifier.fromNamespaceAndPath(DWMReference.MOD_ID, "satchel"),
            new MenuType<>(SatchelMenu::new, FeatureFlags.VANILLA_SET)
    );

    private DWMMenuTypes() {
    }

    public static void initialize() {
        // Loads static menu registrations.
    }
}
