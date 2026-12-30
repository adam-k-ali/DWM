package com.adamkali.dwm.tardis.logic;

import com.adamkali.dwm.block.DWMBlocks;
import com.adamkali.dwm.block.TardisBlock;
import com.adamkali.dwm.block.entities.TardisBlockEntity;
import com.adamkali.dwm.advancement.DWMCriteria;
import com.adamkali.dwm.sound.DWMSounds;
import com.adamkali.dwm.tardis.TardisExteriorFacing;
import com.adamkali.dwm.tardis.data.TardisDataLoader;
import com.adamkali.dwm.tardis.data.model.DestinationMode;
import com.adamkali.dwm.tardis.data.model.TardisCircuit;
import com.adamkali.dwm.tardis.data.model.TardisDataModel;
import com.adamkali.dwm.tardis.data.model.TardisExteriorLocation;
import com.adamkali.dwm.tardis.data.model.TardisTravelPhase;
import com.adamkali.dwm.tardis.data.model.TardisWaypoint;
import com.adamkali.dwm.tardis.interior.FirstDoctorConsoleRoomPlacer;
import com.adamkali.dwm.tardis.interior.TardisDimensions;
import com.adamkali.dwm.tardis.interior.TardisPlotAllocator;
import com.adamkali.dwm.tardis.soto.SotoExteriorIndex;
import com.adamkali.dwm.tardis.portal.PortalStreamSyncService;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Server-authoritative dematerialise → in-flight wait → lever-gated materialise loop for exterior shells.
 * Demat/mat phase lengths are code constants so loopable travel SFX can match gameplay duration.
 */
public final class TardisTravelService {
    /** Demat phase length (ticks). Loop SFX runs for this long. */
    public static final int DEMATERIALISING_DURATION_TICKS = 200;
    /** Elapsed ticks after demat start before exterior shell is removed. Must be &lt; duration. */
    public static final int DEMATERIALISING_SHELL_REMOVE_AT_TICK = 80;
    /** Mat phase length after shell placed (ticks). Loop SFX runs for this long. */
    public static final int MATERIALISING_DURATION_TICKS = 160;

    private static final Set<UUID> ACTIVE = ConcurrentHashMap.newKeySet();
    private static final ConcurrentHashMap<UUID, ShellSnapshot> FLIGHT_SHELLS = new ConcurrentHashMap<>();
    private static final Set<UUID> SHELL_REMOVED = ConcurrentHashMap.newKeySet();
    private static final Set<UUID> SUMMON_PENDING = ConcurrentHashMap.newKeySet();

    /**
     * Reason code for the most recent {@link #requestMaterialise} failure that left the TARDIS in flight.
     * Console/UI agents may map this to a player-facing overlay. Cleared on success or abort.
     */
    public static final String FAIL_PLAYER_OFFLINE = "player_offline";
    public static final String FAIL_INVALID_LANDING = "invalid_landing";
    public static final String FAIL_INSUFFICIENT_ARTRON = "insufficient_artron";

    private static @Nullable String lastMaterialiseFailureReason;
    private static @Nullable String lastTravelFailureReason;

    private TardisTravelService() {
    }

    public static @Nullable String peekLastMaterialiseFailureReason() {
        return lastMaterialiseFailureReason;
    }

    public static @Nullable String peekLastTravelFailureReason() {
        return lastTravelFailureReason;
    }

    /** Test/helper: clear the last materialise failure reason. */
    public static void clearLastMaterialiseFailureReason() {
        lastMaterialiseFailureReason = null;
        lastTravelFailureReason = null;
    }

    /** Test/helper: clear the last demat/summon travel failure reason. */
    public static void clearLastTravelFailureReason() {
        lastTravelFailureReason = null;
    }

    public static void initialize() {
        ServerTickEvents.END_SERVER_TICK.register(TardisTravelService::onEndTick);
    }

    /**
     * Begins travel for {@code tardisId} toward its selected destination (biome, waypoint, or player).
     *
     * @return {@link InteractionResult#SUCCESS} when travel started,
     * {@link InteractionResult#FAIL} when preconditions fail,
     * {@link InteractionResult#PASS} when already traveling
     */
    public static InteractionResult startTravel(UUID tardisId, MinecraftServer server) {
        return startTravel(tardisId, server, false);
    }

    /**
     * Begins travel for {@code tardisId} toward its selected destination (biome, waypoint, or player).
     *
     * @return {@link InteractionResult#SUCCESS} when travel started,
     * {@link InteractionResult#FAIL} when preconditions fail,
     * {@link InteractionResult#PASS} when already traveling
     */
    public static InteractionResult startTravel(UUID tardisId, MinecraftServer server, boolean instabuild) {
        if (tardisId == null) {
            return InteractionResult.FAIL;
        }
        TardisDataModel model = TardisDataLoader.get(tardisId);
        if (model == null) {
            return InteractionResult.FAIL;
        }
        if (model.getTravelPhase().isTraveling()) {
            return InteractionResult.PASS;
        }
        if (server == null) {
            return InteractionResult.FAIL;
        }
        if (!model.hasExteriorLocation || model.exteriorDimension == null) {
            return InteractionResult.FAIL;
        }
        if (!hasValidDestinationSelection(model)) {
            return InteractionResult.FAIL;
        }

        DestinationMode mode = model.getDestinationMode();
        String destinationDimension = null;
        String destinationBiome = null;
        UUID travelPlayerUuid = null;
        int destX = 0;
        int destY = 0;
        int destZ = 0;
        int destRotation = 0;

        switch (mode) {
            case WAYPOINT -> {
                TardisWaypoint waypoint = WaypointLogic.find(model, model.selectedWaypointId).orElse(null);
                if (waypoint == null || waypoint.dimension == null || waypoint.dimension.isBlank()) {
                    return InteractionResult.FAIL;
                }
                destinationDimension = waypoint.dimension;
                destX = waypoint.x;
                destY = waypoint.y;
                destZ = waypoint.z;
                destRotation = waypoint.rotation;
            }
            case FAST_RETURN -> {
                TardisExteriorLocation location = FastReturnLogic.selected(model).orElse(null);
                if (location == null || location.dimension == null || location.dimension.isBlank()) {
                    return InteractionResult.FAIL;
                }
                destinationDimension = location.dimension;
                destX = location.x;
                destY = location.y;
                destZ = location.z;
                destRotation = location.rotation;
            }
            case PLAYER -> {
                if (!PlayerLocatorLogic.isOnline(server, model.selectedPlayerUuid)) {
                    return InteractionResult.FAIL;
                }
                ServerPlayer target = PlayerLocatorLogic.resolve(server, model.selectedPlayerUuid).orElse(null);
                if (target == null) {
                    return InteractionResult.FAIL;
                }
                destinationDimension = target.level().dimension().identifier().toString();
                travelPlayerUuid = model.selectedPlayerUuid;
            }
            case BIOME -> {
                destinationDimension = TardisLogic.effectiveDestinationDimension(model);
                if (destinationDimension == null || destinationDimension.isBlank()) {
                    return InteractionResult.FAIL;
                }
                boolean requiresBiome = BiomeSelectorLogic.tagForDimension(destinationDimension).isPresent();
                if (requiresBiome) {
                    if (model.selectedBiome == null || model.selectedBiome.isBlank()) {
                        return InteractionResult.FAIL;
                    }
                    if (LandingSiteLogic.parseBiome(model.selectedBiome).isEmpty()) {
                        return InteractionResult.FAIL;
                    }
                }
                destinationBiome = model.selectedBiome;
            }
            case TELEPATHIC -> {
                if (!PlayerLocatorLogic.isOnline(server, model.selectedPlayerUuid)) {
                    return InteractionResult.FAIL;
                }
                ServerPlayer target = PlayerLocatorLogic.resolve(server, model.selectedPlayerUuid).orElse(null);
                if (target == null) {
                    return InteractionResult.FAIL;
                }
                TelepathicCircuitLogic.Destination home = TelepathicCircuitLogic.resolveFor(target);
                destinationDimension = home.dimensionId();
                destX = home.x();
                destY = home.y();
                destZ = home.z();
                destRotation = model.exteriorRotation;
                travelPlayerUuid = model.selectedPlayerUuid;
            }
        }

        if (destinationDimension == null || destinationDimension.isBlank() || level(server, destinationDimension) == null) {
            return InteractionResult.FAIL;
        }

        ServerLevel exteriorWorld = getExteriorWorld(server, model);
        if (exteriorWorld == null) {
            return InteractionResult.FAIL;
        }
        BlockPos exteriorPos = new BlockPos(model.exteriorX, model.exteriorY, model.exteriorZ);
        if (!(exteriorWorld.getBlockEntity(exteriorPos) instanceof TardisBlockEntity)) {
            return InteractionResult.FAIL;
        }

        if (!spendForDemat(model, destinationDimension, instabuild)) {
            return InteractionResult.FAIL;
        }

        model.travelDestinationMode = mode;
        model.travelDestinationDimension = destinationDimension;
        model.travelDestinationBiome = destinationBiome;
        model.travelDestinationX = destX;
        model.travelDestinationY = destY;
        model.travelDestinationZ = destZ;
        model.travelDestinationRotation = destRotation;
        model.travelTargetPlayerUuid = travelPlayerUuid;
        model.travelPhaseTicks = 0;
        model.setTravelPhase(TardisTravelPhase.DEMATERIALISING);
        lastMaterialiseFailureReason = null;
        lastTravelFailureReason = null;
        ACTIVE.add(tardisId);
        FirstDoctorConsoleSync.syncFromModel(server, tardisId);
        return InteractionResult.SUCCESS;
    }

    /**
     * Begins dematerialisation toward an exact summon landing, then auto-materialises
     * when the TARDIS reaches {@link TardisTravelPhase#IN_FLIGHT}.
     */
    public static InteractionResult startSummonTravel(
            UUID tardisId,
            MinecraftServer server,
            String destinationDimension,
            BlockPos landing,
            int facingRotation
    ) {
        return startSummonTravel(tardisId, server, destinationDimension, landing, facingRotation, false);
    }

    /**
     * Begins dematerialisation toward an exact summon landing, then auto-materialises
     * when the TARDIS reaches {@link TardisTravelPhase#IN_FLIGHT}.
     */
    public static InteractionResult startSummonTravel(
            UUID tardisId,
            MinecraftServer server,
            String destinationDimension,
            BlockPos landing,
            int facingRotation,
            boolean instabuild
    ) {
        if (tardisId == null || landing == null) {
            return InteractionResult.FAIL;
        }
        TardisDataModel model = TardisDataLoader.get(tardisId);
        if (model == null) {
            return InteractionResult.FAIL;
        }
        if (model.getTravelPhase().isTraveling()) {
            return InteractionResult.PASS;
        }
        if (server == null) {
            return InteractionResult.FAIL;
        }
        if (!model.hasExteriorLocation || model.exteriorDimension == null) {
            return InteractionResult.FAIL;
        }
        if (destinationDimension == null || destinationDimension.isBlank() || level(server, destinationDimension) == null) {
            return InteractionResult.FAIL;
        }

        ServerLevel exteriorWorld = getExteriorWorld(server, model);
        if (exteriorWorld == null) {
            return InteractionResult.FAIL;
        }
        BlockPos exteriorPos = new BlockPos(model.exteriorX, model.exteriorY, model.exteriorZ);
        if (!(exteriorWorld.getBlockEntity(exteriorPos) instanceof TardisBlockEntity)) {
            return InteractionResult.FAIL;
        }

        if (!spendForDemat(model, destinationDimension, instabuild)) {
            return InteractionResult.FAIL;
        }

        model.travelDestinationMode = DestinationMode.WAYPOINT;
        model.travelDestinationDimension = destinationDimension;
        model.travelDestinationBiome = null;
        model.travelDestinationX = landing.getX();
        model.travelDestinationY = landing.getY();
        model.travelDestinationZ = landing.getZ();
        model.travelDestinationRotation = facingRotation;
        model.travelTargetPlayerUuid = null;
        model.travelPhaseTicks = 0;
        model.setTravelPhase(TardisTravelPhase.DEMATERIALISING);
        lastMaterialiseFailureReason = null;
        lastTravelFailureReason = null;
        SUMMON_PENDING.add(tardisId);
        ACTIVE.add(tardisId);
        FirstDoctorConsoleSync.syncFromModel(server, tardisId);
        return InteractionResult.SUCCESS;
    }

    private static boolean spendForDemat(
            TardisDataModel model,
            String destinationDimension,
            boolean instabuild
    ) {
        lastTravelFailureReason = null;
        int cost = ArtronLogic.cost(model.exteriorDimension, destinationDimension);
        if (ArtronLogic.trySpend(model, cost, instabuild)) {
            return true;
        }
        lastTravelFailureReason = FAIL_INSUFFICIENT_ARTRON;
        return false;
    }

    /**
     * Begins materialisation while {@code tardisId} is {@link TardisTravelPhase#IN_FLIGHT}.
     *
     * @return {@link InteractionResult#SUCCESS} when materialisation started or was queued,
     * {@link InteractionResult#FAIL} when preconditions fail,
     * {@link InteractionResult#PASS} when not in a phase that accepts materialise
     */
    public static InteractionResult requestMaterialise(UUID tardisId, MinecraftServer server) {
        return requestMaterialise(tardisId, server, null);
    }

    /**
     * Like {@link #requestMaterialise(UUID, MinecraftServer)} and records {@code requesterUuid}
     * for a delayed overlay if landing resolve fails after the lever returns.
     */
    public static InteractionResult requestMaterialise(
            UUID tardisId,
            MinecraftServer server,
            @Nullable UUID requesterUuid
    ) {
        if (tardisId == null) {
            return InteractionResult.FAIL;
        }
        TardisDataModel model = TardisDataLoader.get(tardisId);
        if (model == null) {
            return InteractionResult.FAIL;
        }
        if (model.getTravelPhase() != TardisTravelPhase.IN_FLIGHT) {
            return InteractionResult.PASS;
        }
        if (server == null) {
            return InteractionResult.FAIL;
        }

        lastMaterialiseFailureReason = null;
        ShellSnapshot snapshot = FLIGHT_SHELLS.get(tardisId);
        if (snapshot == null) {
            abortToIdle(server, tardisId, model);
            return InteractionResult.FAIL;
        }

        if (LandingResolveService.isCommitted(tardisId) && LandingResolveService.isWaitingForLanding(tardisId)) {
            return InteractionResult.PASS;
        }

        InteractionResult immediate = tryImmediateMaterialise(tardisId, server, model, snapshot);
        if (immediate != null) {
            return immediate;
        }

        if (!LandingResolveService.commit(server, tardisId, requesterUuid)) {
            if (lastMaterialiseFailureReason == null) {
                lastMaterialiseFailureReason = FAIL_INVALID_LANDING;
            }
            return InteractionResult.FAIL;
        }
        return InteractionResult.SUCCESS;
    }

    /**
     * Places the in-flight shell at an exact landing (no scatter or coordinate locks).
     * Used by the Stattenheim remote and by summon auto-materialise.
     */
    public static InteractionResult materialiseAt(
            UUID tardisId,
            MinecraftServer server,
            ServerLevel destinationWorld,
            BlockPos landing,
            int facingRotation
    ) {
        if (tardisId == null || landing == null) {
            return InteractionResult.FAIL;
        }
        TardisDataModel model = TardisDataLoader.get(tardisId);
        if (model == null) {
            return InteractionResult.FAIL;
        }
        if (model.getTravelPhase() != TardisTravelPhase.IN_FLIGHT) {
            return InteractionResult.PASS;
        }
        if (server == null || destinationWorld == null) {
            return InteractionResult.FAIL;
        }

        lastMaterialiseFailureReason = null;
        ShellSnapshot snapshot = FLIGHT_SHELLS.get(tardisId);
        if (snapshot == null) {
            abortToIdle(server, tardisId, model);
            return InteractionResult.FAIL;
        }
        Direction doorFacing = TardisExteriorFacing.doorDirection(facingRotation);
        if (LandingSiteLogic.isRegionLoaded(
                destinationWorld, landing, LandingSiteLogic.NEARBY_TICKET_CHUNK_RADIUS)) {
            if (!LandingSiteLogic.isValidLanding(destinationWorld, landing, doorFacing)) {
                lastMaterialiseFailureReason = FAIL_INVALID_LANDING;
                return InteractionResult.FAIL;
            }
            LandingResolveService.cancel(tardisId);
            return completeMaterialise(tardisId, server, model, snapshot, destinationWorld, landing, facingRotation);
        }
        return LandingResolveService.commitExact(
                server, tardisId, destinationWorld, landing, facingRotation, null)
                ? InteractionResult.SUCCESS
                : InteractionResult.FAIL;
    }

    /**
     * Immediate place when destination chunks are already FULL. {@code null} means defer to
     * {@link LandingResolveService}.
     */
    private static @Nullable InteractionResult tryImmediateMaterialise(
            UUID tardisId,
            MinecraftServer server,
            TardisDataModel model,
            ShellSnapshot snapshot
    ) {
        DestinationMode mode = effectiveTravelMode(model);
        int facingRotation = flightFacingRotation(tardisId, model);
        Direction doorFacing = TardisExteriorFacing.doorDirection(facingRotation);
        boolean scatter = !StabiliserLogic.isEnabled(model);
        int radius = LandingSiteLogic.ticketChunkRadius(scatter);

        if (mode == DestinationMode.PLAYER) {
            Optional<ServerPlayer> target = PlayerLocatorLogic.resolve(server, model.travelTargetPlayerUuid);
            if (target.isEmpty()) {
                lastMaterialiseFailureReason = FAIL_PLAYER_OFFLINE;
                return InteractionResult.FAIL;
            }
            ServerLevel destinationWorld = (ServerLevel) target.get().level();
            BlockPos playerPos = target.get().blockPosition();
            if (!LandingSiteLogic.isRegionLoaded(destinationWorld, playerPos, radius)) {
                return null;
            }
            Optional<BlockPos> resolved = LandingSiteLogic.findLandingAtOrNearby(
                    destinationWorld, playerPos, doorFacing);
            return finishImmediate(
                    tardisId, server, model, snapshot, destinationWorld, resolved, facingRotation, doorFacing, true);
        }

        ServerLevel destinationWorld = getDestinationWorld(server, model);
        if (destinationWorld == null) {
            abortToIdle(server, tardisId, model);
            return InteractionResult.FAIL;
        }

        if (mode == DestinationMode.BIOME) {
            return null;
        }

        Optional<BlockPos> target = exactCoordTargetFromSnapshot(model);
        if (target.isEmpty()) {
            lastMaterialiseFailureReason = FAIL_INVALID_LANDING;
            return InteractionResult.FAIL;
        }
        if (!LandingSiteLogic.isRegionLoaded(destinationWorld, target.get(), radius)) {
            return null;
        }
        Optional<BlockPos> resolved = LandingSiteLogic.findLandingAtOrNearby(
                destinationWorld, target.get(), doorFacing);
        return finishImmediate(
                tardisId, server, model, snapshot, destinationWorld, resolved, facingRotation, doorFacing, true);
    }

    private static @Nullable InteractionResult finishImmediate(
            UUID tardisId,
            MinecraftServer server,
            TardisDataModel model,
            ShellSnapshot snapshot,
            ServerLevel destinationWorld,
            Optional<BlockPos> resolved,
            int facingRotation,
            Direction doorFacing,
            boolean failIfEmpty
    ) {
        if (resolved.isEmpty()) {
            if (failIfEmpty) {
                lastMaterialiseFailureReason = FAIL_INVALID_LANDING;
                return InteractionResult.FAIL;
            }
            return null;
        }
        Optional<BlockPos> finished = finishTravelLanding(destinationWorld, model, resolved.get(), doorFacing);
        if (finished.isEmpty()) {
            lastMaterialiseFailureReason = FAIL_INVALID_LANDING;
            return InteractionResult.FAIL;
        }
        LandingResolveService.cancel(tardisId);
        return completeMaterialise(
                tardisId, server, model, snapshot, destinationWorld, finished.get(), facingRotation);
    }

    static Optional<BlockPos> finishTravelLanding(
            ServerLevel world,
            TardisDataModel model,
            BlockPos resolved,
            Direction doorFacing
    ) {
        Optional<BlockPos> scattered = StabiliserLogic.applyScatter(
                world, resolved, doorFacing, model, world.getRandom());
        if (scattered.isEmpty()) {
            return Optional.empty();
        }
        BlockPos locked = CoordinateLockLogic.apply(scattered.get(), model);
        if (!LandingSiteLogic.isValidLanding(world, locked, doorFacing)) {
            return Optional.empty();
        }
        return Optional.of(locked);
    }

    static InteractionResult completeResolvedMaterialise(
            UUID tardisId,
            MinecraftServer server,
            ServerLevel destinationWorld,
            BlockPos landing,
            int facingRotation
    ) {
        TardisDataModel model = TardisDataLoader.get(tardisId);
        ShellSnapshot snapshot = FLIGHT_SHELLS.get(tardisId);
        if (model == null || snapshot == null) {
            if (model != null) {
                abortToIdle(server, tardisId, model);
            }
            return InteractionResult.FAIL;
        }
        return completeMaterialise(tardisId, server, model, snapshot, destinationWorld, landing, facingRotation);
    }

    static int flightFacingRotation(UUID tardisId, TardisDataModel model) {
        ShellSnapshot snapshot = FLIGHT_SHELLS.get(tardisId);
        int facingRotation = snapshot != null ? snapshot.facingRotation() : model.exteriorRotation;
        if (isExactCoordMode(effectiveTravelMode(model))) {
            facingRotation = model.travelDestinationRotation;
        }
        return facingRotation;
    }

    static void setLastMaterialiseFailureReason(@Nullable String reason) {
        lastMaterialiseFailureReason = reason;
    }

    private static InteractionResult completeMaterialise(
            UUID tardisId,
            MinecraftServer server,
            TardisDataModel model,
            ShellSnapshot snapshot,
            ServerLevel destinationWorld,
            BlockPos landing,
            int facingRotation
    ) {
        String originDimension = model.exteriorDimension;
        String destinationDimension = destinationWorld.dimension().identifier().toString();
        boolean summonPending = isSummonPending(tardisId);

        FastReturnLogic.pushDeparted(model);
        LandingResolveService.cancel(tardisId);
        placeShell(destinationWorld, landing, snapshot, facingRotation);
        if (destinationWorld.getBlockEntity(landing) instanceof TardisBlockEntity be) {
            be.setSyncedTravelPhase(TardisTravelPhase.MATERIALISING, destinationWorld.getGameTime());
        }
        model.setExteriorLocation(
                destinationDimension,
                landing.getX(),
                landing.getY(),
                landing.getZ(),
                facingRotation
        );
        FastReturnLogic.resetIndexAfterLanding(model);
        SotoExteriorIndex.register(tardisId, model);
        PortalStreamSyncService.setMetaChanged(tardisId);

        model.travelPhaseTicks = MATERIALISING_DURATION_TICKS;
        model.setChanged();
        model.setTravelPhase(TardisTravelPhase.MATERIALISING);
        FLIGHT_SHELLS.remove(tardisId);
        SHELL_REMOVED.remove(tardisId);
        SUMMON_PENDING.remove(tardisId);
        lastMaterialiseFailureReason = null;
        ACTIVE.add(tardisId);
        TardisTravelAudio.startMat(server, tardisId, destinationWorld, landing);

        triggerTravelAdvancements(server, model, originDimension, destinationDimension, summonPending);
        return InteractionResult.SUCCESS;
    }

    private static void triggerTravelAdvancements(
            MinecraftServer server,
            TardisDataModel model,
            String originDimension,
            String destinationDimension,
            boolean summonPending
    ) {
        if (model.ownerUuid == null) {
            return;
        }
        ServerPlayer owner = server.getPlayerList().getPlayer(model.ownerUuid);
        if (owner == null) {
            return;
        }
        if (FirstHourLogic.isSameWorldHop(originDimension, destinationDimension, summonPending)) {
            DWMCriteria.FIRST_HOP.trigger(owner);
        }
        if (FirstHourLogic.isOtherWorldHop(originDimension, destinationDimension, summonPending)) {
            DWMCriteria.FIRST_OTHER_WORLD.trigger(owner);
        }
        if (FirstHourLogic.isGallifreyLanding(destinationDimension, summonPending)) {
            DWMCriteria.FIRST_GALLIFREY.trigger(owner);
        }
    }

    public static boolean isTraveling(@Nullable UUID tardisId) {
        if (tardisId == null) {
            return false;
        }
        TardisDataModel model = TardisDataLoader.get(tardisId);
        return model != null && model.getTravelPhase().isTraveling();
    }

    /**
     * True while the exterior shell is out of the world: from its removal part-way through
     * dematerialisation until materialisation places it at the destination.
     */
    public static boolean isInVortex(@Nullable UUID tardisId, @Nullable TardisDataModel model) {
        if (tardisId == null || model == null) {
            return false;
        }
        return switch (model.getTravelPhase()) {
            case IN_FLIGHT -> true;
            // Not derived from travelPhaseTicks: those are still 0 before the first dematerialising tick.
            case DEMATERIALISING -> SHELL_REMOVED.contains(tardisId);
            case MATERIALISING, IDLE -> false;
        };
    }

    /**
     * Advances dematerialising countdown toward {@link TardisTravelPhase#IN_FLIGHT}.
     * Package-visible for unit tests without a full server tick loop.
     *
     * @return {@code true} if the model transitioned to {@link TardisTravelPhase#IN_FLIGHT}
     */
    static boolean advanceDematerialisingHold(TardisDataModel model) {
        if (model == null || model.getTravelPhase() != TardisTravelPhase.DEMATERIALISING) {
            return false;
        }
        if (model.travelPhaseTicks > 0) {
            model.travelPhaseTicks--;
            model.setChanged();
            if (model.travelPhaseTicks > 0) {
                return false;
            }
        }
        model.travelPhaseTicks = 0;
        model.setTravelPhase(TardisTravelPhase.IN_FLIGHT);
        return true;
    }

    /**
     * Advances materialising countdown toward {@link TardisTravelPhase#IDLE}.
     * Package-visible for unit tests.
     *
     * @return {@code true} if the model transitioned to {@link TardisTravelPhase#IDLE}
     */
    static boolean advanceMaterialisingHold(TardisDataModel model) {
        if (model == null || model.getTravelPhase() != TardisTravelPhase.MATERIALISING) {
            return false;
        }
        if (model.travelPhaseTicks > 0) {
            model.travelPhaseTicks--;
            model.setChanged();
            if (model.travelPhaseTicks > 0) {
                return false;
            }
        }
        model.clearTravelDestinationSnapshot();
        model.travelPhaseTicks = 0;
        model.setTravelPhase(TardisTravelPhase.IDLE);
        return true;
    }

    /** Whether demat countdown has reached the configured shell-removal elapsed tick. */
    static boolean shouldRemoveShell(TardisDataModel model) {
        if (model == null || model.getTravelPhase() != TardisTravelPhase.DEMATERIALISING) {
            return false;
        }
        int elapsed = DEMATERIALISING_DURATION_TICKS - model.travelPhaseTicks;
        return elapsed >= DEMATERIALISING_SHELL_REMOVE_AT_TICK;
    }

    private static void onEndTick(MinecraftServer server) {
        if (ACTIVE.isEmpty()) {
            return;
        }
        for (UUID tardisId : Set.copyOf(ACTIVE)) {
            tickOne(server, tardisId);
        }
    }

    private static void tickOne(MinecraftServer server, UUID tardisId) {
        TardisDataModel model = TardisDataLoader.get(tardisId);
        if (model == null) {
            ACTIVE.remove(tardisId);
            return;
        }

        switch (model.getTravelPhase()) {
            case DEMATERIALISING -> tickDematerialising(server, tardisId, model);
            case IN_FLIGHT -> LandingResolveService.tick(server, tardisId);
            case MATERIALISING -> tickMaterialising(server, tardisId, model);
            case IDLE -> ACTIVE.remove(tardisId);
        }
    }

    private static void tickDematerialising(MinecraftServer server, UUID tardisId, TardisDataModel model) {
        // Countdown window: shell may still be present until remove-at tick.
        if (FLIGHT_SHELLS.containsKey(tardisId)) {
            if (!SHELL_REMOVED.contains(tardisId) && shouldRemoveShell(model)) {
                removeExteriorShell(server, tardisId, model);
            }
            boolean enteredFlight = advanceDematerialisingHold(model);
            if (enteredFlight) {
                SHELL_REMOVED.remove(tardisId);
                PortalStreamSyncService.setMetaChanged(tardisId);
                if (consumeSummonPending(tardisId)) {
                    ServerLevel destinationWorld = getDestinationWorld(server, model);
                    BlockPos landing = new BlockPos(
                            model.travelDestinationX,
                            model.travelDestinationY,
                            model.travelDestinationZ
                    );
                    InteractionResult summoned = materialiseAt(
                            tardisId,
                            server,
                            destinationWorld,
                            landing,
                            model.travelDestinationRotation
                    );
                    if (summoned == InteractionResult.SUCCESS && !LandingResolveService.hasJob(tardisId)) {
                        return;
                    }
                } else {
                    LandingResolveService.prefetch(server, tardisId);
                }
                if (model.getTravelPhase() != TardisTravelPhase.IN_FLIGHT) {
                    return;
                }
                BlockPos exteriorPos = new BlockPos(model.exteriorX, model.exteriorY, model.exteriorZ);
                ServerLevel exteriorWorld = getExteriorWorld(server, model);
                TardisTravelAudio.startFlight(server, tardisId, exteriorWorld, exteriorPos);
            }
            return;
        }

        ServerLevel exteriorWorld = getExteriorWorld(server, model);
        if (exteriorWorld == null) {
            abortToIdle(server, tardisId, model);
            return;
        }

        BlockPos exteriorPos = new BlockPos(model.exteriorX, model.exteriorY, model.exteriorZ);
        if (!(exteriorWorld.getBlockEntity(exteriorPos) instanceof TardisBlockEntity be)) {
            abortToIdle(server, tardisId, model);
            return;
        }

        ShellSnapshot snapshot = ShellSnapshot.capture(be, exteriorWorld.getBlockState(exteriorPos));
        FLIGHT_SHELLS.put(tardisId, snapshot);
        SHELL_REMOVED.remove(tardisId);
        model.travelPhaseTicks = DEMATERIALISING_DURATION_TICKS;
        model.setChanged();
        be.setSyncedTravelPhase(TardisTravelPhase.DEMATERIALISING, exteriorWorld.getGameTime());
        TardisTravelAudio.startDemat(server, tardisId, exteriorWorld, exteriorPos);
    }

    private static void removeExteriorShell(MinecraftServer server, UUID tardisId, TardisDataModel model) {
        ServerLevel exteriorWorld = getExteriorWorld(server, model);
        if (exteriorWorld == null) {
            return;
        }
        BlockPos exteriorPos = new BlockPos(model.exteriorX, model.exteriorY, model.exteriorZ);
        if (exteriorWorld.getBlockEntity(exteriorPos) instanceof TardisBlockEntity) {
            exteriorWorld.setBlock(exteriorPos, Blocks.AIR.defaultBlockState(), 3);
        }
        SotoExteriorIndex.unregister(tardisId);
        PortalStreamSyncService.setMetaChanged(tardisId);
        SHELL_REMOVED.add(tardisId);
        model.setChanged();
    }

    private static void tickMaterialising(MinecraftServer server, UUID tardisId, TardisDataModel model) {
        TardisLogic.updateDoorState(tardisId, getExteriorWorld(server, model));
        PortalStreamSyncService.setMetaChanged(tardisId);
        boolean finished = advanceMaterialisingHold(model);
        if (!finished) {
            return;
        }
        ACTIVE.remove(tardisId);
        ServerLevel exteriorWorld = getExteriorWorld(server, model);
        BlockPos exteriorPos = new BlockPos(model.exteriorX, model.exteriorY, model.exteriorZ);
        if (exteriorWorld != null && exteriorWorld.getBlockEntity(exteriorPos) instanceof TardisBlockEntity be) {
            be.setSyncedTravelPhase(TardisTravelPhase.IDLE, exteriorWorld.getGameTime());
        }
        TardisTravelAudio.stop(server, tardisId, exteriorWorld, exteriorPos);
        playMaterialiseThud(server, tardisId, exteriorWorld, exteriorPos);
    }

    private static void playMaterialiseThud(
            MinecraftServer server,
            UUID tardisId,
            @Nullable ServerLevel exteriorWorld,
            BlockPos exteriorPos
    ) {
        if (exteriorWorld != null) {
            exteriorWorld.playSound(
                    null,
                    exteriorPos,
                    DWMSounds.TARDIS_MATERIALISE_THUD,
                    SoundSource.BLOCKS,
                    1.0F,
                    1.0F
            );
        }
        if (server == null) {
            return;
        }
        ServerLevel interior = server.getLevel(TardisDimensions.TARDIS_WORLD_KEY);
        if (interior == null) {
            return;
        }
        BlockPos console = TardisTravelAudio.consolePos(tardisId);
        interior.playSound(
                null,
                console,
                DWMSounds.TARDIS_MATERIALISE_THUD,
                SoundSource.BLOCKS,
                1.0F,
                1.0F
        );
    }

    /**
     * Pure destination-mode selection check (no exterior-block or loaded-world checks).
     * Package-visible for unit tests.
     */
    static boolean hasValidDestinationSelection(@Nullable TardisDataModel model) {
        if (model == null) {
            return false;
        }
        return switch (model.getDestinationMode()) {
            case BIOME -> {
                String dim = TardisLogic.effectiveDestinationDimension(model);
                if (dim == null || dim.isBlank()) {
                    yield false;
                }
                boolean requiresBiome = BiomeSelectorLogic.tagForDimension(dim).isPresent();
                if (!requiresBiome) {
                    yield true;
                }
                yield model.selectedBiome != null
                        && !model.selectedBiome.isBlank()
                        && LandingSiteLogic.parseBiome(model.selectedBiome).isPresent();
            }
            case WAYPOINT -> CircuitFittedLogic.isFitted(model, TardisCircuit.WAYPOINTS)
                    && WaypointLogic.find(model, model.selectedWaypointId).isPresent();
            case PLAYER -> CircuitFittedLogic.isFitted(model, TardisCircuit.PLAYER_LOCATOR)
                    && model.selectedPlayerUuid != null;
            case FAST_RETURN -> CircuitFittedLogic.isFitted(model, TardisCircuit.FAST_RETURN)
                    && FastReturnLogic.hasSelection(model);
            case TELEPATHIC -> CircuitFittedLogic.isFitted(model, TardisCircuit.TELEPATHIC)
                    && TelepathicCircuitLogic.hasSelection(model);
        };
    }

    static boolean isExactCoordMode(@Nullable DestinationMode mode) {
        return mode == DestinationMode.WAYPOINT
                || mode == DestinationMode.FAST_RETURN
                || mode == DestinationMode.TELEPATHIC;
    }

    static DestinationMode effectiveTravelMode(@Nullable TardisDataModel model) {
        if (model == null) {
            return DestinationMode.BIOME;
        }
        if (model.travelDestinationMode != null) {
            return model.travelDestinationMode;
        }
        return model.getDestinationMode();
    }

    /**
     * Pure: BlockPos from flight exact-coord snapshot fields (waypoint or fast return).
     * Package-visible for unit tests.
     */
    static Optional<BlockPos> waypointTargetFromSnapshot(@Nullable TardisDataModel model) {
        return exactCoordTargetFromSnapshot(model);
    }

    static Optional<BlockPos> exactCoordTargetFromSnapshot(@Nullable TardisDataModel model) {
        if (model == null || !isExactCoordMode(effectiveTravelMode(model))) {
            return Optional.empty();
        }
        return Optional.of(new BlockPos(
                model.travelDestinationX,
                model.travelDestinationY,
                model.travelDestinationZ
        ));
    }

    static void abortToIdle(MinecraftServer server, UUID tardisId, TardisDataModel model) {
        LandingResolveService.cancel(tardisId);
        ShellSnapshot snapshot = FLIGHT_SHELLS.remove(tardisId);
        SHELL_REMOVED.remove(tardisId);
        ServerLevel exteriorWorld = getExteriorWorld(server, model);
        BlockPos pos = model.hasExteriorLocation
                ? new BlockPos(model.exteriorX, model.exteriorY, model.exteriorZ)
                : BlockPos.ZERO;
        TardisTravelAudio.stop(server, tardisId, exteriorWorld, pos);
        if (snapshot != null && exteriorWorld != null && model.hasExteriorLocation) {
            if (!(exteriorWorld.getBlockEntity(pos) instanceof TardisBlockEntity)) {
                placeShell(exteriorWorld, pos, snapshot);
                SotoExteriorIndex.register(tardisId, model);
            }
        }
        PortalStreamSyncService.setMetaChanged(tardisId);
        model.clearTravelDestinationSnapshot();
        model.travelPhaseTicks = 0;
        model.setTravelPhase(TardisTravelPhase.IDLE);
        lastMaterialiseFailureReason = null;
        SUMMON_PENDING.remove(tardisId);
        ACTIVE.remove(tardisId);
    }

    /** Whether this server session is running travel for {@code tardisId}; false after a restart. */
    static boolean isActive(UUID tardisId) {
        return ACTIVE.contains(tardisId);
    }

    /**
     * Places a replacement shell for a lost exterior and returns the TARDIS to idle.
     * The caller has already checked that {@code landing} is valid and no shell exists.
     */
    static void restoreShell(
            MinecraftServer server,
            TardisDataModel model,
            ServerLevel world,
            BlockPos landing,
            int facingRotation
    ) {
        UUID tardisId = model.uuid;
        // Marked generated so the existing interior is kept; ensureInterior only rebuilds a missing floor.
        BlockPos entrance = TardisPlotAllocator.plotOrigin(tardisId)
                .offset(FirstDoctorConsoleRoomPlacer.LOCAL_ENTRANCE);
        TardisLogic.slamDoorsClosed(tardisId, server);
        model.cloaked = false;
        placeShell(world, landing, new ShellSnapshot(tardisId, entrance, true, facingRotation));
        model.setExteriorLocation(
                world.dimension().identifier().toString(),
                landing.getX(),
                landing.getY(),
                landing.getZ(),
                facingRotation
        );
        resetStaleTravel(server, model);
    }

    /**
     * Returns a TARDIS whose shell is in the world to idle, discarding travel state left over from
     * before a restart.
     */
    static void resetStaleTravel(MinecraftServer server, TardisDataModel model) {
        UUID tardisId = model.uuid;
        LandingResolveService.cancel(tardisId);
        FLIGHT_SHELLS.remove(tardisId);
        SHELL_REMOVED.remove(tardisId);
        SUMMON_PENDING.remove(tardisId);
        ACTIVE.remove(tardisId);
        model.clearTravelDestinationSnapshot();
        model.travelPhaseTicks = 0;
        model.setTravelPhase(TardisTravelPhase.IDLE);
        ServerLevel exteriorWorld = getExteriorWorld(server, model);
        BlockPos pos = new BlockPos(model.exteriorX, model.exteriorY, model.exteriorZ);
        if (exteriorWorld != null && exteriorWorld.getBlockEntity(pos) instanceof TardisBlockEntity be) {
            be.setSyncedTravelPhase(TardisTravelPhase.IDLE, exteriorWorld.getGameTime());
        }
        SotoExteriorIndex.register(tardisId, model);
        PortalStreamSyncService.setMetaChanged(tardisId);
        FirstDoctorConsoleSync.syncFromModel(server, tardisId);
        TardisDataLoader.persist(model);
    }

    private static void placeShell(ServerLevel world, BlockPos pos, ShellSnapshot snapshot) {
        placeShell(world, pos, snapshot, snapshot.facingRotation());
    }

    private static void placeShell(
            ServerLevel world,
            BlockPos pos,
            ShellSnapshot snapshot,
            int facingRotation
    ) {
        world.getChunk(pos.getX() >> 4, pos.getZ() >> 4);
        BlockState state = DWMBlocks.TARDIS_BLOCK.defaultBlockState()
                .setValue(TardisBlock.FACING_ROTATION, facingRotation);
        world.setBlock(pos, state, 3);
        if (world.getBlockEntity(pos) instanceof TardisBlockEntity be) {
            be.restoreTravelIdentity(snapshot.tardisId(), snapshot.interiorEntrance(), snapshot.interiorGenerated());
        }
    }

    private static @Nullable ServerLevel getExteriorWorld(MinecraftServer server, TardisDataModel model) {
        return level(server, model.exteriorDimension);
    }

    static @Nullable ServerLevel getDestinationWorld(MinecraftServer server, TardisDataModel model) {
        String destination = model.travelDestinationDimension;
        if (destination == null || destination.isBlank()) {
            destination = TardisLogic.effectiveDestinationDimension(model);
        }
        return level(server, destination);
    }

    private static @Nullable ServerLevel level(MinecraftServer server, @Nullable String dimensionId) {
        if (dimensionId == null || dimensionId.isBlank()) {
            return null;
        }
        Identifier id = Identifier.tryParse(dimensionId);
        if (id == null) {
            return null;
        }
        return server.getLevel(ResourceKey.create(Registries.DIMENSION, id));
    }

    private record ShellSnapshot(
            UUID tardisId,
            @Nullable BlockPos interiorEntrance,
            boolean interiorGenerated,
            int facingRotation
    ) {
        static ShellSnapshot capture(TardisBlockEntity be, BlockState state) {
            int rotation = state.hasProperty(TardisBlock.FACING_ROTATION)
                    ? state.getValue(TardisBlock.FACING_ROTATION)
                    : 0;
            return new ShellSnapshot(
                    be.getTardisId(),
                    be.getInteriorEntrance(),
                    be.isInteriorGenerated(),
                    rotation
            );
        }
    }

    /** Test helper: clear in-memory travel tracking. */
    public static void clearActiveForTests() {
        ACTIVE.clear();
        FLIGHT_SHELLS.clear();
        SHELL_REMOVED.clear();
        SUMMON_PENDING.clear();
        lastMaterialiseFailureReason = null;
        lastTravelFailureReason = null;
        LandingResolveService.clear();
    }

    /** Test helper: mark a TARDIS to auto-materialise after demat. */
    public static void markSummonPendingForTests(UUID tardisId) {
        SUMMON_PENDING.add(tardisId);
    }

    /** Test helper / summon auto-mat: consume the pending flag. */
    public static boolean consumeSummonPending(UUID tardisId) {
        return tardisId != null && SUMMON_PENDING.remove(tardisId);
    }

    public static boolean isSummonPending(UUID tardisId) {
        return tardisId != null && SUMMON_PENDING.contains(tardisId);
    }

    /** Test helper: seed a flight shell snapshot without a world. */
    public static void putFlightShellForTests(UUID tardisId, UUID shellTardisId) {
        FLIGHT_SHELLS.put(tardisId, new ShellSnapshot(shellTardisId, null, false, 0));
    }

    /** Test helper: mark shell removed for countdown tests. */
    static void markShellRemovedForTests(UUID tardisId) {
        SHELL_REMOVED.add(tardisId);
    }
}
