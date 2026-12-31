package com.adamkali.dwm.entity;

import com.adamkali.dwm.world.DWMBiomeKeys;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.phys.Vec3;

import java.util.Collection;
import java.util.Map;

/** Numbers and pure rules for Cybermen on Mondas: squad size, formation, march, spawning and guard posts. */
public final class CyberPatrolLogic {
    public static final int MIN_SQUAD = 3;
    public static final int MAX_SQUAD = 5;

    public static final double MIN_LEG = 24.0;
    public static final double MAX_LEG = 48.0;
    /** A new leg turns at most this far from the last heading, so a patrol crosses the land instead of circling. */
    public static final double MAX_TURN = Math.PI / 3.0;

    public static final double ROW_SPACING = 1.8;
    public static final double FILE_OFFSET = 0.8;

    /** Room to keep around a waypoint for the followers behind the leader. */
    public static final int COLUMN_ROOM = 8;

    /** Squad members further apart than this have lost each other. */
    public static final double SQUAD_RADIUS = 48.0;
    /** A follower further than this from its leader finds its own way back. */
    public static final double REGROUP_DISTANCE = 9.0;
    /** The leader halts while a follower is further than this away, for at most {@link #MAX_WAIT_TICKS}. */
    public static final double WAIT_DISTANCE = 11.0;
    public static final int MAX_WAIT_TICKS = 300;

    /** A stranded member may jump down this far to get back: costly, but less than half its health. */
    public static final int STRANDED_FALL_DISTANCE = 10;

    /** Alerted members keep up the chase this far from the player; the squad column is longer than one sight range. */
    public static final double ALERT_RADIUS = 40.0;
    /** The squad gives up this long after its last member lost sight of the target. */
    public static final int ALERT_MEMORY_TICKS = 100;

    /** Heard at 16 blocks per unit of volume, so 40 blocks: well past the 24-block sight range. */
    public static final float STEP_VOLUME = 2.5F;

    /** Squad members stay until a player is this far away, so a squad never thins out in view. */
    public static final double DESPAWN_DISTANCE = 128.0;

    /** A guard this far from its post drops its target and goes back. */
    public static final double POST_LEASH = 40.0;
    /** A guard this close to its post stands still. */
    public static final double POST_ARRIVE_DISTANCE = 0.8;
    private static final float WATCH_SWEEP_DEGREES = 30.0F;
    private static final int WATCH_SWEEP_TICKS = 240;

    /**
     * How often a patrol appears in a biome. Every CyberMondan adds {@link #SPAWN_CHARGE} to its surroundings, and a
     * squad only spawns where the sum of charge / distance stays within {@code energyBudget}. {@code chance} slows
     * the refill, because on a planet without daylight nearly every attempt would succeed.
     */
    public record SpawnRate(double energyBudget, float chance) {
    }

    public static final double SPAWN_CHARGE = 1.0;
    public static final int SPAWN_WEIGHT = 100;
    public static final SpawnRate MACHINE_FIELDS = new SpawnRate(0.16, 0.02F);
    public static final SpawnRate FROST_PLAINS = new SpawnRate(0.05, 0.003F);
    public static final SpawnRate FROSTWOOD = new SpawnRate(0.02, 0.0005F);

    private static final Map<ResourceKey<Biome>, SpawnRate> SPAWN_RATES = Map.of(
            DWMBiomeKeys.MONDAS_MACHINE_FIELDS, MACHINE_FIELDS,
            DWMBiomeKeys.MONDAS_FROST_PLAINS, FROST_PLAINS,
            DWMBiomeKeys.MONDAS_FROSTWOOD, FROSTWOOD
    );

    /** One member as its squadmates see it. Slots are unique within a squad. */
    public record Member(int slot, boolean leader) {
    }

    private CyberPatrolLogic() {
    }

    /** Patrols march under the open sky only. Other spawn reasons follow the vanilla monster rule. */
    public static boolean canSpawn(
            EntityType<? extends Mob> type,
            ServerLevelAccessor level,
            EntitySpawnReason reason,
            BlockPos pos,
            RandomSource random
    ) {
        if (reason == EntitySpawnReason.NATURAL) {
            if (!level.canSeeSky(pos)) {
                return false;
            }
            SpawnRate rate = level.getBiome(pos).unwrapKey().map(SPAWN_RATES::get).orElse(null);
            if (rate != null && random.nextFloat() >= rate.chance()) {
                return false;
            }
            if (!isActiveAround(level.getLevel(), pos)) {
                return false;
            }
        }
        return Monster.checkMonsterSpawnRules(type, level, reason, pos, random);
    }

    /** Mobs stand frozen outside the active area around players, so a squad that crosses its edge would split. */
    static boolean isActiveAround(ServerLevel level, BlockPos pos) {
        return level.canSpawnEntitiesInChunk(ChunkPos.containing(pos))
                && Direction.Plane.HORIZONTAL.stream().allMatch(side -> level.canSpawnEntitiesInChunk(
                        ChunkPos.containing(pos.relative(side, COLUMN_ROOM))));
    }

    public static int squadSize(RandomSource random) {
        return MIN_SQUAD + random.nextInt(MAX_SQUAD - MIN_SQUAD + 1);
    }

    /**
     * Whether {@code self} leads, given the squadmates it can find. The current leader keeps the post; without one
     * the lowest slot takes over. If two halves of a split squad meet again, the leader with the lower slot stays.
     */
    public static boolean shouldLead(Member self, Collection<Member> mates) {
        boolean leaderless = !self.leader() && mates.stream().noneMatch(Member::leader);
        if (!self.leader() && !leaderless) {
            return false;
        }
        return mates.stream().noneMatch(mate -> (leaderless || mate.leader()) && mate.slot() < self.slot());
    }

    /** Place in the column behind the leader, from 0. Gaps left by fallen members close up. */
    public static int fileIndex(Member self, Collection<Member> mates) {
        return (int) mates.stream().filter(mate -> !mate.leader() && mate.slot() < self.slot()).count();
    }

    public static double rowDistance(int fileIndex) {
        return (fileIndex / 2 + 1) * ROW_SPACING;
    }

    /** Sideways offset to the right of the march: even places form the left file, odd ones the right. */
    public static double fileOffset(int fileIndex) {
        return fileIndex % 2 == 0 ? -FILE_OFFSET : FILE_OFFSET;
    }

    /** The point {@code offset} to the right of {@code point} for someone walking along {@code direction}. */
    public static Vec3 toTheRight(Vec3 point, Vec3 direction, double offset) {
        return point.add(-direction.z * offset, 0.0, direction.x * offset);
    }

    /** Heading of the next leg in radians. {@code spread} runs from 0 (straight on) to 1 (any direction). */
    public static double nextHeading(double heading, double spread, RandomSource random) {
        double turn = MAX_TURN + (Math.PI - MAX_TURN) * spread;
        return heading + (random.nextDouble() * 2.0 - 1.0) * turn;
    }

    public static BlockPos waypoint(BlockPos from, double heading, RandomSource random) {
        // One block inside both ends, so rounding to a block never leaves the range.
        double length = MIN_LEG + 1.0 + random.nextDouble() * (MAX_LEG - MIN_LEG - 2.0);
        return from.offset(
                (int) Math.round(Math.cos(heading) * length), 0, (int) Math.round(Math.sin(heading) * length));
    }

    public static boolean isTooFarFromPost(BlockPos pos, BlockPos post) {
        return pos.distSqr(post) > POST_LEASH * POST_LEASH;
    }

    /** How far a guard on watch turns its head from the direction it faces, in degrees. */
    public static float watchSweep(int tick) {
        return WATCH_SWEEP_DEGREES * (float) Math.sin(tick * 2.0 * Math.PI / WATCH_SWEEP_TICKS);
    }

    public static boolean leaderWaits(double furthestMate, int waitedTicks) {
        return furthestMate > WAIT_DISTANCE && waitedTicks < MAX_WAIT_TICKS;
    }
}
