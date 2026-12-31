package com.adamkali.dwm.world;

import com.adamkali.dwm.block.DWMBlocks;
import net.minecraft.core.HolderGetter;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Noises;
import net.minecraft.world.level.levelgen.SurfaceRules;
import net.minecraft.world.level.levelgen.VerticalAnchor;

/**
 * Mondas surface rules: frozen ground above vanilla stone and deepslate, thermal moss on cavern floors.
 */
public final class MondasSurfaceRules {
    private static final SurfaceRules.RuleSource BEDROCK = block(Blocks.BEDROCK);
    private static final SurfaceRules.RuleSource DEEPSLATE = block(Blocks.DEEPSLATE);
    private static final SurfaceRules.RuleSource STONE = block(Blocks.STONE);
    private static final SurfaceRules.RuleSource GRAVEL = block(Blocks.GRAVEL);
    private static final SurfaceRules.RuleSource SNOW = block(Blocks.SNOW_BLOCK);
    private static final SurfaceRules.RuleSource PERMAFROST = block(DWMBlocks.PERMAFROST);
    private static final SurfaceRules.RuleSource FROZEN_PERMAFROST = block(DWMBlocks.FROZEN_PERMAFROST);
    private static final SurfaceRules.RuleSource THERMAL_MOSS = block(DWMBlocks.THERMAL_MOSS);

    private MondasSurfaceRules() {
    }

    public static SurfaceRules.RuleSource create(HolderGetter<Biome> biomes) {
        SurfaceRules.ConditionSource isPlains = SurfaceRules.isBiome(biomes, DWMBiomeKeys.MONDAS_FROST_PLAINS);
        SurfaceRules.ConditionSource isFrostwood = SurfaceRules.isBiome(biomes, DWMBiomeKeys.MONDAS_FROSTWOOD);
        SurfaceRules.ConditionSource isMachineFields = SurfaceRules.isBiome(biomes, DWMBiomeKeys.MONDAS_MACHINE_FIELDS);
        SurfaceRules.ConditionSource isCaverns = SurfaceRules.isBiome(biomes, DWMBiomeKeys.MONDAS_THERMAL_CAVERNS);

        SurfaceRules.RuleSource plainsTop = SurfaceRules.sequence(
                SurfaceRules.ifTrue(SurfaceRules.noiseCondition2d(Noises.SURFACE, 0.4, Double.MAX_VALUE), SNOW),
                FROZEN_PERMAFROST
        );
        SurfaceRules.RuleSource frostwoodTop = SurfaceRules.sequence(
                SurfaceRules.ifTrue(SurfaceRules.noiseCondition2d(Noises.SURFACE, 0.3, Double.MAX_VALUE), FROZEN_PERMAFROST),
                PERMAFROST
        );
        SurfaceRules.RuleSource machineFieldsTop = SurfaceRules.sequence(
                SurfaceRules.ifTrue(SurfaceRules.noiseCondition2d(Noises.SURFACE, 0.1, Double.MAX_VALUE), GRAVEL),
                STONE
        );

        SurfaceRules.RuleSource dryTop = SurfaceRules.sequence(
                SurfaceRules.ifTrue(isPlains, plainsTop),
                SurfaceRules.ifTrue(isFrostwood, frostwoodTop),
                SurfaceRules.ifTrue(isMachineFields, machineFieldsTop)
        );
        SurfaceRules.RuleSource underTop = SurfaceRules.sequence(
                SurfaceRules.ifTrue(isPlains, PERMAFROST),
                SurfaceRules.ifTrue(isFrostwood, PERMAFROST)
        );

        SurfaceRules.RuleSource surface = SurfaceRules.ifTrue(
                SurfaceRules.abovePreliminarySurface(),
                SurfaceRules.sequence(
                        SurfaceRules.ifTrue(SurfaceRules.ON_FLOOR, SurfaceRules.sequence(
                                SurfaceRules.ifTrue(SurfaceRules.waterBlockCheck(0, 0), dryTop),
                                // Lake and sea beds.
                                SurfaceRules.ifTrue(SurfaceRules.not(isMachineFields), GRAVEL)
                        )),
                        SurfaceRules.ifTrue(SurfaceRules.UNDER_FLOOR, underTop)
                )
        );
        // Not limited to the preliminary surface: this is the floor of the caves themselves.
        SurfaceRules.RuleSource cavernFloor = SurfaceRules.ifTrue(
                isCaverns,
                SurfaceRules.ifTrue(SurfaceRules.ON_FLOOR, THERMAL_MOSS)
        );

        return SurfaceRules.sequence(
                SurfaceRules.ifTrue(
                        SurfaceRules.verticalGradient("dwm:bedrock_floor", VerticalAnchor.bottom(), VerticalAnchor.aboveBottom(5)),
                        BEDROCK
                ),
                cavernFloor,
                surface,
                SurfaceRules.ifTrue(
                        SurfaceRules.verticalGradient("dwm:deepslate", VerticalAnchor.absolute(0), VerticalAnchor.absolute(8)),
                        DEEPSLATE
                ),
                STONE
        );
    }

    private static SurfaceRules.RuleSource block(Block block) {
        return SurfaceRules.state(block.defaultBlockState());
    }
}
