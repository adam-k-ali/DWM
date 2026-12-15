package com.adamkali.dwm.block;

import com.adamkali.dwm.block.entities.AbstractConsoleBlockEntity;
import com.adamkali.dwm.block.entities.DWMBlockEntities;
import com.adamkali.dwm.block.entities.FirstDoctorConsoleBlockEntity;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

/**
 * First Doctor TARDIS console. Mesh is drawn by {@code FirstDoctorConsoleBlockEntityRenderer}.
 */
public class FirstDoctorConsoleBlock extends AbstractConsoleBlock {
    private static final MapCodec<FirstDoctorConsoleBlock> CODEC = simpleCodec(FirstDoctorConsoleBlock::new);

    /** Approximate hexagonal pedestal: ~1.6×1.6 footprint, ~1.25 blocks tall. */
    public static final VoxelShape COLLISION_SHAPE = Shapes.box(-0.3, 0.0, -0.3, 1.3, 1.25, 1.3);

    /**
     * Outline matches the pedestal, not a solid 3×3 volume. Control picking uses interaction
     * entities on the outer deck; a large outline box occludes those entities from outside.
     */
    public static final VoxelShape OUTLINE_SHAPE = COLLISION_SHAPE;

    public FirstDoctorConsoleBlock(Properties settings) {
        super(settings);
    }

    @Override
    protected MapCodec<FirstDoctorConsoleBlock> codec() {
        return CODEC;
    }

    @Override
    public ConsoleControlLayout controls() {
        return FirstDoctorConsoleControls.LAYOUT;
    }

    @Override
    protected BlockEntityType<? extends AbstractConsoleBlockEntity> consoleEntityType() {
        return DWMBlockEntities.FIRST_DOCTOR_CONSOLE_BLOCK_ENTITY;
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new FirstDoctorConsoleBlockEntity(pos, state);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
        return OUTLINE_SHAPE;
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
        return COLLISION_SHAPE;
    }
}
