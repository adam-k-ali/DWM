package com.adamkali.dwm.entity;

import com.adamkali.dwm.DWMReference;
import com.adamkali.dwm.entity.definition.EntityDefinitions;
import com.adamkali.dwm.sound.DWMSounds;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/**
 * Stone statue that hunts players. Three stone looks ({@link WeepingAngelVariant}) share one model; a synced
 * {@code reach} value (0 = hands clasped, 1 = arms out) drives its pose, see {@link WeepingAngelPose}.
 * Attributes and AI come from {@code weeping_angel.json}.
 */
public class WeepingAngelEntity extends Monster {
    public static final Identifier ID = Identifier.fromNamespaceAndPath(DWMReference.MOD_ID, "weeping_angel");

    private static final EntityDataAccessor<Integer> DATA_VARIANT =
            SynchedEntityData.defineId(WeepingAngelEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> DATA_REACH =
            SynchedEntityData.defineId(WeepingAngelEntity.class, EntityDataSerializers.FLOAT);

    /** Reach value from the previous tick, used by the client to interpolate the pose. */
    public float reachO;

    public WeepingAngelEntity(EntityType<? extends WeepingAngelEntity> type, Level level) {
        super(type, level);
        this.xpReward = 10;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return EntityDefinitions.createAttributes(ID);
    }

    @Override
    protected void registerGoals() {
        EntityDefinitions.registerGoals(this, this.goalSelector, this.targetSelector);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_VARIANT, WeepingAngelVariant.LIMESTONE.ordinal());
        builder.define(DATA_REACH, 0.0F);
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

    public float getReach(float partialTick) {
        return this.reachO + (getReach() - this.reachO) * partialTick;
    }

    @Override
    public void tick() {
        this.reachO = getReach();
        super.tick();
        if (!this.level().isClientSide()) {
            float next = WeepingAngelPose.step(getReach(), this.getTarget() != null, false);
            if (next != getReach()) {
                this.entityData.set(DATA_REACH, next);
            }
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
}
