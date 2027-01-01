package com.adamkali.dwm.world;

import net.minecraft.world.level.levelgen.material.MaterialRules;
import net.minecraft.world.level.levelgen.material.condition.MaterialCondition;
import net.minecraft.world.level.levelgen.placement.CaveSurface;

/**
 * Stone-depth conditions that used to be constants on {@code SurfaceRules}. They are built the same
 * way vanilla's {@code VanillaMaterialConditions} registers them.
 */
final class DWMMaterialConditions {
    static final MaterialCondition ON_FLOOR = MaterialRules.stoneDepthCheck(0, false, CaveSurface.FLOOR);
    static final MaterialCondition UNDER_FLOOR = MaterialRules.stoneDepthCheck(0, true, CaveSurface.FLOOR);
    static final MaterialCondition ON_CEILING = MaterialRules.stoneDepthCheck(0, false, CaveSurface.CEILING);

    private DWMMaterialConditions() {
    }
}
