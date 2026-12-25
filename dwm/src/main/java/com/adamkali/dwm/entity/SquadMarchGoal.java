package com.adamkali.dwm.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.levelgen.Heightmap;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;

/** The patrol leader walks from waypoint to waypoint and halts while a follower is far behind. */
public class SquadMarchGoal extends Goal {
    private static final double ARRIVE_DISTANCE = 3.0;
    private static final int REPATH_INTERVAL = 20;
    /** Gives up on a waypoint after this long without getting closer to it. */
    private static final int STUCK_TICKS = 160;
    private static final int WAYPOINT_TRIES = 6;

    private final CyberMondanEntity cyberman;
    private final double speed;
    private @Nullable BlockPos waypoint;
    private double heading;
    private double closest;
    private int ticksSinceProgress;
    private int waitedTicks;
    private int repathIn;

    public SquadMarchGoal(CyberMondanEntity cyberman, double speed) {
        this.cyberman = cyberman;
        this.speed = speed;
        this.setFlags(EnumSet.of(Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        LivingEntity target = cyberman.getTarget();
        return cyberman.isSquadLeader() && (target == null || !target.isAlive());
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void start() {
        cyberman.marchTrail().clear();
        heading = cyberman.getRandom().nextDouble() * Math.PI * 2.0;
        waypoint = null;
        waitedTicks = 0;
        repathIn = 0;
    }

    @Override
    public void stop() {
        cyberman.getNavigation().stop();
        cyberman.setStranded(false);
        waypoint = null;
    }

    @Override
    public void tick() {
        cyberman.marchTrail().add(cyberman.position());

        double furthestMate = cyberman.furthestSquadmate();
        if (CyberPatrolLogic.leaderWaits(furthestMate, waitedTicks)) {
            waitedTicks++;
            cyberman.getNavigation().stop();
            repathIn = 0;
            return;
        }
        if (furthestMate <= CyberPatrolLogic.WAIT_DISTANCE) {
            waitedTicks = 0;
        }

        repathIn--;
        if (waypoint == null) {
            if (repathIn > 0) {
                return;
            }
            waypoint = pickWaypoint();
            if (waypoint == null) {
                repathIn = REPATH_INTERVAL;
                return;
            }
            closest = Double.MAX_VALUE;
            ticksSinceProgress = 0;
        }

        double dx = waypoint.getX() + 0.5 - cyberman.getX();
        double dz = waypoint.getZ() + 0.5 - cyberman.getZ();
        double distance = Math.sqrt(dx * dx + dz * dz);
        if (distance < closest - 1.0) {
            closest = distance;
            ticksSinceProgress = 0;
        } else {
            ticksSinceProgress++;
        }
        if (distance <= ARRIVE_DISTANCE) {
            cyberman.setStranded(false);
            waypoint = null;
            return;
        }
        if (ticksSinceProgress > STUCK_TICKS) {
            // Something is in the way, so the patrol turns round, and may jump down to get off a ledge.
            cyberman.setStranded(true);
            heading += Math.PI;
            waypoint = null;
            return;
        }
        // A leg can be longer than one path, so the leader finds the rest when the first part ends.
        if (repathIn <= 0 && cyberman.getNavigation().isDone()) {
            repathIn = REPATH_INTERVAL;
            cyberman.getNavigation().moveTo(waypoint.getX() + 0.5, waypoint.getY(), waypoint.getZ() + 0.5, speed);
        }
    }

    /** Prefers to carry on in the same direction and turns wider each time the ground there is no good. */
    private @Nullable BlockPos pickWaypoint() {
        for (int attempt = 0; attempt < WAYPOINT_TRIES; attempt++) {
            double spread = attempt / (WAYPOINT_TRIES - 1.0);
            double candidateHeading = CyberPatrolLogic.nextHeading(heading, spread, cyberman.getRandom());
            BlockPos flat = CyberPatrolLogic.waypoint(cyberman.blockPosition(), candidateHeading, cyberman.getRandom());
            if (!CyberPatrolLogic.isActiveAround(getServerLevel(cyberman), flat)) {
                continue;
            }
            BlockPos ground = cyberman.level().getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, flat);
            if (cyberman.level().getFluidState(ground.below()).isEmpty()) {
                heading = candidateHeading;
                return ground;
            }
        }
        return null;
    }
}
