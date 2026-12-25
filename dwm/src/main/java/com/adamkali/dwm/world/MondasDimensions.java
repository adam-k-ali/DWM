package com.adamkali.dwm.world;

import com.adamkali.dwm.DWMReference;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.Level;

/**
 * Constants for the Mondas destination dimension ({@code dwm:mondas}).
 */
public final class MondasDimensions {
    public static final Identifier DIMENSION_ID = Identifier.fromNamespaceAndPath(DWMReference.MOD_ID, "mondas");
    public static final ResourceKey<Level> MONDAS_WORLD_KEY = ResourceKey.create(Registries.DIMENSION, DIMENSION_ID);

    public static boolean isMondasWorld(ResourceKey<Level> worldKey) {
        return MONDAS_WORLD_KEY.equals(worldKey);
    }

    public static boolean isMondasWorld(Level world) {
        return world != null && isMondasWorld(world.dimension());
    }

    private MondasDimensions() {
    }
}
