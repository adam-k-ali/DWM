package com.adamkali.dwm.entity;

import com.adamkali.dwm.DWMReference;
import com.adamkali.dwm.entity.definition.EntityDefinitions;
import com.adamkali.dwm.world.structure.GarrisonMob;
import com.adamkali.dwm.world.structure.GarrisonPost;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.UUID;

/**
 * CyberMondan: an original Mondasian Cyberman with a cloth-wrapped face, fabric suit, chest unit and
 * headlamp. Slow but relentless; it shrugs off knockback. Stats come from {@code cybermondan.json}.
 * <p>
 * Naturally spawned CyberMondans patrol in squads. Members know each other by a shared squad id and find each
 * other by looking around, so a squad survives saving, losing its leader and being split up.
 * <p>
 * The garrison of a structure is a squad too, so one sighting alerts all of it, but its members each keep a post of
 * their own instead of marching behind a leader.
 */
public class CyberMondanEntity extends CybermanEntity implements GarrisonMob {
    public static final Identifier ID = Identifier.fromNamespaceAndPath(DWMReference.MOD_ID, "cybermondan");

    private static final int ROLL_CALL_INTERVAL = 20;
    private static final int PLACE_TRIES = 8;
    private static final int PLACE_SPREAD = 3;

    private @Nullable UUID squad;
    private int squadSlot;
    private boolean squadLeader;
    /** Result of the last roll call; members that died or left since are filtered out on use. */
    private List<CyberMondanEntity> squadmates = List.of();
    private final MarchTrail marchTrail = new MarchTrail();
    private boolean stranded;
    private @Nullable BlockPos post;
    private float postYaw;

    /** Tells a squad member's own {@code finalizeSpawn} that it already belongs to a squad. */
    private record SquadGroupData() implements SpawnGroupData {
    }

    public CyberMondanEntity(EntityType<? extends CyberMondanEntity> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return EntityDefinitions.createAttributes(ID);
    }

    public @Nullable UUID getSquad() {
        return squad;
    }

    public boolean isSquadLeader() {
        return squad != null && squadLeader && post == null;
    }

    public void joinSquad(UUID squad, int slot, boolean leader) {
        this.squad = squad;
        this.squadSlot = slot;
        this.squadLeader = leader;
        this.squadmates = List.of();
    }

    @Override
    public void takePost(GarrisonPost post, Station station) {
        joinSquad(station.garrison(), station.index(), false);
        guard(station.pos(), station.yaw());
    }

    /** Makes this CyberMondan stand guard at {@code post}, and return there after every chase. */
    public void guard(BlockPos post, float yaw) {
        this.post = post.immutable();
        this.postYaw = yaw;
    }

    public @Nullable BlockPos getPost() {
        return post;
    }

    float postYaw() {
        return postYaw;
    }

    /** Living members of the same squad nearby, without this one. */
    public List<CyberMondanEntity> squadmates() {
        return squadmates.stream().filter(this::isSquadmate).toList();
    }

    /** The leader this member follows; null for the leader itself, for a guard and for a CyberMondan without a squad. */
    public @Nullable CyberMondanEntity squadLeader() {
        if (squadLeader || post != null) {
            return null;
        }
        return squadmates().stream().filter(CyberMondanEntity::isSquadLeader).findFirst().orElse(null);
    }

    double furthestSquadmate() {
        return squadmates().stream().mapToDouble(this::distanceTo).max().orElse(0.0);
    }

    int fileIndex() {
        return CyberPatrolLogic.fileIndex(member(), squadmates().stream().map(CyberMondanEntity::member).toList());
    }

    /** Set by the squad goals while this member can't walk where it needs to go, such as from a ledge. */
    void setStranded(boolean stranded) {
        this.stranded = stranded;
    }

    @Override
    public int getMaxFallDistance() {
        return stranded ? CyberPatrolLogic.STRANDED_FALL_DISTANCE : super.getMaxFallDistance();
    }

    MarchTrail marchTrail() {
        return marchTrail;
    }

    private CyberPatrolLogic.Member member() {
        return new CyberPatrolLogic.Member(squadSlot, squadLeader);
    }

    private boolean isSquadmate(CyberMondanEntity other) {
        return other != this && other.isAlive() && squad != null && squad.equals(other.squad)
                && other.level() == level();
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        if (post != null && getTarget() != null && CyberPatrolLogic.isTooFarFromPost(blockPosition(), post)) {
            setTarget(null);
        }
        if (squad != null && tickCount % ROLL_CALL_INTERVAL == 1) {
            squadmates = level.getEntitiesOfClass(CyberMondanEntity.class,
                    getBoundingBox().inflate(CyberPatrolLogic.SQUAD_RADIUS), this::isSquadmate);
            squadLeader = CyberPatrolLogic.shouldLead(
                    member(), squadmates.stream().map(CyberMondanEntity::member).toList());
        }
    }

    /**
     * The spawner places one CyberMondan and it brings the rest of its squad. Vanilla packs only use spots at one
     * height and lose members on uneven ground, which would leave squads of one or two.
     */
    @Override
    public @Nullable SpawnGroupData finalizeSpawn(
            ServerLevelAccessor level,
            DifficultyInstance difficulty,
            EntitySpawnReason reason,
            @Nullable SpawnGroupData groupData
    ) {
        SpawnGroupData result = super.finalizeSpawn(level, difficulty, reason, groupData);
        if (reason != EntitySpawnReason.NATURAL || groupData instanceof SquadGroupData) {
            return result;
        }
        SquadGroupData squadData = new SquadGroupData();
        UUID id = UUID.randomUUID();
        joinSquad(id, 0, true);
        int size = CyberPatrolLogic.squadSize(level.getRandom());
        for (int slot = 1; slot < size; slot++) {
            if (getType().create(level.getLevel(), EntitySpawnReason.NATURAL) instanceof CyberMondanEntity member) {
                BlockPos place = memberPlace(level);
                member.snapTo(place.getX() + 0.5, place.getY(), place.getZ() + 0.5, getYRot(), 0.0F);
                member.joinSquad(id, slot, false);
                member.finalizeSpawn(level, difficulty, reason, squadData);
                level.addFreshEntityWithPassengers(member);
            }
        }
        return squadData;
    }

    /** Free ground close by, or the leader's own spot, which the spawner has already checked. */
    private BlockPos memberPlace(ServerLevelAccessor level) {
        RandomSource random = level.getRandom();
        for (int attempt = 0; attempt < PLACE_TRIES; attempt++) {
            BlockPos column = blockPosition().offset(
                    random.nextInt(PLACE_SPREAD * 2 + 1) - PLACE_SPREAD, 0,
                    random.nextInt(PLACE_SPREAD * 2 + 1) - PLACE_SPREAD);
            if (!CyberPatrolLogic.isActiveAround(level.getLevel(), column)) {
                continue;
            }
            BlockPos ground = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, column);
            if (Math.abs(ground.getY() - getBlockY()) <= PLACE_SPREAD
                    && SpawnPlacements.isSpawnPositionOk(getType(), level, ground)
                    && level.noCollision(getType().getSpawnAABB(ground.getX() + 0.5, ground.getY(), ground.getZ() + 0.5))) {
                return ground;
            }
        }
        return blockPosition();
    }

    /** One spawn attempt makes one squad. */
    @Override
    public int getMaxSpawnClusterSize() {
        return 1;
    }

    @Override
    public boolean removeWhenFarAway(double distanceSquared) {
        return squad == null
                || distanceSquared > CyberPatrolLogic.DESPAWN_DISTANCE * CyberPatrolLogic.DESPAWN_DISTANCE;
    }

    /** Marching feet carry further than the CyberMondan can see. */
    @Override
    protected float stepVolume() {
        return CyberPatrolLogic.STEP_VOLUME;
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        if (squad != null) {
            output.store("Squad", UUIDUtil.CODEC, squad);
            output.putInt("SquadSlot", squadSlot);
            output.putBoolean("SquadLeader", squadLeader);
        }
        if (post != null) {
            output.store("Post", BlockPos.CODEC, post);
            output.putFloat("PostYaw", postYaw);
        }
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        squad = input.read("Squad", UUIDUtil.CODEC).orElse(null);
        squadSlot = input.getIntOr("SquadSlot", 0);
        squadLeader = input.getBooleanOr("SquadLeader", false);
        post = input.read("Post", BlockPos.CODEC).orElse(null);
        postYaw = input.getFloatOr("PostYaw", 0.0F);
    }
}
