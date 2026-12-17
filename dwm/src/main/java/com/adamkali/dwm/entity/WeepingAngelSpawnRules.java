package com.adamkali.dwm.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.ServerLevelAccessor;

/**
 * Spawn policy for {@link WeepingAngelEntity}. Ambient spawns ({@link EntitySpawnReason#NATURAL},
 * {@link EntitySpawnReason#CHUNK_GENERATION}) only happen in caves: well below sea level with no open sky
 * overhead. Every other reason (spawn egg, command, spawner, ...) is always allowed.
 * {@link #allowsNaturalSpawn} is the pure decision so it can be unit-tested without a world.
 */
public final class WeepingAngelSpawnRules {
    /** An ambient spawn must be at least this many blocks below sea level. */
    public static final int MIN_DEPTH_BELOW_SEA_LEVEL = 8;

    private WeepingAngelSpawnRules() {
    }

    public static boolean allowsNaturalSpawn(EntitySpawnReason reason, boolean canSeeSky, int y, int seaLevel) {
        if (reason == EntitySpawnReason.NATURAL || reason == EntitySpawnReason.CHUNK_GENERATION) {
            return !canSeeSky && y < seaLevel - MIN_DEPTH_BELOW_SEA_LEVEL;
        }
        return true;
    }

    /** {@link net.minecraft.world.entity.SpawnPlacements.SpawnPredicate} used by {@link DWMEntityTypes#WEEPING_ANGEL}. */
    public static boolean checkSpawnRules(
            EntityType<? extends WeepingAngelEntity> type,
            ServerLevelAccessor level,
            EntitySpawnReason reason,
            BlockPos pos,
            RandomSource random
    ) {
        return Monster.checkMonsterSpawnRules(type, level, reason, pos, random)
                && allowsNaturalSpawn(reason, level.canSeeSky(pos), pos.getY(), level.getSeaLevel());
    }
}
