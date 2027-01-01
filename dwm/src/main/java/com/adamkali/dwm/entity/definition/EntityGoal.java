package com.adamkali.dwm.entity.definition;

import com.adamkali.dwm.entity.CyberMondanEntity;
import com.adamkali.dwm.entity.DalekCourierGoal;
import com.adamkali.dwm.entity.DalekEntity;
import com.adamkali.dwm.entity.DalekFlightGoal;
import com.adamkali.dwm.entity.DalekHoldPostGoal;
import com.adamkali.dwm.entity.DalekPatrolGoal;
import com.adamkali.dwm.entity.DalekRaiseAlarmGoal;
import com.adamkali.dwm.entity.DalekTendStationGoal;
import com.adamkali.dwm.entity.DalekShareTargetGoal;
import com.adamkali.dwm.entity.GuardPostGoal;
import com.adamkali.dwm.entity.SquadAlertGoal;
import com.adamkali.dwm.entity.SquadFollowGoal;
import com.adamkali.dwm.entity.SquadMarchGoal;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowOwnerGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LeapAtTargetGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.OpenDoorGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RangedAttackGoal;
import net.minecraft.world.entity.ai.goal.SitWhenOrderedToGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomFlyingGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtTargetGoal;
import net.minecraft.world.entity.ai.goal.target.ResetUniversalAngerTargetGoal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerLevel;

import java.util.Optional;

/**
 * Tagged AI goal spec. Dispatch key is {@code type}.
 */
public sealed interface EntityGoal {
    Kind kind();

    Goal create(Mob mob);

    MapCodec<EntityGoal> MAP_CODEC = Kind.CODEC.dispatchMap("type", EntityGoal::kind, Kind::mapCodec);
    Codec<EntityGoal> CODEC = MAP_CODEC.codec();

    enum Selector {
        GOAL,
        TARGET
    }

    enum Kind implements StringRepresentable {
        FLOAT("minecraft:float", Selector.GOAL),
        PANIC("minecraft:panic", Selector.GOAL),
        WATER_AVOIDING_RANDOM_STROLL("minecraft:water_avoiding_random_stroll", Selector.GOAL),
        WATER_AVOIDING_RANDOM_FLYING("minecraft:water_avoiding_random_flying", Selector.GOAL),
        LOOK_AT("minecraft:look_at", Selector.GOAL),
        RANDOM_LOOK_AROUND("minecraft:random_look_around", Selector.GOAL),
        OPEN_DOOR("minecraft:open_door", Selector.GOAL),
        RANGED_ATTACK("minecraft:ranged_attack", Selector.GOAL),
        MELEE_ATTACK("minecraft:melee_attack", Selector.GOAL),
        LEAP_AT_TARGET("minecraft:leap_at_target", Selector.GOAL),
        BREED("minecraft:breed", Selector.GOAL),
        FOLLOW_OWNER("minecraft:follow_owner", Selector.GOAL),
        SIT_WHEN_ORDERED("minecraft:sit_when_ordered", Selector.GOAL),
        DALEK_FLIGHT("dwm:dalek_flight", Selector.GOAL),
        TAMABLE_PANIC("dwm:tamable_panic", Selector.GOAL),
        AVOID_ENTITY("dwm:avoid_entity", Selector.GOAL),
        HURT_BY_TARGET("minecraft:hurt_by_target", Selector.TARGET),
        NEAREST_ATTACKABLE_TARGET("minecraft:nearest_attackable_target", Selector.TARGET),
        OWNER_HURT_BY_TARGET("minecraft:owner_hurt_by_target", Selector.TARGET),
        OWNER_HURT_TARGET("minecraft:owner_hurt_target", Selector.TARGET),
        RESET_UNIVERSAL_ANGER("minecraft:reset_universal_anger", Selector.TARGET),
        DALEK_SHARE_TARGET("dwm:dalek_share_target", Selector.TARGET),
        DALEK_HOLD_POST("dwm:dalek_hold_post", Selector.GOAL),
        DALEK_PATROL("dwm:dalek_patrol", Selector.GOAL),
        DALEK_TEND_STATION("dwm:dalek_tend_station", Selector.GOAL),
        DALEK_COURIER("dwm:dalek_courier", Selector.GOAL),
        DALEK_RAISE_ALARM("dwm:dalek_raise_alarm", Selector.TARGET),
        GUARD_POST("dwm:guard_post", Selector.GOAL),
        SQUAD_MARCH("dwm:squad_march", Selector.GOAL),
        SQUAD_FOLLOW("dwm:squad_follow", Selector.GOAL),
        SQUAD_ALERT("dwm:squad_alert", Selector.TARGET);

        public static final StringRepresentable.EnumCodec<Kind> CODEC = StringRepresentable.fromEnum(Kind::values);

        private final String serializedName;
        private final Selector selector;

        Kind(String serializedName, Selector selector) {
            this.serializedName = serializedName;
            this.selector = selector;
        }

        @Override
        public String getSerializedName() {
            return serializedName;
        }

        public Selector selector() {
            return selector;
        }

        MapCodec<? extends EntityGoal> mapCodec() {
            return switch (this) {
                case FLOAT -> FloatOnWater.MAP_CODEC;
                case PANIC -> Panic.MAP_CODEC;
                case WATER_AVOIDING_RANDOM_STROLL -> WaterAvoidingRandomStroll.MAP_CODEC;
                case WATER_AVOIDING_RANDOM_FLYING -> WaterAvoidingRandomFlying.MAP_CODEC;
                case LOOK_AT -> LookAt.MAP_CODEC;
                case RANDOM_LOOK_AROUND -> RandomLookAround.MAP_CODEC;
                case OPEN_DOOR -> OpenDoor.MAP_CODEC;
                case RANGED_ATTACK -> RangedAttack.MAP_CODEC;
                case MELEE_ATTACK -> MeleeAttack.MAP_CODEC;
                case LEAP_AT_TARGET -> LeapAtTarget.MAP_CODEC;
                case BREED -> Breed.MAP_CODEC;
                case FOLLOW_OWNER -> FollowOwner.MAP_CODEC;
                case SIT_WHEN_ORDERED -> SitWhenOrdered.MAP_CODEC;
                case DALEK_FLIGHT -> DalekFlight.MAP_CODEC;
                case TAMABLE_PANIC -> TamablePanic.MAP_CODEC;
                case AVOID_ENTITY -> AvoidEntity.MAP_CODEC;
                case HURT_BY_TARGET -> HurtByTarget.MAP_CODEC;
                case NEAREST_ATTACKABLE_TARGET -> NearestAttackableTarget.MAP_CODEC;
                case OWNER_HURT_BY_TARGET -> OwnerHurtByTarget.MAP_CODEC;
                case OWNER_HURT_TARGET -> OwnerHurtTarget.MAP_CODEC;
                case RESET_UNIVERSAL_ANGER -> ResetUniversalAnger.MAP_CODEC;
                case DALEK_SHARE_TARGET -> DalekShareTarget.MAP_CODEC;
            case DALEK_HOLD_POST -> DalekHoldPost.MAP_CODEC;
            case DALEK_PATROL -> DalekPatrol.MAP_CODEC;
            case DALEK_TEND_STATION -> DalekTendStation.MAP_CODEC;
            case DALEK_COURIER -> DalekCourier.MAP_CODEC;
            case DALEK_RAISE_ALARM -> DalekRaiseAlarm.MAP_CODEC;
                case GUARD_POST -> GuardPost.MAP_CODEC;
                case SQUAD_MARCH -> SquadMarch.MAP_CODEC;
                case SQUAD_FOLLOW -> SquadFollow.MAP_CODEC;
                case SQUAD_ALERT -> SquadAlert.MAP_CODEC;
            };
        }
    }

    record FloatOnWater() implements EntityGoal {
        static final FloatOnWater INSTANCE = new FloatOnWater();
        static final MapCodec<FloatOnWater> MAP_CODEC = MapCodec.unit(INSTANCE);

        @Override
        public Kind kind() {
            return Kind.FLOAT;
        }

        @Override
        public Goal create(Mob mob) {
            return new FloatGoal(mob);
        }
    }

    record Panic(double speed) implements EntityGoal {
        static final MapCodec<Panic> MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                Codec.DOUBLE.fieldOf("speed").forGetter(Panic::speed)
        ).apply(instance, Panic::new));

        @Override
        public Kind kind() {
            return Kind.PANIC;
        }

        @Override
        public Goal create(Mob mob) {
            return new PanicGoal(require(mob, PathfinderMob.class, kind()), speed);
        }
    }

    record WaterAvoidingRandomStroll(double speed) implements EntityGoal {
        static final MapCodec<WaterAvoidingRandomStroll> MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                Codec.DOUBLE.fieldOf("speed").forGetter(WaterAvoidingRandomStroll::speed)
        ).apply(instance, WaterAvoidingRandomStroll::new));

        @Override
        public Kind kind() {
            return Kind.WATER_AVOIDING_RANDOM_STROLL;
        }

        @Override
        public Goal create(Mob mob) {
            return new WaterAvoidingRandomStrollGoal(require(mob, PathfinderMob.class, kind()), speed);
        }
    }

    record WaterAvoidingRandomFlying(double speed) implements EntityGoal {
        static final MapCodec<WaterAvoidingRandomFlying> MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                Codec.DOUBLE.fieldOf("speed").forGetter(WaterAvoidingRandomFlying::speed)
        ).apply(instance, WaterAvoidingRandomFlying::new));

        @Override
        public Kind kind() {
            return Kind.WATER_AVOIDING_RANDOM_FLYING;
        }

        @Override
        public Goal create(Mob mob) {
            return new WaterAvoidingRandomFlyingGoal(require(mob, PathfinderMob.class, kind()), speed);
        }
    }

    record LookAt(Identifier target, float lookDistance) implements EntityGoal {
        static final MapCodec<LookAt> MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                Identifier.CODEC.fieldOf("target").forGetter(LookAt::target),
                Codec.FLOAT.fieldOf("look_distance").forGetter(LookAt::lookDistance)
        ).apply(instance, LookAt::new));

        @Override
        public Kind kind() {
            return Kind.LOOK_AT;
        }

        @Override
        public Goal create(Mob mob) {
            TargetSpec spec = resolveTarget(target);
            return new TypedLookAtGoal(mob, spec, lookDistance);
        }
    }

    record RandomLookAround() implements EntityGoal {
        static final RandomLookAround INSTANCE = new RandomLookAround();
        static final MapCodec<RandomLookAround> MAP_CODEC = MapCodec.unit(INSTANCE);

        @Override
        public Kind kind() {
            return Kind.RANDOM_LOOK_AROUND;
        }

        @Override
        public Goal create(Mob mob) {
            return new RandomLookAroundGoal(mob);
        }
    }

    record OpenDoor(boolean closeDoor) implements EntityGoal {
        static final MapCodec<OpenDoor> MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                Codec.BOOL.fieldOf("close_door").forGetter(OpenDoor::closeDoor)
        ).apply(instance, OpenDoor::new));

        @Override
        public Kind kind() {
            return Kind.OPEN_DOOR;
        }

        @Override
        public Goal create(Mob mob) {
            return new OpenDoorGoal(mob, closeDoor);
        }
    }

    record RangedAttack(double speed, int interval, float attackRange) implements EntityGoal {
        static final MapCodec<RangedAttack> MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                Codec.DOUBLE.fieldOf("speed").forGetter(RangedAttack::speed),
                Codec.INT.fieldOf("interval").forGetter(RangedAttack::interval),
                Codec.FLOAT.fieldOf("attack_range").forGetter(RangedAttack::attackRange)
        ).apply(instance, RangedAttack::new));

        @Override
        public Kind kind() {
            return Kind.RANGED_ATTACK;
        }

        @Override
        public Goal create(Mob mob) {
            RangedAttackMob ranged = require(mob, RangedAttackMob.class, kind());
            return new RangedAttackGoal(ranged, speed, interval, attackRange);
        }
    }

    record MeleeAttack(double speed, boolean followingIfNotSeen) implements EntityGoal {
        static final MapCodec<MeleeAttack> MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                Codec.DOUBLE.fieldOf("speed").forGetter(MeleeAttack::speed),
                Codec.BOOL.fieldOf("following_if_not_seen").forGetter(MeleeAttack::followingIfNotSeen)
        ).apply(instance, MeleeAttack::new));

        @Override
        public Kind kind() {
            return Kind.MELEE_ATTACK;
        }

        @Override
        public Goal create(Mob mob) {
            return new MeleeAttackGoal(require(mob, PathfinderMob.class, kind()), speed, followingIfNotSeen);
        }
    }

    record LeapAtTarget(float ydelta) implements EntityGoal {
        static final MapCodec<LeapAtTarget> MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                Codec.FLOAT.fieldOf("ydelta").forGetter(LeapAtTarget::ydelta)
        ).apply(instance, LeapAtTarget::new));

        @Override
        public Kind kind() {
            return Kind.LEAP_AT_TARGET;
        }

        @Override
        public Goal create(Mob mob) {
            return new LeapAtTargetGoal(mob, ydelta);
        }
    }

    record Breed(double speed) implements EntityGoal {
        static final MapCodec<Breed> MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                Codec.DOUBLE.fieldOf("speed").forGetter(Breed::speed)
        ).apply(instance, Breed::new));

        @Override
        public Kind kind() {
            return Kind.BREED;
        }

        @Override
        public Goal create(Mob mob) {
            return new BreedGoal(require(mob, Animal.class, kind()), speed);
        }
    }

    record FollowOwner(double speed, float startDistance, float stopDistance) implements EntityGoal {
        static final MapCodec<FollowOwner> MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                Codec.DOUBLE.fieldOf("speed").forGetter(FollowOwner::speed),
                Codec.FLOAT.fieldOf("start_distance").forGetter(FollowOwner::startDistance),
                Codec.FLOAT.fieldOf("stop_distance").forGetter(FollowOwner::stopDistance)
        ).apply(instance, FollowOwner::new));

        @Override
        public Kind kind() {
            return Kind.FOLLOW_OWNER;
        }

        @Override
        public Goal create(Mob mob) {
            return new FollowOwnerGoal(require(mob, TamableAnimal.class, kind()), speed, startDistance, stopDistance);
        }
    }

    record SitWhenOrdered() implements EntityGoal {
        static final SitWhenOrdered INSTANCE = new SitWhenOrdered();
        static final MapCodec<SitWhenOrdered> MAP_CODEC = MapCodec.unit(INSTANCE);

        @Override
        public Kind kind() {
            return Kind.SIT_WHEN_ORDERED;
        }

        @Override
        public Goal create(Mob mob) {
            return new SitWhenOrderedToGoal(require(mob, TamableAnimal.class, kind()));
        }
    }

    record DalekFlight(double flyYDelta, double minDistanceForMissingPath) implements EntityGoal {
        static final MapCodec<DalekFlight> MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                Codec.DOUBLE.fieldOf("fly_y_delta").forGetter(DalekFlight::flyYDelta),
                Codec.DOUBLE.fieldOf("min_distance_for_missing_path").forGetter(DalekFlight::minDistanceForMissingPath)
        ).apply(instance, DalekFlight::new));

        @Override
        public Kind kind() {
            return Kind.DALEK_FLIGHT;
        }

        @Override
        public Goal create(Mob mob) {
            return new DalekFlightGoal(require(mob, DalekEntity.class, kind()), flyYDelta, minDistanceForMissingPath);
        }
    }

    record TamablePanic(double speed, Identifier damageTypes) implements EntityGoal {
        static final MapCodec<TamablePanic> MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                Codec.DOUBLE.fieldOf("speed").forGetter(TamablePanic::speed),
                Identifier.CODEC.fieldOf("damage_types").forGetter(TamablePanic::damageTypes)
        ).apply(instance, TamablePanic::new));

        @Override
        public Kind kind() {
            return Kind.TAMABLE_PANIC;
        }

        @Override
        public Goal create(Mob mob) {
            TamableAnimal tamable = require(mob, TamableAnimal.class, kind());
            TagKey<DamageType> tag = TagKey.create(Registries.DAMAGE_TYPE, damageTypes);
            return tamable.new TamableAnimalPanicGoal(speed, tag);
        }
    }

    /**
     * Flee from living entities whose type is in an entity-type tag (JSON {@code "#namespace:path"}).
     * Wraps vanilla {@link AvoidEntityGoal}.
     */
    record AvoidEntity(TagKey<EntityType<?>> entities, float maxDistance, double walkSpeed, double sprintSpeed)
            implements EntityGoal {
        static final MapCodec<AvoidEntity> MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                TagKey.hashedCodec(Registries.ENTITY_TYPE).fieldOf("entities").forGetter(AvoidEntity::entities),
                Codec.FLOAT.fieldOf("max_distance").forGetter(AvoidEntity::maxDistance),
                Codec.DOUBLE.fieldOf("walk_speed").forGetter(AvoidEntity::walkSpeed),
                Codec.DOUBLE.fieldOf("sprint_speed").forGetter(AvoidEntity::sprintSpeed)
        ).apply(instance, AvoidEntity::new));

        @Override
        public Kind kind() {
            return Kind.AVOID_ENTITY;
        }

        @Override
        public Goal create(Mob mob) {
            TagKey<EntityType<?>> tag = entities;
            return new AvoidEntityGoal<>(
                    require(mob, PathfinderMob.class, kind()),
                    LivingEntity.class,
                    entity -> entity.getType().builtInRegistryHolder().is(tag),
                    maxDistance,
                    walkSpeed,
                    sprintSpeed,
                    EntitySelector.NO_CREATIVE_OR_SPECTATOR
            );
        }
    }

    record HurtByTarget(boolean alertOthers) implements EntityGoal {
        static final MapCodec<HurtByTarget> MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                Codec.BOOL.optionalFieldOf("alert_others", false).forGetter(HurtByTarget::alertOthers)
        ).apply(instance, HurtByTarget::new));

        @Override
        public Kind kind() {
            return Kind.HURT_BY_TARGET;
        }

        @Override
        public Goal create(Mob mob) {
            HurtByTargetGoal goal = new HurtByTargetGoal(require(mob, PathfinderMob.class, kind()));
            if (alertOthers) {
                goal.setAlertOthers();
            }
            return goal;
        }
    }

    record NearestAttackableTarget(
            Identifier target,
            boolean mustSee,
            Optional<Boolean> mustReach,
            Optional<Integer> interval,
            Optional<TargetFilter> filter
    ) implements EntityGoal {
        static final MapCodec<NearestAttackableTarget> MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                Identifier.CODEC.fieldOf("target").forGetter(NearestAttackableTarget::target),
                Codec.BOOL.fieldOf("must_see").forGetter(NearestAttackableTarget::mustSee),
                Codec.BOOL.optionalFieldOf("must_reach").forGetter(NearestAttackableTarget::mustReach),
                Codec.INT.optionalFieldOf("interval").forGetter(NearestAttackableTarget::interval),
                TargetFilter.CODEC.optionalFieldOf("filter").forGetter(NearestAttackableTarget::filter)
        ).apply(instance, NearestAttackableTarget::new));

        @Override
        public Kind kind() {
            return Kind.NEAREST_ATTACKABLE_TARGET;
        }

        @Override
        public Goal create(Mob mob) {
            TargetSpec spec = resolveTarget(target);
            TargetingConditions.Selector typeSelector = spec.typeSelector();
            if (mustReach.isEmpty() && interval.isEmpty() && filter.isEmpty() && typeSelector == null) {
                return new NearestAttackableTargetGoal<>(mob, spec.searchClass(), mustSee);
            }
            TargetingConditions.Selector filterSelector = filter.map(value -> value.selector(mob)).orElse(null);
            return new NearestAttackableTargetGoal<>(
                    mob,
                    spec.searchClass(),
                    interval.orElse(10),
                    mustSee,
                    mustReach.orElse(false),
                    and(typeSelector, filterSelector)
            );
        }
    }

    record OwnerHurtByTarget() implements EntityGoal {
        static final OwnerHurtByTarget INSTANCE = new OwnerHurtByTarget();
        static final MapCodec<OwnerHurtByTarget> MAP_CODEC = MapCodec.unit(INSTANCE);

        @Override
        public Kind kind() {
            return Kind.OWNER_HURT_BY_TARGET;
        }

        @Override
        public Goal create(Mob mob) {
            return new OwnerHurtByTargetGoal(require(mob, TamableAnimal.class, kind()));
        }
    }

    record OwnerHurtTarget() implements EntityGoal {
        static final OwnerHurtTarget INSTANCE = new OwnerHurtTarget();
        static final MapCodec<OwnerHurtTarget> MAP_CODEC = MapCodec.unit(INSTANCE);

        @Override
        public Kind kind() {
            return Kind.OWNER_HURT_TARGET;
        }

        @Override
        public Goal create(Mob mob) {
            return new OwnerHurtTargetGoal(require(mob, TamableAnimal.class, kind()));
        }
    }

    record ResetUniversalAnger(boolean alertOthers) implements EntityGoal {
        static final MapCodec<ResetUniversalAnger> MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                Codec.BOOL.fieldOf("alert_others").forGetter(ResetUniversalAnger::alertOthers)
        ).apply(instance, ResetUniversalAnger::new));

        @Override
        public Kind kind() {
            return Kind.RESET_UNIVERSAL_ANGER;
        }

        @Override
        public Goal create(Mob mob) {
            if (!(mob instanceof NeutralMob)) {
                throw new IllegalStateException(kind().getSerializedName() + " requires NeutralMob, got "
                        + mob.getClass().getSimpleName());
            }
            return resetAnger(mob, alertOthers);
        }

        private static <T extends Mob & NeutralMob> Goal resetAnger(Mob mob, boolean alertOthers) {
            @SuppressWarnings("unchecked")
            T typed = (T) mob;
            return new ResetUniversalAngerTargetGoal<>(typed, alertOthers);
        }
    }

    record DalekShareTarget() implements EntityGoal {
        static final DalekShareTarget INSTANCE = new DalekShareTarget();
        static final MapCodec<DalekShareTarget> MAP_CODEC = MapCodec.unit(INSTANCE);

        @Override
        public Kind kind() {
            return Kind.DALEK_SHARE_TARGET;
        }

        @Override
        public Goal create(Mob mob) {
            return new DalekShareTargetGoal(require(mob, DalekEntity.class, kind()));
        }
    }


    record DalekHoldPost(double speed) implements EntityGoal {
        static final MapCodec<DalekHoldPost> MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                Codec.DOUBLE.fieldOf("speed").forGetter(DalekHoldPost::speed)
        ).apply(instance, DalekHoldPost::new));

        @Override
        public Kind kind() {
            return Kind.DALEK_HOLD_POST;
        }

        @Override
        public Goal create(Mob mob) {
            return new DalekHoldPostGoal(require(mob, DalekEntity.class, kind()), speed);
        }
    }

    record DalekPatrol(double speed, int pauseMinTicks, int pauseMaxTicks) implements EntityGoal {
        static final MapCodec<DalekPatrol> MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                Codec.DOUBLE.fieldOf("speed").forGetter(DalekPatrol::speed),
                Codec.INT.fieldOf("pause_min_ticks").forGetter(DalekPatrol::pauseMinTicks),
                Codec.INT.fieldOf("pause_max_ticks").forGetter(DalekPatrol::pauseMaxTicks)
        ).apply(instance, DalekPatrol::new));

        @Override
        public Kind kind() {
            return Kind.DALEK_PATROL;
        }

        @Override
        public Goal create(Mob mob) {
            return new DalekPatrolGoal(require(mob, DalekEntity.class, kind()), speed, pauseMinTicks, pauseMaxTicks);
        }
    }

    record DalekTendStation(double speed, int pauseMinTicks, int pauseMaxTicks) implements EntityGoal {
        static final MapCodec<DalekTendStation> MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                Codec.DOUBLE.fieldOf("speed").forGetter(DalekTendStation::speed),
                Codec.INT.fieldOf("pause_min_ticks").forGetter(DalekTendStation::pauseMinTicks),
                Codec.INT.fieldOf("pause_max_ticks").forGetter(DalekTendStation::pauseMaxTicks)
        ).apply(instance, DalekTendStation::new));

        @Override
        public Kind kind() {
            return Kind.DALEK_TEND_STATION;
        }

        @Override
        public Goal create(Mob mob) {
            return new DalekTendStationGoal(require(mob, DalekEntity.class, kind()), speed, pauseMinTicks, pauseMaxTicks);
        }
    }

    record DalekCourier(double speed, int pauseMinTicks, int pauseMaxTicks) implements EntityGoal {
        static final MapCodec<DalekCourier> MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                Codec.DOUBLE.fieldOf("speed").forGetter(DalekCourier::speed),
                Codec.INT.fieldOf("pause_min_ticks").forGetter(DalekCourier::pauseMinTicks),
                Codec.INT.fieldOf("pause_max_ticks").forGetter(DalekCourier::pauseMaxTicks)
        ).apply(instance, DalekCourier::new));

        @Override
        public Kind kind() {
            return Kind.DALEK_COURIER;
        }

        @Override
        public Goal create(Mob mob) {
            return new DalekCourierGoal(require(mob, DalekEntity.class, kind()), speed, pauseMinTicks, pauseMaxTicks);
        }
    }

    record DalekRaiseAlarm(double radius, double lookoutRadius) implements EntityGoal {
        static final MapCodec<DalekRaiseAlarm> MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                Codec.DOUBLE.fieldOf("radius").forGetter(DalekRaiseAlarm::radius),
                Codec.DOUBLE.fieldOf("lookout_radius").forGetter(DalekRaiseAlarm::lookoutRadius)
        ).apply(instance, DalekRaiseAlarm::new));

        @Override
        public Kind kind() {
            return Kind.DALEK_RAISE_ALARM;
        }

        @Override
        public Goal create(Mob mob) {
            return new DalekRaiseAlarmGoal(require(mob, DalekEntity.class, kind()), radius, lookoutRadius);
        }
    }

    record GuardPost(double speed) implements EntityGoal {
        static final MapCodec<GuardPost> MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                Codec.DOUBLE.fieldOf("speed").forGetter(GuardPost::speed)
        ).apply(instance, GuardPost::new));

        @Override
        public Kind kind() {
            return Kind.GUARD_POST;
        }

        @Override
        public Goal create(Mob mob) {
            return new GuardPostGoal(require(mob, CyberMondanEntity.class, kind()), speed);
        }
    }

    record SquadMarch(double speed) implements EntityGoal {
        static final MapCodec<SquadMarch> MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                Codec.DOUBLE.fieldOf("speed").forGetter(SquadMarch::speed)
        ).apply(instance, SquadMarch::new));

        @Override
        public Kind kind() {
            return Kind.SQUAD_MARCH;
        }

        @Override
        public Goal create(Mob mob) {
            return new SquadMarchGoal(require(mob, CyberMondanEntity.class, kind()), speed);
        }
    }

    record SquadFollow(double speed, double catchUpSpeed) implements EntityGoal {
        static final MapCodec<SquadFollow> MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                Codec.DOUBLE.fieldOf("speed").forGetter(SquadFollow::speed),
                Codec.DOUBLE.fieldOf("catch_up_speed").forGetter(SquadFollow::catchUpSpeed)
        ).apply(instance, SquadFollow::new));

        @Override
        public Kind kind() {
            return Kind.SQUAD_FOLLOW;
        }

        @Override
        public Goal create(Mob mob) {
            return new SquadFollowGoal(require(mob, CyberMondanEntity.class, kind()), speed, catchUpSpeed);
        }
    }

    record SquadAlert() implements EntityGoal {
        static final SquadAlert INSTANCE = new SquadAlert();
        static final MapCodec<SquadAlert> MAP_CODEC = MapCodec.unit(INSTANCE);

        @Override
        public Kind kind() {
            return Kind.SQUAD_ALERT;
        }

        @Override
        public Goal create(Mob mob) {
            return new SquadAlertGoal(require(mob, CyberMondanEntity.class, kind()));
        }
    }

    private static <T> T require(Mob mob, Class<T> type, Kind kind) {
        if (!type.isInstance(mob)) {
            throw new IllegalStateException(kind.getSerializedName() + " requires " + type.getSimpleName()
                    + ", got " + mob.getClass().getSimpleName());
        }
        return type.cast(mob);
    }

    /**
     * How a look/target goal finds entities of a datapack-named type. Minecraft 26.2
     * {@code EntityType.getBaseClass()} always returns {@code Entity.class}, so non-player types are
     * searched as {@link LivingEntity} and narrowed by exact entity type.
     */
    record TargetSpec(Class<? extends LivingEntity> searchClass, TargetingConditions.Selector typeSelector) {
    }

    static TargetSpec resolveTarget(Identifier id) {
        if (id.equals(Identifier.withDefaultNamespace("player"))) {
            return new TargetSpec(Player.class, null);
        }
        EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.getOptional(id)
                .orElseThrow(() -> new IllegalArgumentException("Unknown look/target entity type: " + id));
        return new TargetSpec(LivingEntity.class, (LivingEntity entity, ServerLevel level) -> entity.getType() == type);
    }

    /** {@link LookAtPlayerGoal} narrowed to one entity type; {@code lookAtContext} is only reachable from a subclass. */
    final class TypedLookAtGoal extends LookAtPlayerGoal {
        TypedLookAtGoal(Mob mob, TargetSpec spec, float lookDistance) {
            super(mob, spec.searchClass(), lookDistance);
            if (spec.typeSelector() != null) {
                this.lookAtContext.selector(spec.typeSelector());
            }
        }
    }

    static TargetingConditions.Selector and(TargetingConditions.Selector first, TargetingConditions.Selector second) {
        if (first == null) {
            return second;
        }
        if (second == null) {
            return first;
        }
        return (entity, level) -> first.test(entity, level) && second.test(entity, level);
    }
}
