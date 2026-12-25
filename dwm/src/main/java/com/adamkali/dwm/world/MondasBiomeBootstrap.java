package com.adamkali.dwm.world;

import com.adamkali.dwm.entity.CyberPatrolLogic;
import com.adamkali.dwm.entity.DWMEntityTypes;
import net.minecraft.core.HolderGetter;
import net.minecraft.data.worldgen.BiomeDefaultFeatures;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.Carvers;
import net.minecraft.data.worldgen.placement.MiscOverworldPlacements;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeGenerationSettings;
import net.minecraft.world.level.biome.BiomeSpecialEffects;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.carver.ConfiguredWorldCarver;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

/**
 * Mondas biomes: vanilla caves and ores under a frozen surface. The dark sky and cold light come from the
 * dimension type; only the Thermal Caverns override them. Cyberman patrols walk the surface biomes; the caverns have none.
 */
public final class MondasBiomeBootstrap {
    /** Below the 0.15 freezing point at every height, so open water is always iced over. */
    private static final float FROZEN = -0.5F;
    private static final float WARM = 0.8F;

    private static final int COLD_WATER = 0x2F4A6B;
    private static final int COLD_WATER_FOG = 0x0A1422;
    private static final int THERMAL_WATER = 0x3FB8A8;
    private static final int THERMAL_WATER_FOG = 0x12403C;
    private static final int THERMAL_FOG = 0x1C1A16;
    private static final int THERMAL_AMBIENT_LIGHT = 0x241E18;
    private static final int COLD_FOLIAGE = 0x8FA3AD;

    private MondasBiomeBootstrap() {
    }

    static void bootstrap(
            BootstrapContext<Biome> registerable,
            HolderGetter<PlacedFeature> features,
            HolderGetter<ConfiguredWorldCarver<?>> carvers
    ) {
        BiomeGenerationSettings.Builder frostPlains = basicGeneration(features, carvers);
        frostPlains.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, DWMPlacedFeatures.RIMEBLOOM_PATCH);
        frostPlains.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, DWMPlacedFeatures.FROST_LICHEN_PATCH);
        registerable.register(DWMBiomeKeys.MONDAS_FROST_PLAINS,
                frozenBiome(frostPlains, withPatrols(frostbacks(), CyberPatrolLogic.FROST_PLAINS)));

        BiomeGenerationSettings.Builder frostwood = basicGeneration(features, carvers);
        frostwood.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, DWMPlacedFeatures.FROSTWOOD_TREES);
        frostwood.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, DWMPlacedFeatures.RIMEBLOOM_PATCH);
        registerable.register(DWMBiomeKeys.MONDAS_FROSTWOOD,
                frozenBiome(frostwood, withPatrols(frostbacks(), CyberPatrolLogic.FROSTWOOD)));

        BiomeGenerationSettings.Builder machineFields = basicGeneration(features, carvers);
        machineFields.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, DWMPlacedFeatures.MONDAS_STEEL_DEBRIS);
        registerable.register(DWMBiomeKeys.MONDAS_MACHINE_FIELDS,
                frozenBiome(machineFields, withPatrols(new MobSpawnSettings.Builder(), CyberPatrolLogic.MACHINE_FIELDS)));

        BiomeGenerationSettings.Builder caverns = basicGeneration(features, carvers);
        caverns.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, DWMPlacedFeatures.MONDAS_THERMAL_MOSS_PATCH);
        caverns.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, DWMPlacedFeatures.MONDAS_THERMAL_POOL);
        caverns.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, DWMPlacedFeatures.VENTCAP_PATCH);
        registerable.register(
                DWMBiomeKeys.MONDAS_THERMAL_CAVERNS,
                biome(WARM, THERMAL_WATER, THERMAL_WATER_FOG, caverns, lanternmoths())
                        .setAttribute(EnvironmentAttributes.FOG_COLOR, THERMAL_FOG)
                        .setAttribute(EnvironmentAttributes.AMBIENT_LIGHT_COLOR, THERMAL_AMBIENT_LIGHT)
                        .build()
        );
    }

    private static Biome frozenBiome(BiomeGenerationSettings.Builder generation, MobSpawnSettings.Builder spawns) {
        return biome(FROZEN, COLD_WATER, COLD_WATER_FOG, generation, spawns).build();
    }

    /** One entry spawns a whole squad: the CyberMondan the spawner places brings the others. */
    private static MobSpawnSettings.Builder withPatrols(MobSpawnSettings.Builder spawns, CyberPatrolLogic.SpawnRate rate) {
        return spawns
                .addSpawn(MobCategory.MONSTER, CyberPatrolLogic.SPAWN_WEIGHT,
                        new MobSpawnSettings.SpawnerData(DWMEntityTypes.CYBERMONDAN, 1, 1))
                .addMobCharge(DWMEntityTypes.CYBERMONDAN, CyberPatrolLogic.SPAWN_CHARGE, rate.energyBudget());
    }

    private static MobSpawnSettings.Builder frostbacks() {
        return new MobSpawnSettings.Builder().addSpawn(
                MobCategory.CREATURE,
                10,
                new MobSpawnSettings.SpawnerData(DWMEntityTypes.FROSTBACK, 3, 6)
        );
    }

    private static MobSpawnSettings.Builder lanternmoths() {
        return new MobSpawnSettings.Builder().addSpawn(
                MobCategory.AMBIENT,
                10,
                new MobSpawnSettings.SpawnerData(DWMEntityTypes.LANTERNMOTH, 2, 4)
        );
    }

    /** No monster rooms (Overworld mobs), surface lava lakes, or sand and clay disks. */
    private static BiomeGenerationSettings.Builder basicGeneration(
            HolderGetter<PlacedFeature> features,
            HolderGetter<ConfiguredWorldCarver<?>> carvers
    ) {
        BiomeGenerationSettings.Builder generation = new BiomeGenerationSettings.Builder(features, carvers);
        generation.addCarver(Carvers.CAVE);
        generation.addCarver(Carvers.CAVE_EXTRA_UNDERGROUND);
        generation.addCarver(Carvers.CANYON);
        generation.addFeature(GenerationStep.Decoration.LAKES, MiscOverworldPlacements.LAKE_LAVA_UNDERGROUND);
        BiomeDefaultFeatures.addDefaultCrystalFormations(generation);
        BiomeDefaultFeatures.addDefaultUndergroundVariety(generation);
        BiomeDefaultFeatures.addDefaultOres(generation);
        BiomeDefaultFeatures.addDefaultSprings(generation);
        BiomeDefaultFeatures.addSurfaceFreezing(generation);
        return generation;
    }

    private static Biome.BiomeBuilder biome(
            float temperature,
            int waterColor,
            int waterFogColor,
            BiomeGenerationSettings.Builder generation,
            MobSpawnSettings.Builder spawns
    ) {
        return new Biome.BiomeBuilder()
                .hasPrecipitation(false)
                .temperature(temperature)
                .downfall(0.0F)
                .setAttribute(EnvironmentAttributes.WATER_FOG_COLOR, waterFogColor)
                .specialEffects(new BiomeSpecialEffects.Builder()
                        .waterColor(waterColor)
                        .foliageColorOverride(COLD_FOLIAGE)
                        .grassColorOverride(COLD_FOLIAGE)
                        .build())
                .mobSpawnSettings(spawns.build())
                .generationSettings(generation.build());
    }
}
