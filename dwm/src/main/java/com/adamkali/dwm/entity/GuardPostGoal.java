package com.adamkali.dwm.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;

import java.util.EnumSet;

/** A stationed CyberMondan stands at its post, slowly turning its head, and walks back there after a chase. */
public class GuardPostGoal extends Goal {
    private static final int REPATH_INTERVAL = 20;

    private final CyberMondanEntity cyberman;
    private final double speed;
    private int watchTick;
    private int repathIn;

    public GuardPostGoal(CyberMondanEntity cyberman, double speed) {
        this.cyberman = cyberman;
        this.speed = speed;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        LivingEntity target = cyberman.getTarget();
        return cyberman.getPost() != null && (target == null || !target.isAlive());
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void start() {
        watchTick = 0;
        repathIn = 0;
    }

    @Override
    public void stop() {
        cyberman.getNavigation().stop();
    }

    @Override
    public void tick() {
        BlockPos post = cyberman.getPost();
        if (post == null) {
            return;
        }
        double x = post.getX() + 0.5;
        double z = post.getZ() + 0.5;
        if (cyberman.distanceToSqr(x, post.getY(), z)
                <= CyberPatrolLogic.POST_ARRIVE_DISTANCE * CyberPatrolLogic.POST_ARRIVE_DISTANCE) {
            cyberman.getNavigation().stop();
            cyberman.setYRot(cyberman.postYaw());
            cyberman.yBodyRot = cyberman.postYaw();
            cyberman.setYHeadRot(cyberman.postYaw() + CyberPatrolLogic.watchSweep(watchTick++));
            repathIn = 0;
            return;
        }
        watchTick = 0;
        // One path may not reach all the way back, so the guard finds the rest when the first part ends.
        if (--repathIn <= 0 && cyberman.getNavigation().isDone()) {
            repathIn = REPATH_INTERVAL;
            cyberman.getNavigation().moveTo(x, post.getY(), z, 0, speed);
        }
    }
}
