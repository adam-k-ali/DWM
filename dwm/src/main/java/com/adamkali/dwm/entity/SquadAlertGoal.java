package com.adamkali.dwm.entity;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.target.TargetGoal;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;

/**
 * One sighting alerts the squad: a member without a target takes on what a squadmate can see. The chase lasts
 * until nobody in the squad has seen the target for {@link CyberPatrolLogic#ALERT_MEMORY_TICKS}.
 */
public class SquadAlertGoal extends TargetGoal {
    private static final int LOOK_INTERVAL = 5;

    private final CyberMondanEntity cyberman;
    private long nextLook;
    private long lastSeen;

    public SquadAlertGoal(CyberMondanEntity cyberman) {
        super(cyberman, false);
        this.cyberman = cyberman;
        this.setFlags(EnumSet.of(Flag.TARGET));
    }

    @Override
    public boolean canUse() {
        // A target handed over by vanilla's hurt-by alert has no goal to end it, so this goal takes charge of it.
        LivingEntity current = cyberman.getTarget();
        if (current != null && current.isAlive()) {
            targetMob = shouldSwitchToPlayer(current) ? seenBySquadmate() : current;
            return true;
        }
        long now = cyberman.level().getGameTime();
        if (now < nextLook) {
            return false;
        }
        nextLook = now + LOOK_INTERVAL;
        targetMob = seenBySquadmate();
        return targetMob != null;
    }

    @Override
    public void start() {
        super.start();
        cyberman.setTarget(targetMob);
        lastSeen = cyberman.level().getGameTime();
    }

    @Override
    public boolean canContinueToUse() {
        LivingEntity target = cyberman.getTarget();
        if (target == null || !super.canContinueToUse() || shouldSwitchToPlayer(target)) {
            return false;
        }
        long now = cyberman.level().getGameTime();
        if (isSeen(target)) {
            lastSeen = now;
        }
        return now - lastSeen <= CyberPatrolLogic.ALERT_MEMORY_TICKS;
    }

    @Override
    protected double getFollowDistance() {
        return CyberPatrolLogic.ALERT_RADIUS;
    }

    /** Players come first: a squad hunting a Mondasian turns on a player as soon as one member sees them. */
    private boolean shouldSwitchToPlayer(LivingEntity current) {
        return !(current instanceof Player) && seenBySquadmate() instanceof Player;
    }

    private @Nullable LivingEntity seenBySquadmate() {
        LivingEntity seen = null;
        for (CyberMondanEntity mate : cyberman.squadmates()) {
            LivingEntity target = mate.getTarget();
            if (target != null && cyberman.canAttack(target)
                    && cyberman.closerThan(target, CyberPatrolLogic.ALERT_RADIUS)
                    && mate.getSensing().hasLineOfSight(target)) {
                if (target instanceof Player) {
                    return target;
                }
                seen = target;
            }
        }
        return seen;
    }

    private boolean isSeen(LivingEntity target) {
        return cyberman.getSensing().hasLineOfSight(target)
                || cyberman.squadmates().stream().anyMatch(
                        mate -> mate.getTarget() == target && mate.getSensing().hasLineOfSight(target));
    }
}
