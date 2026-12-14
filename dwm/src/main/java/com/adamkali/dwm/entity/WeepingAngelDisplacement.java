package com.adamkali.dwm.entity;

import com.adamkali.dwm.sound.DWMSounds;
import com.adamkali.dwm.tardis.interior.TardisTeleport;
import com.adamkali.dwm.tardis.logic.LandingSiteLogic;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.TicketType;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.core.Direction;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.OptionalInt;
import java.util.UUID;

/**
 * Sends a player to a random safe spot far away when a {@link WeepingAngelEntity} displaces them.
 * <p>
 * The far chunk is usually not loaded, so each job pins the target chunk with a loading ticket and waits for
 * it, then looks for a safe standing place in that column. A column with none (water, lava, a cave roof
 * overhead) is skipped for a new one. If no spot is found in time the player takes the statue's heavy hit
 * instead. The pure parts ({@link #pickTarget}, {@link #isSafeStand}, {@link #clampToBounds}) are unit-tested.
 */
public final class WeepingAngelDisplacement {
    public static final int MIN_RADIUS = 64;
    public static final int MAX_RADIUS = 1000;
    /** Columns tried before giving up. */
    public static final int MAX_ATTEMPTS = 6;
    /** Ticks a job may run before it falls back to damage. */
    public static final int TIMEOUT_TICKS = 100;
    /** Damage dealt when no safe spot could be found. */
    public static final float FALLBACK_DAMAGE = 14.0F;

    private static final TicketType DISPLACE_TICKET = new TicketType(40L, TicketType.FLAG_LOADING);
    private static final List<Job> JOBS = new ArrayList<>();
    private static boolean registered;

    private WeepingAngelDisplacement() {
    }

    /** Inclusive horizontal bounds a destination may fall in (the world border). */
    public record Bounds(double minX, double minZ, double maxX, double maxZ) {
        public static Bounds of(WorldBorder border) {
            return new Bounds(border.getMinX(), border.getMinZ(), border.getMaxX(), border.getMaxZ());
        }
    }

    public record Column(int x, int z) {
    }

    // ------------------------------------------------------------------ pure rules

    /** Uniform point in the ring between {@code minRadius} and {@code maxRadius} around the origin, kept inside {@code bounds}. */
    public static Column pickTarget(
            RandomSource random,
            double originX,
            double originZ,
            int minRadius,
            int maxRadius,
            Bounds bounds
    ) {
        double minSq = (double) minRadius * minRadius;
        double maxSq = (double) maxRadius * maxRadius;
        double radius = Math.sqrt(minSq + random.nextDouble() * (maxSq - minSq));
        double angle = random.nextDouble() * Math.PI * 2.0;
        double x = originX + Math.cos(angle) * radius;
        double z = originZ + Math.sin(angle) * radius;
        return clampToBounds(x, z, bounds);
    }

    /** Pulls a point one block inside {@code bounds} on each axis. */
    public static Column clampToBounds(double x, double z, Bounds bounds) {
        double cx = Math.max(bounds.minX() + 1.0, Math.min(bounds.maxX() - 1.0, x));
        double cz = Math.max(bounds.minZ() + 1.0, Math.min(bounds.maxZ() - 1.0, z));
        return new Column((int) Math.floor(cx), (int) Math.floor(cz));
    }

    /** A player can stand here: solid floor, free feet and head, no liquid, nothing harmful underfoot. */
    public static boolean isSafeStand(
            boolean floorSturdy,
            boolean feetFree,
            boolean headFree,
            boolean anyFluid,
            boolean hazardFloor
    ) {
        return floorSturdy && feetFree && headFree && !anyFluid && !hazardFloor;
    }

    // ------------------------------------------------------------------ service

    public static synchronized void initialize() {
        if (registered) {
            return;
        }
        registered = true;
        ServerTickEvents.END_SERVER_TICK.register(WeepingAngelDisplacement::onEndTick);
    }

    /** Whether a displacement is already running for this player. */
    public static boolean isPending(ServerPlayer player) {
        UUID id = player.getUUID();
        synchronized (JOBS) {
            return JOBS.stream().anyMatch(job -> job.player.equals(id));
        }
    }

    /** Starts displacing {@code player}; does nothing if one is already running. */
    public static void begin(ServerLevel level, ServerPlayer player) {
        if (isPending(player)) {
            return;
        }
        Job job = new Job(player.getUUID(), level.dimension().identifier().toString());
        job.target = pickTarget(level.getRandom(), player.getX(), player.getZ(),
                MIN_RADIUS, MAX_RADIUS, Bounds.of(level.getWorldBorder()));
        synchronized (JOBS) {
            JOBS.add(job);
        }
        player.addEffect(new MobEffectInstance(MobEffects.DARKNESS, TIMEOUT_TICKS, 0, false, false));
        player.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, TIMEOUT_TICKS, 4, false, false));
    }

    private static void onEndTick(MinecraftServer server) {
        synchronized (JOBS) {
            Iterator<Job> iterator = JOBS.iterator();
            while (iterator.hasNext()) {
                Job job = iterator.next();
                if (tickJob(server, job)) {
                    iterator.remove();
                }
            }
        }
    }

    /** Returns true when the job is finished and should be removed. */
    private static boolean tickJob(MinecraftServer server, Job job) {
        ServerPlayer player = server.getPlayerList().getPlayer(job.player);
        if (player == null || !player.isAlive() || player.hasDisconnected()) {
            return true;
        }
        ServerLevel level = player.level() instanceof ServerLevel serverLevel ? serverLevel : null;
        if (level == null || !level.dimension().identifier().toString().equals(job.dimension)) {
            return true;
        }
        job.age++;
        if (job.age > TIMEOUT_TICKS || job.attempts >= MAX_ATTEMPTS) {
            return fallback(level, player);
        }
        ChunkPos chunk = new ChunkPos(job.target.x() >> 4, job.target.z() >> 4);
        level.getChunkSource().addTicketWithRadius(DISPLACE_TICKET, chunk, 1);
        if (!LandingSiteLogic.isChunkLoaded(level, job.target.x(), job.target.z())) {
            return false;
        }
        BlockPos stand = findStand(level, job.target.x(), job.target.z());
        if (stand == null) {
            job.attempts++;
            job.target = pickTarget(level.getRandom(), player.getX(), player.getZ(),
                    MIN_RADIUS, MAX_RADIUS, Bounds.of(level.getWorldBorder()));
            return false;
        }
        level.playSound(null, player.blockPosition(), DWMSounds.WEEPING_ANGEL_DISPLACE, SoundSource.HOSTILE, 1.0F, 1.0F);
        TardisTeleport.teleport(player, level, stand, player.getYRot());
        player.resetFallDistance();
        level.playSound(null, stand, DWMSounds.WEEPING_ANGEL_DISPLACE, SoundSource.HOSTILE, 1.0F, 1.0F);
        return true;
    }

    private static boolean fallback(ServerLevel level, ServerPlayer player) {
        player.hurtServer(level, level.damageSources().generic(), FALLBACK_DAMAGE);
        return true;
    }

    /**
     * Feet position of a safe standing place in the (loaded) column: the surface, or the highest safe floor
     * under a dimensional ceiling such as the Nether roof. {@code null} when the column has none.
     */
    static BlockPos findStand(ServerLevel level, int x, int z) {
        OptionalInt ceiling = LandingSiteLogic.ceilingExclusiveY(level);
        int heightmapY = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
        if (ceiling.isEmpty() || heightmapY < ceiling.getAsInt()) {
            BlockPos pos = new BlockPos(x, heightmapY, z);
            return standsAt(level, pos) ? pos : null;
        }
        for (int y = ceiling.getAsInt() - 1; y > level.getMinY(); y--) {
            BlockPos pos = new BlockPos(x, y, z);
            if (standsAt(level, pos)) {
                return pos;
            }
        }
        return null;
    }

    private static boolean standsAt(ServerLevel level, BlockPos feet) {
        if (level.isOutsideBuildHeight(feet) || level.isOutsideBuildHeight(feet.above())) {
            return false;
        }
        BlockPos floorPos = feet.below();
        BlockState floor = level.getBlockState(floorPos);
        BlockState feetState = level.getBlockState(feet);
        BlockState headState = level.getBlockState(feet.above());
        boolean floorSturdy = floor.isFaceSturdy(level, floorPos, Direction.UP);
        boolean feetFree = feetState.getCollisionShape(level, feet).isEmpty();
        boolean headFree = headState.getCollisionShape(level, feet.above()).isEmpty();
        boolean anyFluid = !feetState.getFluidState().isEmpty()
                || !headState.getFluidState().isEmpty()
                || !floor.getFluidState().isEmpty();
        boolean hazard = floor.is(Blocks.MAGMA_BLOCK) || floor.is(Blocks.CACTUS)
                || floor.is(Blocks.CAMPFIRE) || floor.is(Blocks.SOUL_CAMPFIRE)
                || feetState.is(Blocks.FIRE) || feetState.is(Blocks.SOUL_FIRE)
                || feetState.is(Blocks.SWEET_BERRY_BUSH) || feetState.is(Blocks.WITHER_ROSE);
        return isSafeStand(floorSturdy, feetFree, headFree, anyFluid, hazard);
    }

    private static final class Job {
        final UUID player;
        final String dimension;
        Column target;
        int attempts;
        int age;

        Job(UUID player, String dimension) {
            this.player = player;
            this.dimension = dimension;
        }
    }
}
