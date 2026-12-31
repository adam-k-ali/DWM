package com.adamkali.dwm.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * The post between two hallways that meet at a right angle, four blocks high. It is the right-hand jamb of a rib facing
 * {@link #FACING} and the left-hand jamb of the rib facing counterclockwise from it, so facing south it is the
 * north-west post of a crossing. Rows, stacking and lamps work as on {@link ToyotaHallWallBlock}.
 */
public class ToyotaHallCornerBlock extends ToyotaHallWallBlock {
    private static final MapCodec<ToyotaHallCornerBlock> CODEC = simpleCodec(ToyotaHallCornerBlock::new);

    public ToyotaHallCornerBlock(Properties settings) {
        super(settings, ToyotaHallCornerBlock::shape);
    }

    private static VoxelShape shape(Direction facing, int row) {
        ToyotaHallFrameBlock.Part[] parts = ToyotaHallFrameBlock.Part.values();
        VoxelShape right = ToyotaHallShapes.frame(parts[ToyotaHallFrameBlock.Part.RIGHT_0.ordinal() + row], ToyotaHallShapes.RIB_FRONT);
        VoxelShape left = ToyotaHallShapes.frame(parts[ToyotaHallFrameBlock.Part.LEFT_0.ordinal() + row], ToyotaHallShapes.RIB_FRONT);
        return Shapes.or(TardisDecorShapes.rotateHorizontal(right, facing),
                TardisDecorShapes.rotateHorizontal(left, facing.getCounterClockWise()));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected boolean joins(BlockState other) {
        return other.is(this);
    }

    /** The post in the corner the player looks towards, from between the two hallways. */
    @Override
    protected Direction placementFacing(BlockPlaceContext ctx) {
        return facingForYaw(ctx.getRotation());
    }

    static Direction facingForYaw(float yaw) {
        // Quarter turns count from south (0) through west; looking north-west lies between west (1) and north (2).
        return Direction.from2DDataValue(Math.floorMod(Mth.floor(yaw / 90) + 1, 4)).getOpposite();
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        Direction facing = state.getValue(FACING);
        boolean alongZ = facing.getAxis() == Direction.Axis.Z;
        return switch (mirror) {
            case NONE -> state;
            case LEFT_RIGHT -> state.setValue(FACING, alongZ ? facing.getCounterClockWise() : facing.getClockWise());
            case FRONT_BACK -> state.setValue(FACING, alongZ ? facing.getClockWise() : facing.getCounterClockWise());
        };
    }
}
