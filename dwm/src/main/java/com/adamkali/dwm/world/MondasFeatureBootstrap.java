package com.adamkali.dwm.world;

import com.adamkali.dwm.block.DWMBlocks;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.placement.PlacementUtils;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.random.WeightedList;
import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.SimpleBlockConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.VegetationPatchConfiguration;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.feature.stateproviders.WeightedStateProvider;
import net.minecraft.world.level.levelgen.placement.BiomeFilter;
import net.minecraft.world.level.levelgen.placement.BlockPredicateFilter;
import net.minecraft.world.level.levelgen.placement.CaveSurface;
import net.minecraft.world.level.levelgen.placement.CountPlacement;
import net.minecraft.world.level.levelgen.placement.EnvironmentScanPlacement;
import net.minecraft.world.level.levelgen.placement.InSquarePlacement;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.RandomOffsetPlacement;
import net.minecraft.world.level.levelgen.placement.RarityFilter;

/**
 * Mondas ground detail: steel debris on the Machine Fields, moss and warm pools in the Thermal Caverns.
 */
final class MondasFeatureBootstrap {
    private MondasFeatureBootstrap() {
    }

    static void bootstrapConfigured(BootstrapContext<ConfiguredFeature<?, ?>> registerable) {
        WeightedList.Builder<BlockState> debris = WeightedList.builder();
        debris.add(DWMBlocks.STEEL_PLATING.defaultBlockState(), 2);
        debris.add(DWMBlocks.STEEL_PLATING_SLAB.defaultBlockState(), 8);
        for (Direction facing : Direction.Plane.HORIZONTAL) {
            debris.add(DWMBlocks.STEEL_PLATING_STAIRS.defaultBlockState().setValue(StairBlock.FACING, facing), 1);
        }
        registerable.register(
                DWMConfiguredFeatures.MONDAS_STEEL_DEBRIS,
                new ConfiguredFeature<>(
                        Feature.SIMPLE_BLOCK,
                        new SimpleBlockConfiguration(new WeightedStateProvider(debris))
                )
        );

        registerable.register(
                DWMConfiguredFeatures.MONDAS_THERMAL_MOSS_PATCH,
                new ConfiguredFeature<>(Feature.VEGETATION_PATCH, mossPatch(registerable, 1))
        );
        // Three deep, so the water that replaces the top layer still sits on moss.
        registerable.register(
                DWMConfiguredFeatures.MONDAS_THERMAL_POOL,
                new ConfiguredFeature<>(Feature.WATERLOGGED_VEGETATION_PATCH, mossPatch(registerable, 3))
        );
    }

    /** Bare moss: nothing grows on it until DWM-084 adds ventcaps. */
    private static VegetationPatchConfiguration mossPatch(BootstrapContext<ConfiguredFeature<?, ?>> registerable, int depth) {
        return new VegetationPatchConfiguration(
                registerable.lookup(Registries.BLOCK).getOrThrow(BlockTags.BASE_STONE_OVERWORLD),
                BlockStateProvider.simple(DWMBlocks.THERMAL_MOSS),
                PlacementUtils.inlinePlaced(Feature.NO_OP, FeatureConfiguration.NONE),
                CaveSurface.FLOOR,
                ConstantInt.of(depth),
                0.0F,
                5,
                0.0F,
                UniformInt.of(4, 7),
                0.3F
        );
    }

    static void bootstrapPlaced(
            BootstrapContext<PlacedFeature> registerable,
            HolderGetter<ConfiguredFeature<?, ?>> configured
    ) {
        PlacementUtils.register(
                registerable,
                DWMPlacedFeatures.MONDAS_STEEL_DEBRIS,
                configured.getOrThrow(DWMConfiguredFeatures.MONDAS_STEEL_DEBRIS),
                RarityFilter.onAverageOnceEvery(4),
                InSquarePlacement.spread(),
                PlacementUtils.HEIGHTMAP_WORLD_SURFACE,
                BiomeFilter.biome(),
                CountPlacement.of(10),
                RandomOffsetPlacement.ofTriangle(4, 2),
                BlockPredicateFilter.forPredicate(BlockPredicate.allOf(
                        BlockPredicate.ONLY_IN_AIR_PREDICATE,
                        BlockPredicate.solid(Direction.DOWN.getUnitVec3i())
                ))
        );
        registerCavernFloor(registerable, configured, DWMPlacedFeatures.MONDAS_THERMAL_MOSS_PATCH,
                DWMConfiguredFeatures.MONDAS_THERMAL_MOSS_PATCH, 60);
        registerCavernFloor(registerable, configured, DWMPlacedFeatures.MONDAS_THERMAL_POOL,
                DWMConfiguredFeatures.MONDAS_THERMAL_POOL, 20);
    }

    private static void registerCavernFloor(
            BootstrapContext<PlacedFeature> registerable,
            HolderGetter<ConfiguredFeature<?, ?>> configured,
            ResourceKey<PlacedFeature> key,
            ResourceKey<ConfiguredFeature<?, ?>> feature,
            int attempts
    ) {
        PlacementUtils.register(
                registerable,
                key,
                configured.getOrThrow(feature),
                CountPlacement.of(attempts),
                InSquarePlacement.spread(),
                PlacementUtils.RANGE_BOTTOM_TO_MAX_TERRAIN_HEIGHT,
                EnvironmentScanPlacement.scanningFor(
                        Direction.DOWN, BlockPredicate.solid(), BlockPredicate.ONLY_IN_AIR_PREDICATE, 12),
                RandomOffsetPlacement.vertical(ConstantInt.of(1)),
                BiomeFilter.biome()
        );
    }
}
