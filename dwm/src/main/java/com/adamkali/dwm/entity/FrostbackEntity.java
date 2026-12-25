package com.adamkali.dwm.entity;

import com.adamkali.dwm.DWMReference;
import com.adamkali.dwm.block.DWMBlocks;
import com.adamkali.dwm.entity.definition.EntityDefinitions;
import com.adamkali.dwm.sound.DWMSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Woolly herd animal of the Mondas surface. It bolts from Cybermen as far off as they can see a player, so a
 * running herd gives a patrol away. Bred with frost lichen, which grows where the herds live.
 */
public class FrostbackEntity extends Animal {
    public static final Identifier ID = Identifier.fromNamespaceAndPath(DWMReference.MOD_ID, "frostback");

    /** Fits the calf mesh, which is larger than half an adult. */
    private static final EntityDimensions CALF_DIMENSIONS = EntityDimensions.scalable(0.7F, 1.0F).withEyeHeight(0.75F);

    public FrostbackEntity(EntityType<? extends FrostbackEntity> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return EntityDefinitions.createAttributes(ID);
    }

    @Override
    protected void registerGoals() {
        EntityDefinitions.registerGoals(this, this.goalSelector, this.targetSelector);
    }

    /** Vanilla animals prefer light and refuse to spawn where this is negative; Mondas is always dark. */
    @Override
    public float getWalkTargetValue(BlockPos pos, LevelReader level) {
        return 0.0F;
    }

    @Override
    public EntityDimensions getDefaultDimensions(Pose pose) {
        return this.isBaby() ? CALF_DIMENSIONS : super.getDefaultDimensions(pose);
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return stack.is(DWMBlocks.FROST_LICHEN.asItem());
    }

    @Override
    public FrostbackEntity getBreedOffspring(ServerLevel level, AgeableMob other) {
        return DWMEntityTypes.FROSTBACK.create(level, EntitySpawnReason.BREEDING);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return DWMSounds.FROSTBACK_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return DWMSounds.FROSTBACK_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return DWMSounds.FROSTBACK_DEATH;
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        this.playSound(DWMSounds.FROSTBACK_STEP, 0.15F, 1.0F);
    }
}
