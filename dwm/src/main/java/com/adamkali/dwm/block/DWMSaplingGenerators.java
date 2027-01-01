package com.adamkali.dwm.block;

import com.adamkali.dwm.world.DWMConfiguredFeatures;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.level.block.grower.TreeGrower;

public final class DWMSaplingGenerators {
    public static final TreeGrower ASH = new TreeGrower(
            "ash",
            WeightedList.of(DWMConfiguredFeatures.ASH),
            WeightedList.of(),
            WeightedList.of(),
            DWMConfiguredFeatures.ASH
    );

    public static final TreeGrower DARK_ASH = new TreeGrower(
            "dark_ash",
            WeightedList.of(DWMConfiguredFeatures.DARK_ASH),
            WeightedList.of(),
            WeightedList.of(),
            DWMConfiguredFeatures.DARK_ASH
    );

    public static final TreeGrower CARDINAL = new TreeGrower(
            "cardinal",
            WeightedList.of(DWMConfiguredFeatures.CARDINAL),
            WeightedList.of(),
            WeightedList.of(),
            DWMConfiguredFeatures.CARDINAL
    );

    public static final TreeGrower FROSTWOOD = new TreeGrower(
            "frostwood",
            WeightedList.of(DWMConfiguredFeatures.FROSTWOOD),
            WeightedList.of(),
            WeightedList.of(),
            DWMConfiguredFeatures.FROSTWOOD
    );

    private DWMSaplingGenerators() {
    }
}
