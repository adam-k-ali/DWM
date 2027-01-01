package com.adamkali.dwm.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;

/**
 * A squad member keeps its place in two files behind the leader. It walks the leader's own trail, which needs no
 * path of its own. Only a member that has fallen far behind, such as after a fight, finds a path back.
 */
public class SquadFollowGoal extends Goal {
    private static final double IN_PLACE = 0.3;
    private static final double LAGGING = 1.2;
    private static final double REGROUPED_DISTANCE = 4.0;
    private static final int REPATH_INTERVAL = 20;
    private static final int STRANDED_TICKS = 100;

    private final CyberMondanEntity cyberman;
    private final double speed;
    private final double catchUpSpeed;
    private boolean regrouping;
    private int repathIn;
    private double closest;
    private int ticksSinceProgress;

    public SquadFollowGoal(CyberMondanEntity cyberman, double speed, double catchUpSpeed) {
        this.cyberman = cyberman;
        this.speed = speed;
        this.catchUpSpeed = catchUpSpeed;
        this.setFlags(EnumSet.of(Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        LivingEntity target = cyberman.getTarget();
        return (target == null || !target.isAlive()) && cyberman.squadLeader() != null;
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void start() {
        regrouping = false;
        repathIn = 0;
    }

    @Override
    public void stop() {
        cyberman.setStranded(false);
        cyberman.getNavigation().stop();
    }

    @Override
    public void tick() {
        CyberMondanEntity leader = cyberman.squadLeader();
        if (leader == null) {
            return;
        }
        double distance = cyberman.distanceTo(leader);
        if (distance > CyberPatrolLogic.REGROUP_DISTANCE && !regrouping) {
            regrouping = true;
            closest = distance;
            ticksSinceProgress = 0;
        } else if (distance < REGROUPED_DISTANCE && regrouping) {
            regrouping = false;
            cyberman.setStranded(false);
            cyberman.getNavigation().stop();
        }
        if (regrouping) {
            if (distance < closest - 1.0) {
                closest = distance;
                ticksSinceProgress = 0;
            } else if (++ticksSinceProgress > STRANDED_TICKS) {
                cyberman.setStranded(true);
            }
            if (--repathIn <= 0) {
                repathIn = REPATH_INTERVAL;
                cyberman.getNavigation().moveTo(leader, catchUpSpeed);
            }
            return;
        }

        Vec3 place = place(leader);
        if (place == null) {
            return;
        }
        double offBy = place.subtract(cyberman.position()).horizontalDistance();
        if (offBy < IN_PLACE) {
            return;
        }
        cyberman.getMoveControl().setWantedPosition(place.x, place.y, place.z, offBy > LAGGING ? catchUpSpeed : speed);
        if (cyberman.horizontalCollision && cyberman.onGround()) {
            cyberman.getJumpControl().jump();
        }
    }

    /** Null until the leader has walked far enough to leave a place behind it. */
    private @Nullable Vec3 place(CyberMondanEntity leader) {
        int index = cyberman.fileIndex();
        MarchTrail.Point point = leader.marchTrail().behind(leader.position(), CyberPatrolLogic.rowDistance(index));
        if (point == null) {
            return null;
        }
        Vec3 beside = CyberPatrolLogic.toTheRight(point.position(), point.direction(), CyberPatrolLogic.fileOffset(index));
        return isSafe(beside) ? beside : point.position();
    }

    /** The ground beside the trail may be a wall or a drop; then the member steps in line on the trail itself. */
    private boolean isSafe(Vec3 place) {
        BlockPos feet = BlockPos.containing(place.x, place.y + 0.1, place.z);
        double half = cyberman.getBbWidth() / 2.0;
        AABB body = new AABB(place.x - half, place.y + 0.05, place.z - half,
                place.x + half, place.y + cyberman.getBbHeight(), place.z + half);
        return cyberman.level().getFluidState(feet).isEmpty()
                && !cyberman.level().getBlockState(feet.below()).getCollisionShape(cyberman.level(), feet.below()).isEmpty()
                && cyberman.level().noCollision(cyberman, body);
    }
}
