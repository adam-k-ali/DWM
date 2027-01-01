package com.adamkali.dwm;

import net.minecraft.SharedConstants;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.registries.VanillaRegistries;
import net.minecraft.server.Bootstrap;

/**
 * Ensures Minecraft registries are bootstrapped for unit tests that touch blocks/items.
 */
public final class MinecraftTestBootstrap {
    private static boolean bootstrapped;

    private MinecraftTestBootstrap() {
    }

    public static synchronized void ensure() {
        if (bootstrapped) {
            return;
        }
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        bootstrapped = true;
    }

    /**
     * Binds item (and other built-in registry) data components the way a server reload does.
     *
     * <p>Since 26.3 an item's components are built lazily from its properties and only bound when data is
     * loaded, so {@code Item.components()} throws after a bare {@link #ensure()}. Call this after the mod's
     * items are registered in tests that read components; it is safe to call repeatedly.
     */
    public static synchronized void bindComponents() {
        ensure();
        HolderLookup.Provider context = VanillaRegistries.createReloadableLookup(VanillaRegistries.createWorldLookup());
        BuiltInRegistries.DATA_COMPONENT_INITIALIZERS.build(context).forEach(pending -> pending.apply());
    }
}
