package com.adamkali.dwm.block;

import com.adamkali.dwm.advancement.DWMCriteria;
import com.adamkali.dwm.block.entities.DWMBlockEntities;
import com.adamkali.dwm.block.entities.TardisBlockEntity;
import com.adamkali.dwm.config.DWMConfig;
import com.adamkali.dwm.network.OpenTardisChameleonScreen;
import com.adamkali.dwm.tardis.TardisShellShapes;
import com.adamkali.dwm.tardis.data.TardisDataLoader;
import com.adamkali.dwm.tardis.data.model.TardisChameleonVariant;
import com.adamkali.dwm.tardis.data.model.TardisCircuit;
import com.adamkali.dwm.tardis.data.model.TardisDataModel;
import com.adamkali.dwm.tardis.data.model.TardisDoorState;
import com.adamkali.dwm.tardis.interior.TardisEntryGate;
import com.adamkali.dwm.tardis.interior.TardisInteriorService;
import com.adamkali.dwm.tardis.logic.CircuitFittedLogic;
import com.adamkali.dwm.tardis.logic.ConsolePilotLogic;
import com.adamkali.dwm.item.SonicTardisLogic;
import com.adamkali.dwm.tardis.logic.DoorAimLogic;
import com.adamkali.dwm.tardis.logic.DoorLeafLogic;
import com.adamkali.dwm.tardis.logic.TardisLogic;
import com.mojang.serialization.MapCodec;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.RotationSegment;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;
import java.util.UUID;

public class TardisBlock extends BaseEntityBlock {
    private static final MapCodec<TardisBlock> CODEC = simpleCodec(TardisBlock::new);
    public static final IntegerProperty FACING_ROTATION = BlockStateProperties.ROTATION_16;

    public TardisBlock(Properties settings) {
        super(settings);
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING_ROTATION, 0));
    }

    @Override
    protected MapCodec<TardisBlock> codec() {
        return CODEC;
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext ctx) {
        return this.defaultBlockState().setValue(FACING_ROTATION, RotationSegment.convertToSegment(ctx.getRotation()));
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING_ROTATION, rotation.rotate(state.getValue(FACING_ROTATION), RotationSegment.getMaxSegmentIndex()));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.setValue(FACING_ROTATION, mirror.mirror(state.getValue(FACING_ROTATION), RotationSegment.getMaxSegmentIndex()));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(FACING_ROTATION);
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TardisBlockEntity(pos, state);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level world, BlockPos pos, Player player, BlockHitResult hit) {
        if (SonicTardisLogic.shouldYieldToSonic(player)) {
            return InteractionResult.PASS;
        }
        if (!(world.getBlockEntity(pos) instanceof TardisBlockEntity tardisBlockEntity)) {
            return InteractionResult.PASS;
        }
        if (!player.isShiftKeyDown()) {
            // Door state lives in a shared TardisDataLoader cache; toggling on both sides in
            // integrated singleplayer immediately undoes the client open. Server is authoritative.
            if (!world.isClientSide()) {
                if (player instanceof ServerPlayer serverPlayer) {
                    DWMCriteria.FIND_TARDIS.trigger(serverPlayer);
                }
                TardisChameleonVariant variant = Objects.requireNonNullElse(
                        TardisLogic.getVariant(tardisBlockEntity.getTardisId()),
                        TardisChameleonVariant.TT_CAPSULE);
                TardisDoorState doors = TardisLogic.getDoorState(tardisBlockEntity.getTardisId());
                DoorLeafLogic.Aim aim = variant.hasDoubleDoors()
                        ? DoorAimLogic.exterior(
                                player.getEyePosition(),
                                hit.getLocation(),
                                pos,
                                state.getValue(FACING_ROTATION),
                                variant)
                        : DoorLeafLogic.singleDoorAim(doors != null && doors.isOpen);
                InteractionResult result = tardisBlockEntity.toggleDoor(aim);
                tardisBlockEntity.setChanged();
                if (result == InteractionResult.FAIL
                        && TardisLogic.areDoorsLocked(tardisBlockEntity.getTardisId())) {
                    player.sendOverlayMessage(Component.translatable("dwm.console.doors_are_locked"));
                }
            }
        } else if (!world.isClientSide() && DWMConfig.getBoolean(DWMConfig.ENABLE_CHAMELEON_GUI)) {
            TardisDataModel model = TardisDataLoader.get(tardisBlockEntity.getTardisId());
            if (!ConsolePilotLogic.canPilot(model, player.getUUID())) {
                player.sendOverlayMessage(Component.translatable(ConsolePilotLogic.NOT_OWNER_KEY));
            } else if (CircuitFittedLogic.isBroken(model, TardisCircuit.CHAMELEON)
                    && world instanceof ServerLevel serverLevel) {
                CircuitFittedLogic.refuseBrokenAtBlock(player, serverLevel, pos);
            } else {
                ServerPlayNetworking.send((ServerPlayer) player, new OpenTardisChameleonScreen(tardisBlockEntity.getTardisId()));
            }
        }

        return InteractionResult.SUCCESS;
    }

    @Override
    protected void entityInside(
            BlockState state,
            Level world,
            BlockPos pos,
            Entity entity,
            net.minecraft.world.entity.InsideBlockEffectApplier effectApplier,
            boolean firstTick
    ) {
        if (world.isClientSide() || !(entity instanceof ServerPlayer player)) {
            return;
        }
        if (!(world instanceof ServerLevel serverWorld)) {
            return;
        }
        if (!(world.getBlockEntity(pos) instanceof TardisBlockEntity tardisBlockEntity)) {
            return;
        }
        TardisInteriorService.tryEnterFromExterior(player, serverWorld, tardisBlockEntity);
    }

    @Override
    protected void onPlace(BlockState state, Level world, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        if (!world.isClientSide()) {
            TardisShellPartBlock.syncParts(world, pos);
        }
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
        return shellShape(world, pos, 0, 0, 0, true);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
        return shellShape(world, pos, 0, 0, 0, false);
    }

    /**
     * The slice of the shell at {@code base} in the cell offset by {@code dx, dy, dz}. When the door is open
     * enough for entry, collision loses the doorway so players can walk into the base cell and trigger
     * {@link #entityInside}. The outline stays whole for interaction.
     */
    static VoxelShape shellShape(BlockGetter world, BlockPos base, int dx, int dy, int dz, boolean collision) {
        BlockState state = world.getBlockState(base);
        // Before the block is placed there is no state or entity to read, so this takes the defaults.
        int rotation = state.getBlock() instanceof TardisBlock ? state.getValue(FACING_ROTATION) : 0;
        UUID tardisId = world.getBlockEntity(base) instanceof TardisBlockEntity tardis ? tardis.getTardisIdOrNull() : null;
        boolean open = collision && tardisId != null && TardisEntryGate.canEnter(TardisLogic.getDoorState(tardisId));
        return TardisShellShapes.cell(shellProfile(tardisId), rotation, dx, dy, dz, open);
    }

    /** The outer shape of the shell belonging to {@code tardisId}. */
    public static TardisShellShapes.Profile shellProfile(@Nullable UUID tardisId) {
        TardisChameleonVariant variant = tardisId == null ? null : TardisLogic.getVariant(tardisId);
        return variant == null || variant == TardisChameleonVariant.TT_CAPSULE
                ? TardisShellShapes.Profile.CAPSULE
                : TardisShellShapes.Profile.POLICE_BOX;
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level world, BlockState state, BlockEntityType<T> type) {
        return createTickerHelper(type, DWMBlockEntities.TARDIS_BLOCK_ENTITY, (world1, pos, state1, blockEntity) -> {
            blockEntity.tick(world1, pos, state1, blockEntity);
        });
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.INVISIBLE;
    }
}
