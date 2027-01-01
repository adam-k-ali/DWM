package com.adamkali.dwm.world;

import com.adamkali.dwm.block.DWMBlocks;
import net.minecraft.core.HolderGetter;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Noises;
import net.minecraft.world.level.levelgen.material.MaterialRules;
import net.minecraft.world.level.levelgen.material.condition.MaterialCondition;
import net.minecraft.world.level.levelgen.material.rule.MaterialRule;
import net.minecraft.world.level.levelgen.VerticalAnchor;

/**
 * Mondas surface rules: frozen ground above vanilla stone and deepslate, thermal moss on cavern floors.
 */
public final class MondasSurfaceRules {
    private static final MaterialRule BEDROCK = block(Blocks.BEDROCK);
    private static final MaterialRule DEEPSLATE = block(Blocks.DEEPSLATE);
    private static final MaterialRule STONE = block(Blocks.STONE);
    private static final MaterialRule GRAVEL = block(Blocks.GRAVEL);
    private static final MaterialRule SNOW = block(Blocks.SNOW_BLOCK);
    private static final MaterialRule PERMAFROST = block(DWMBlocks.PERMAFROST);
    private static final MaterialRule FROZEN_PERMAFROST = block(DWMBlocks.FROZEN_PERMAFROST);
    private static final MaterialRule THERMAL_MOSS = block(DWMBlocks.THERMAL_MOSS);

    private MondasSurfaceRules() {
    }

    public static MaterialRule create(HolderGetter<Biome> biomes) {
        MaterialCondition isPlains = MaterialRules.isBiome(biomes, DWMBiomeKeys.MONDAS_FROST_PLAINS);
        MaterialCondition isFrostwood = MaterialRules.isBiome(biomes, DWMBiomeKeys.MONDAS_FROSTWOOD);
        MaterialCondition isMachineFields = MaterialRules.isBiome(biomes, DWMBiomeKeys.MONDAS_MACHINE_FIELDS);
        MaterialCondition isCaverns = MaterialRules.isBiome(biomes, DWMBiomeKeys.MONDAS_THERMAL_CAVERNS);

        MaterialRule plainsTop = MaterialRules.sequence(
                MaterialRules.ifTrue(MaterialRules.noiseCondition2d(Noises.SURFACE, 0.4, Double.MAX_VALUE), SNOW),
                FROZEN_PERMAFROST
        );
        MaterialRule frostwoodTop = MaterialRules.sequence(
                MaterialRules.ifTrue(MaterialRules.noiseCondition2d(Noises.SURFACE, 0.3, Double.MAX_VALUE), FROZEN_PERMAFROST),
                PERMAFROST
        );
        MaterialRule machineFieldsTop = MaterialRules.sequence(
                MaterialRules.ifTrue(MaterialRules.noiseCondition2d(Noises.SURFACE, 0.1, Double.MAX_VALUE), GRAVEL),
                STONE
        );

        MaterialRule dryTop = MaterialRules.sequence(
                MaterialRules.ifTrue(isPlains, plainsTop),
                MaterialRules.ifTrue(isFrostwood, frostwoodTop),
                MaterialRules.ifTrue(isMachineFields, machineFieldsTop)
        );
        MaterialRule underTop = MaterialRules.sequence(
                MaterialRules.ifTrue(isPlains, PERMAFROST),
                MaterialRules.ifTrue(isFrostwood, PERMAFROST)
        );

        MaterialRule surface = MaterialRules.ifTrue(
                MaterialRules.abovePreliminarySurface(),
                MaterialRules.sequence(
                        MaterialRules.ifTrue(DWMMaterialConditions.ON_FLOOR, MaterialRules.sequence(
                                MaterialRules.ifTrue(MaterialRules.waterBlockCheck(0, 0), dryTop),
                                // Lake and sea beds.
                                MaterialRules.ifTrue(MaterialRules.not(isMachineFields), GRAVEL)
                        )),
                        MaterialRules.ifTrue(DWMMaterialConditions.UNDER_FLOOR, underTop)
                )
        );
        // Not limited to the preliminary surface: this is the floor of the caves themselves.
        MaterialRule cavernFloor = MaterialRules.ifTrue(
                isCaverns,
                MaterialRules.ifTrue(DWMMaterialConditions.ON_FLOOR, THERMAL_MOSS)
        );

        return MaterialRules.sequence(
                MaterialRules.ifTrue(
                        MaterialRules.verticalGradient("dwm:bedrock_floor", VerticalAnchor.bottom(), VerticalAnchor.aboveBottom(5)),
                        BEDROCK
                ),
                cavernFloor,
                surface,
                MaterialRules.ifTrue(
                        MaterialRules.verticalGradient("dwm:deepslate", VerticalAnchor.absolute(0), VerticalAnchor.absolute(8)),
                        DEEPSLATE
                ),
                STONE
        );
    }

    private static MaterialRule block(Block block) {
        return MaterialRules.state(block.defaultBlockState());
    }
}
