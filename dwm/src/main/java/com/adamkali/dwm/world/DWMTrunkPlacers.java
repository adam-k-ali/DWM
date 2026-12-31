package com.adamkali.dwm.world;

import com.adamkali.dwm.DWMReference;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacerType;

public final class DWMTrunkPlacers {
    public static final TrunkPlacerType<FrostwoodTrunkPlacer> FROSTWOOD = Registry.register(
            BuiltInRegistries.TRUNK_PLACER_TYPE,
            Identifier.fromNamespaceAndPath(DWMReference.MOD_ID, "frostwood_trunk_placer"),
            new TrunkPlacerType<>(FrostwoodTrunkPlacer.CODEC)
    );

    private DWMTrunkPlacers() {
    }

    public static void initialize() {
    }
}
