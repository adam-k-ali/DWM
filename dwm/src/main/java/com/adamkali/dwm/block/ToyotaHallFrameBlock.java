package com.adamkali.dwm.block;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;

/**
 * Half of a Toyota hallway frame: the punched doorway frame and the plain rib. One frame is twelve blocks round a
 * 4 x 4 opening, two four-block jambs in the wall columns and four headers in the ceiling, each reaching into the
 * opening so the opening itself holds no blocks. {@link #FACING} points along the hallway to the side the frame hugs,
 * so two frames back to back make a full one.
 * <p>
 * Every block stands alone: {@link #PART} is only worked out from its neighbours when placed, and an empty-handed use
 * cycles it.
 */
public class ToyotaHallFrameBlock extends HorizontalDirectionalBlock {
    public static final EnumProperty<Part> PART = EnumProperty.create("part", Part.class);

    private final MapCodec<ToyotaHallFrameBlock> codec;
    private final Map<Direction, Map<Part, VoxelShape>> shapes = new EnumMap<>(Direction.class);

    /** @param front the frame's front plane in model pixels; its back is 16 */
    public ToyotaHallFrameBlock(Properties settings, int front) {
        super(settings);
        this.codec = RecordCodecBuilder.mapCodec(instance ->
                instance.group(propertiesCodec()).apply(instance, props -> new ToyotaHallFrameBlock(props, front)));
        for (Direction facing : Direction.Plane.HORIZONTAL) {
            Map<Part, VoxelShape> parts = new EnumMap<>(Part.class);
            for (Part part : Part.values()) {
                parts.put(part, TardisDecorShapes.rotateHorizontal(ToyotaHallShapes.frame(part, front), facing));
            }
            shapes.put(facing, parts);
        }
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(PART, Part.LEFT_0));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return codec;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, PART);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        Direction facing = TardisDecorShapes.facingForPlacement(ctx.getHorizontalDirection());
        Level level = ctx.getLevel();
        BlockPos pos = ctx.getClickedPos();
        Direction right = facing.getClockWise();
        boolean againstRight = level.getBlockState(pos.relative(right)).isFaceSturdy(level, pos.relative(right), right.getOpposite());
        boolean againstLeft = level.getBlockState(pos.relative(right, -1)).isFaceSturdy(level, pos.relative(right, -1), right);
        Part part = partFor((across, up) -> {
            BlockState other = level.getBlockState(pos.relative(right, across).above(up));
            return other.is(this) && other.getValue(FACING) == facing ? other.getValue(PART) : null;
        }, againstRight && !againstLeft);
        return defaultBlockState().setValue(FACING, facing).setValue(PART, part);
    }

    /** The part of this frame at an offset seen while looking along {@link #FACING}, or null when there is none. */
    interface Neighbours {
        @Nullable Part at(int across, int up);
    }

    /** The part that continues the frame already around a position, or the foot of a new jamb. */
    static Part partFor(Neighbours frame, boolean startOnRight) {
        Part below = frame.at(0, -1);
        if (below != null && !below.isHeader() && below.index() < 3) {
            return Part.values()[below.ordinal() + 1];
        }
        if (frame.at(-1, -1) == Part.LEFT_3) {
            return Part.HEADER_0;
        }
        if (frame.at(1, -1) == Part.RIGHT_3) {
            return Part.HEADER_3;
        }
        Part left = frame.at(-1, 0);
        if (left != null && left.isHeader() && left.index() < 3) {
            return Part.values()[left.ordinal() + 1];
        }
        Part right = frame.at(1, 0);
        if (right != null && right.isHeader() && right.index() > 0) {
            return Part.values()[right.ordinal() - 1];
        }
        if (frame.at(-Part.JAMB_SPACING, 0) == Part.LEFT_0) {
            return Part.RIGHT_0;
        }
        if (frame.at(Part.JAMB_SPACING, 0) == Part.RIGHT_0) {
            return Part.LEFT_0;
        }
        return startOnRight ? Part.RIGHT_0 : Part.LEFT_0;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        // Also called when a held item does nothing, so without the hand check a frame could not be stacked by clicking one.
        if (!player.mayBuild() || !player.getMainHandItem().isEmpty()) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide()) {
            level.setBlock(pos, state.cycle(PART), Block.UPDATE_ALL);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        BlockState mirrored = super.mirror(state, mirror);
        return mirror == Mirror.NONE ? mirrored : mirrored.setValue(PART, state.getValue(PART).mirrored());
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
        return shapes.get(state.getValue(FACING)).get(state.getValue(PART));
    }

    /** Where a block sits in the frame, for a viewer looking along {@link #FACING}. Jambs count up, headers left to right. */
    public enum Part implements StringRepresentable {
        LEFT_0, LEFT_1, LEFT_2, LEFT_3,
        RIGHT_0, RIGHT_1, RIGHT_2, RIGHT_3,
        HEADER_0, HEADER_1, HEADER_2, HEADER_3;

        /** Blocks from one jamb to the other: the 4-wide opening plus one. */
        static final int JAMB_SPACING = 5;

        private final String id = name().toLowerCase(Locale.ROOT);

        public int index() {
            return ordinal() % 4;
        }

        public boolean isHeader() {
            return ordinal() >= HEADER_0.ordinal();
        }

        /** Whether the part is on the viewer's left half of the frame. */
        public boolean isLeft() {
            return isHeader() ? index() < 2 : ordinal() < RIGHT_0.ordinal();
        }

        Part mirrored() {
            return isHeader() ? values()[HEADER_0.ordinal() + 3 - index()] : values()[(ordinal() + 4) % 8];
        }

        @Override
        public String getSerializedName() {
            return id;
        }
    }
}
