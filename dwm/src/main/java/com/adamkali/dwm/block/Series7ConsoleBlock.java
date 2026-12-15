package com.adamkali.dwm.block;

import com.adamkali.dwm.block.entities.AbstractConsoleBlockEntity;
import com.adamkali.dwm.block.entities.DWMBlockEntities;
import com.adamkali.dwm.block.entities.Series7ConsoleBlockEntity;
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
 * The Toyota / Series 7 TARDIS console: a six-panel desk under a glass time rotor tube. Invisible controller,
 * drawn by {@code Series7ConsoleBlockEntityRenderer}; behaviour is the shared {@link AbstractConsoleBlock}.
 * It is creative-only and unbreakable, like the First Doctor console.
 */
public class Series7ConsoleBlock extends AbstractConsoleBlock {
    private static final MapCodec<Series7ConsoleBlock> CODEC = simpleCodec(Series7ConsoleBlock::new);

    /** Light the console gives off. */
    public static final int LIGHT_LEVEL = 15;

    /** The desk: about 2.5 blocks across and 1.25 tall. The tube above it has no collision. */
    public static final VoxelShape COLLISION_SHAPE = Shapes.box(-0.75, 0.0, -0.75, 1.75, 1.25, 1.75);

    /**
     * Outline is only the stand and collar under the desk, inside the radius of the nearest control. Controls are
     * picked as interaction entities, and vanilla only picks an entity nearer than the block hit, so an outline
     * as big as the desk would hide them from every standing player.
     */
    public static final VoxelShape OUTLINE_SHAPE = Shapes.box(-0.05, 0.0, -0.05, 1.05, 1.5, 1.05);

    public Series7ConsoleBlock(Properties settings) {
        super(settings);
    }

    @Override
    protected MapCodec<Series7ConsoleBlock> codec() {
        return CODEC;
    }

    @Override
    public ConsoleControlLayout controls() {
        return Series7ConsoleControls.LAYOUT;
    }

    @Override
    protected BlockEntityType<? extends AbstractConsoleBlockEntity> consoleEntityType() {
        return DWMBlockEntities.SERIES_7_CONSOLE_BLOCK_ENTITY;
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new Series7ConsoleBlockEntity(pos, state);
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
