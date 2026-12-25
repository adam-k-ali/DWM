package com.adamkali.dwm.entity;

import com.adamkali.dwm.world.structure.MondasianRefugeStructure;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.levelgen.structure.Structure;

import java.util.function.Predicate;

/**
 * Spawn policy for {@link MondasianEntity}. They are never in a biome spawn list: refuge homes place them, and
 * only positions inside a refuge accept an ambient spawn.
 */
public final class MondasianSpawnRules {
    private MondasianSpawnRules() {
    }

    /** Ambient reasons need a refuge; every deliberate one (egg, command, structure, ...) is allowed anywhere. */
    public static boolean allowsSpawn(EntitySpawnReason reason, boolean insideRefuge) {
        return insideRefuge
                || (reason != EntitySpawnReason.NATURAL && reason != EntitySpawnReason.CHUNK_GENERATION);
    }

    /**
     * Whether {@code pos} is within any piece of a refuge. A worldgen region never counts as inside, because
     * looking up structures there would run off the main thread.
     */
    public static boolean isInsideRefuge(ServerLevelAccessor level, BlockPos pos) {
        return level instanceof ServerLevel serverLevel && serverLevel.structureManager()
                .getStructureWithPieceAt(pos, (Predicate<Holder<Structure>>) holder -> holder.is(MondasianRefugeStructure.KEY))
                .isValid();
    }

    public static boolean checkSpawnRules(
            EntityType<? extends MondasianEntity> type,
            ServerLevelAccessor level,
            EntitySpawnReason reason,
            BlockPos pos,
            RandomSource random
    ) {
        return Mob.checkMobSpawnRules(type, level, reason, pos, random)
                && allowsSpawn(reason, isInsideRefuge(level, pos));
    }
}
