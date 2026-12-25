package com.adamkali.dwm.entity;

import com.adamkali.dwm.block.DWMBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Spawn policy for Mondas animals. The vanilla animal rule needs light above 8, which the sunless planet never
 * has, so these look at the ground instead and ignore light. Biome spawn lists decide where on Mondas each lives.
 * The {@code allows*} methods are the pure decisions, so they can be unit-tested without a world.
 */
public final class MondasFaunaSpawnRules {
    private MondasFaunaSpawnRules() {
    }

    /**
     * Herds live on frozen ground or snow. Ambient spawns also need open sky, because the surface biomes reach
     * down into the caves below them.
     */
    public static boolean allowsFrostback(EntitySpawnReason reason, boolean onFrozenGround, boolean canSeeSky) {
        return onFrozenGround && (!isAmbient(reason) || canSeeSky);
    }

    /** Ambient spawns need the thermal moss of the cavern floor. */
    public static boolean allowsLanternmoth(EntitySpawnReason reason, boolean onThermalMoss) {
        return !isAmbient(reason) || onThermalMoss;
    }

    /** {@link net.minecraft.world.entity.SpawnPlacements.SpawnPredicate} used by {@link DWMEntityTypes#FROSTBACK}. */
    public static boolean checkFrostback(
            EntityType<? extends FrostbackEntity> type,
            LevelAccessor level,
            EntitySpawnReason reason,
            BlockPos pos,
            RandomSource random
    ) {
        BlockState ground = level.getBlockState(pos.below());
        // Every Mondas ground block counts as dirt.
        return allowsFrostback(reason, ground.is(BlockTags.DIRT) || ground.is(Blocks.SNOW_BLOCK), level.canSeeSky(pos));
    }

    /** {@link net.minecraft.world.entity.SpawnPlacements.SpawnPredicate} used by {@link DWMEntityTypes#LANTERNMOTH}. */
    public static boolean checkLanternmoth(
            EntityType<? extends LanternmothEntity> type,
            LevelAccessor level,
            EntitySpawnReason reason,
            BlockPos pos,
            RandomSource random
    ) {
        return allowsLanternmoth(reason, level.getBlockState(pos.below()).is(DWMBlocks.THERMAL_MOSS));
    }

    private static boolean isAmbient(EntitySpawnReason reason) {
        return reason == EntitySpawnReason.NATURAL || reason == EntitySpawnReason.CHUNK_GENERATION;
    }
}
