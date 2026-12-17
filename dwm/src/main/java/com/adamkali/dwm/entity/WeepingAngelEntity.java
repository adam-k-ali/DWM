package com.adamkali.dwm.entity;

import com.adamkali.dwm.DWMReference;
import com.adamkali.dwm.entity.definition.EntityDefinitions;
import com.adamkali.dwm.sound.DWMSounds;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.entity.ai.control.JumpControl;
import net.minecraft.world.entity.ai.control.LookControl;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

/**
 * Stone statue that hunts players and freezes solid while anything is looking at it. Three stone looks
 * ({@link WeepingAngelVariant}) share one model; a synced {@code reach} value (0 = hands clasped, 1 = arms
 * out) drives its pose, see {@link WeepingAngelPose}. Who counts as an observer is decided by
 * {@link WeepingAngelObservation}. Attributes and AI come from {@code weeping_angel.json}.
 */
public class WeepingAngelEntity extends Monster {
    public static final Identifier ID = Identifier.fromNamespaceAndPath(DWMReference.MOD_ID, "weeping_angel");

    private static final EntityDataAccessor<Integer> DATA_VARIANT =
            SynchedEntityData.defineId(WeepingAngelEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> DATA_REACH =
            SynchedEntityData.defineId(WeepingAngelEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Boolean> DATA_FROZEN =
            SynchedEntityData.defineId(WeepingAngelEntity.class, EntityDataSerializers.BOOLEAN);

    /** Reach value from the previous tick, used by the client to interpolate the pose. */
    public float reachO;

    /** Ticks until the next touch is allowed; set after a displacement. */
    private int touchCooldown;

    public WeepingAngelEntity(EntityType<? extends WeepingAngelEntity> type, Level level) {
        super(type, level);
        this.xpReward = 10;
        this.lookControl = new AngelLookControl(this);
        this.moveControl = new AngelMoveControl(this);
        this.jumpControl = new AngelJumpControl(this);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return EntityDefinitions.createAttributes(ID);
    }

    @Override
    protected void registerGoals() {
        EntityDefinitions.registerGoals(this, this.goalSelector, this.targetSelector);
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        return new AngelNavigation(this, level);
    }

    @Override
    protected BodyRotationControl createBodyControl() {
        return new AngelBodyRotationControl(this);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_VARIANT, WeepingAngelVariant.LIMESTONE.ordinal());
        builder.define(DATA_REACH, 0.0F);
        builder.define(DATA_FROZEN, false);
    }

    public WeepingAngelVariant getVariant() {
        return WeepingAngelVariant.byOrdinal(this.entityData.get(DATA_VARIANT));
    }

    public void setVariant(WeepingAngelVariant variant) {
        this.entityData.set(DATA_VARIANT, variant.ordinal());
    }

    public float getReach() {
        return this.entityData.get(DATA_REACH);
    }

    /** Sets the pose directly (no interpolation); used when loading and by tests. */
    public void setReach(float reach) {
        float clamped = Math.max(0.0F, Math.min(1.0F, reach));
        this.reachO = clamped;
        this.entityData.set(DATA_REACH, clamped);
    }

    public float getReach(float partialTick) {
        return this.reachO + (getReach() - this.reachO) * partialTick;
    }

    /** Whether the statue is currently frozen because something is looking at it. */
    public boolean isFrozen() {
        return this.entityData.get(DATA_FROZEN);
    }

    /** Eyes are uncovered once the arms have come down far enough; only then can it watch other statues. */
    public boolean eyesUncovered() {
        return WeepingAngelPose.eyesUncovered(getReach());
    }

    /**
     * Whether any eligible observer within {@link WeepingAngelObservation#RANGE} is looking at this statue:
     * players, and other statues whose eyes are uncovered. Uses vanilla's gaze test (wide cone, sight through
     * glass, three heights on the body) and ignores light and the carved pumpkin.
     */
    public boolean isObserved(ServerLevel level) {
        double rangeSqr = WeepingAngelObservation.RANGE * WeepingAngelObservation.RANGE;
        for (ServerPlayer player : level.players()) {
            if (player.distanceToSqr(this) <= rangeSqr
                    && WeepingAngelObservation.isEligibleObserver(
                            WeepingAngelObservation.ObserverKind.PLAYER,
                            player.isSpectator(), player.isAlive(), false, false)
                    && isGazedAtBy(player)) {
                return true;
            }
        }
        for (WeepingAngelEntity other : level.getEntitiesOfClass(
                WeepingAngelEntity.class, this.getBoundingBox().inflate(WeepingAngelObservation.RANGE),
                candidate -> candidate != this)) {
            if (WeepingAngelObservation.isEligibleObserver(
                    WeepingAngelObservation.ObserverKind.ANGEL,
                    false, other.isAlive(), other.eyesUncovered(), false)
                    && isGazedAtBy(other)) {
                return true;
            }
        }
        return false;
    }

    private boolean isGazedAtBy(LivingEntity observer) {
        return this.isLookingAtMe(
                observer, WeepingAngelObservation.GAZE_CONE, false, true,
                this.getEyeY(), this.getY() + 0.5 * this.getScale(), (this.getEyeY() + this.getY()) / 2.0);
    }

    @Override
    public void tick() {
        this.reachO = getReach();
        if (this.level() instanceof ServerLevel serverLevel) {
            updateFrozen(serverLevel);
        }
        super.tick();
        if (this.touchCooldown > 0) {
            this.touchCooldown--;
        }
        if (!this.level().isClientSide()) {
            float next = WeepingAngelPose.step(getReach(), this.getTarget() != null, isFrozen());
            if (next != getReach()) {
                this.entityData.set(DATA_REACH, next);
            }
        }
    }

    private void updateFrozen(ServerLevel level) {
        boolean observed = isObserved(level);
        if (observed == isFrozen()) {
            return;
        }
        this.entityData.set(DATA_FROZEN, observed);
        if (observed) {
            this.getNavigation().stop();
            this.setJumping(false);
            this.setSpeed(0.0F);
            Vec3 motion = this.getDeltaMovement();
            this.setDeltaMovement(0.0, Math.min(0.0, motion.y), 0.0);
        } else {
            this.playSound(DWMSounds.WEEPING_ANGEL_MOVE, 1.0F, 1.0F);
        }
    }

    /**
     * A touch either hits hard ({@code attack_damage}) or, for players, displaces them far away (see
     * {@link WeepingAngelTouch} and {@link WeepingAngelDisplacement}). A frozen statue, or one still
     * recovering from a displacement, does nothing.
     */
    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target) {
        if (isFrozen() || this.touchCooldown > 0) {
            return false;
        }
        if (target instanceof ServerPlayer player) {
            if (WeepingAngelDisplacement.isPending(player)) {
                return false;
            }
            if (WeepingAngelTouch.roll(this.getRandom(), true) == WeepingAngelTouch.Outcome.DISPLACE) {
                WeepingAngelDisplacement.begin(level, player);
                this.touchCooldown = WeepingAngelTouch.COOLDOWN_TICKS;
                this.getNavigation().stop();
                return true;
            }
        }
        return super.doHurtTarget(level, target);
    }

    @Override
    public boolean isPushable() {
        return !isFrozen() && super.isPushable();
    }

    @Override
    public void push(Entity entity) {
        if (!isFrozen()) {
            super.push(entity);
        }
    }

    @Override
    public void knockback(double power, double xd, double zd, DamageSource source, float damage) {
        if (!isFrozen()) {
            super.knockback(power, xd, zd, source, damage);
        }
    }

    @Override
    public SpawnGroupData finalizeSpawn(
            ServerLevelAccessor level,
            DifficultyInstance difficulty,
            EntitySpawnReason reason,
            SpawnGroupData spawnData
    ) {
        this.setVariant(WeepingAngelVariant.getRandom(this.getRandom()));
        return super.finalizeSpawn(level, difficulty, reason, spawnData);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putString("Variant", getVariant().getSerializedName());
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        setVariant(WeepingAngelVariant.byId(
                input.getStringOr("Variant", WeepingAngelVariant.LIMESTONE.getSerializedName())));
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return DWMSounds.WEEPING_ANGEL_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return DWMSounds.WEEPING_ANGEL_DEATH;
    }

    /** Looking around is switched off while frozen. */
    private static final class AngelLookControl extends LookControl {
        private final WeepingAngelEntity angel;

        AngelLookControl(WeepingAngelEntity angel) {
            super(angel);
            this.angel = angel;
        }

        @Override
        public void tick() {
            if (!angel.isFrozen()) {
                super.tick();
            }
        }
    }

    /** Walking is switched off while frozen. */
    private static final class AngelMoveControl extends MoveControl<WeepingAngelEntity> {
        AngelMoveControl(WeepingAngelEntity angel) {
            super(angel);
        }

        @Override
        public void tick() {
            if (!this.mob.isFrozen()) {
                super.tick();
            }
        }
    }

    /** Jumping is switched off while frozen. */
    private static final class AngelJumpControl extends JumpControl {
        private final WeepingAngelEntity angel;

        AngelJumpControl(WeepingAngelEntity angel) {
            super(angel);
            this.angel = angel;
        }

        @Override
        public void tick() {
            if (angel.isFrozen()) {
                angel.setJumping(false);
            } else {
                super.tick();
            }
        }
    }

    /** The body no longer turns to follow the head while frozen. */
    private static final class AngelBodyRotationControl extends BodyRotationControl {
        private final WeepingAngelEntity angel;

        AngelBodyRotationControl(WeepingAngelEntity angel) {
            super(angel);
            this.angel = angel;
        }

        @Override
        public void clientTick() {
            if (!angel.isFrozen()) {
                super.clientTick();
            }
        }
    }

    /** Path following is paused while frozen, so a resumed statue carries on along its old path. */
    private static final class AngelNavigation extends GroundPathNavigation {
        private final WeepingAngelEntity angel;

        AngelNavigation(WeepingAngelEntity angel, Level level) {
            super(angel, level);
            this.angel = angel;
        }

        @Override
        public void tick() {
            if (!angel.isFrozen()) {
                super.tick();
            }
        }
    }
}
