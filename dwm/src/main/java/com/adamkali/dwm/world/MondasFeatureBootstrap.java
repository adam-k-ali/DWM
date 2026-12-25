package com.adamkali.dwm.world;

import com.adamkali.dwm.block.DWMBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.placement.PlacementUtils;
import net.minecraft.data.worldgen.placement.VegetationPlacements;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.random.WeightedList;
import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.SimpleBlockConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.VegetationPatchConfiguration;
import net.minecraft.world.level.levelgen.feature.featuresize.TwoLayersFeatureSize;
import net.minecraft.world.level.levelgen.feature.foliageplacers.BlobFoliagePlacer;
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
 * Mondas ground detail and plants: steel debris on the Machine Fields, moss, warm pools and ventcaps in the
 * Thermal Caverns, Frostwood trees, rimebloom and frost lichen on the frozen surface.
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

        registerPlant(registerable, DWMConfiguredFeatures.RIMEBLOOM, DWMBlocks.RIMEBLOOM);
        registerPlant(registerable, DWMConfiguredFeatures.FROST_LICHEN, DWMBlocks.FROST_LICHEN);
        registerPlant(registerable, DWMConfiguredFeatures.VENTCAP, DWMBlocks.VENTCAP);
        BlockStateProvider log = BlockStateProvider.simple(DWMBlocks.FROSTWOOD_LOG);
        registerable.register(
                DWMConfiguredFeatures.FROSTWOOD,
                new ConfiguredFeature<>(Feature.TREE, new TreeConfiguration.TreeConfigurationBuilder(
                        log,
                        new FrostwoodTrunkPlacer(8, 2, 0),
                        // Required by the format, but the trunk placer never asks for foliage.
                        log,
                        new BlobFoliagePlacer(ConstantInt.of(0), ConstantInt.of(0), 0),
                        new TwoLayersFeatureSize(1, 0, 1),
                        TreeConfiguration.defaultPlaceBelowTreeTrunkProvider(registerable.lookup(Registries.BIOME))
                ).ignoreVines().build())
        );
    }

    private static void registerPlant(
            BootstrapContext<ConfiguredFeature<?, ?>> registerable,
            ResourceKey<ConfiguredFeature<?, ?>> key,
            Block plant
    ) {
        registerable.register(key, new ConfiguredFeature<>(
                Feature.SIMPLE_BLOCK, new SimpleBlockConfiguration(BlockStateProvider.simple(plant))));
    }

    /** Bare moss: ventcaps have their own feature, because they also grow on the stone between patches. */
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

        PlacementUtils.register(
                registerable,
                DWMPlacedFeatures.FROSTWOOD_TREES,
                configured.getOrThrow(DWMConfiguredFeatures.FROSTWOOD),
                VegetationPlacements.treePlacement(PlacementUtils.countExtra(7, 0.1F, 1), DWMBlocks.FROSTWOOD_SAPLING)
        );
        registerSurfacePatch(registerable, configured, DWMPlacedFeatures.RIMEBLOOM_PATCH,
                DWMConfiguredFeatures.RIMEBLOOM, DWMBlocks.RIMEBLOOM, 3, 24, 6);
        registerSurfacePatch(registerable, configured, DWMPlacedFeatures.FROST_LICHEN_PATCH,
                DWMConfiguredFeatures.FROST_LICHEN, DWMBlocks.FROST_LICHEN, 1, 64, 7);
        PlacementUtils.register(
                registerable,
                DWMPlacedFeatures.VENTCAP_PATCH,
                configured.getOrThrow(DWMConfiguredFeatures.VENTCAP),
                CountPlacement.of(140),
                InSquarePlacement.spread(),
                PlacementUtils.RANGE_BOTTOM_TO_MAX_TERRAIN_HEIGHT,
                EnvironmentScanPlacement.scanningFor(
                        Direction.DOWN, BlockPredicate.solid(), BlockPredicate.ONLY_IN_AIR_PREDICATE, 12),
                RandomOffsetPlacement.vertical(ConstantInt.of(1)),
                CountPlacement.of(6),
                RandomOffsetPlacement.ofTriangle(3, 1),
                BlockPredicateFilter.forPredicate(survivesInAir(DWMBlocks.VENTCAP)),
                BiomeFilter.biome()
        );
    }

    /** The biome check comes last, so a patch on a border does not spill into a biome without the plant. */
    private static void registerSurfacePatch(
            BootstrapContext<PlacedFeature> registerable,
            HolderGetter<ConfiguredFeature<?, ?>> configured,
            ResourceKey<PlacedFeature> key,
            ResourceKey<ConfiguredFeature<?, ?>> feature,
            Block plant,
            int rarity,
            int tries,
            int spread
    ) {
        PlacementUtils.register(
                registerable,
                key,
                configured.getOrThrow(feature),
                RarityFilter.onAverageOnceEvery(rarity),
                InSquarePlacement.spread(),
                PlacementUtils.HEIGHTMAP,
                CountPlacement.of(tries),
                RandomOffsetPlacement.ofTriangle(spread, 3),
                BlockPredicateFilter.forPredicate(survivesInAir(plant)),
                BiomeFilter.biome()
        );
    }

    private static BlockPredicate survivesInAir(Block plant) {
        return BlockPredicate.allOf(
                BlockPredicate.ONLY_IN_AIR_PREDICATE,
                BlockPredicate.wouldSurvive(plant.defaultBlockState(), BlockPos.ZERO)
        );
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
