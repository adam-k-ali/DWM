package com.adamkali.dwm.block;

import com.adamkali.dwm.MinecraftTestBootstrap;
import com.adamkali.dwm.block.chalkboard.ChalkboardServer;
import com.adamkali.dwm.block.entities.DWMBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.shapes.Shapes;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ToyotaChalkboardBlocksTest {
    @BeforeAll
    static void bootstrap() {
        MinecraftTestBootstrap.ensure();
    }

    @Test
    void bothBlocksShareOneBlockEntityType() {
        assertTrue(DWMBlockEntities.CHALKBOARD_BLOCK_ENTITY.isValid(DWMBlocks.TOYOTA_CHALKBOARD.defaultBlockState()));
        assertTrue(DWMBlockEntities.CHALKBOARD_BLOCK_ENTITY.isValid(DWMBlocks.TOYOTA_CHALKBOARD_EASEL.defaultBlockState()));
    }

    @Test
    void wallBoardShapeHugsTheWallItFaces() {
        BlockState north = DWMBlocks.TOYOTA_CHALKBOARD.defaultBlockState().setValue(ToyotaChalkboardBlock.FACING, Direction.NORTH);
        BlockState south = north.setValue(ToyotaChalkboardBlock.FACING, Direction.SOUTH);
        var northBox = north.getShape(null, BlockPos.ZERO).bounds();
        var southBox = south.getShape(null, BlockPos.ZERO).bounds();
        assertEquals(0.0, northBox.minZ, 1e-9);
        assertEquals(0.25, northBox.maxZ, 1e-9);
        assertEquals(0.75, southBox.minZ, 1e-9);
        assertEquals(1.0, southBox.maxZ, 1e-9);
    }

    @Test
    void wallBoardShapeIsNotAFullBlock() {
        assertNotEquals(Shapes.block(), DWMBlocks.TOYOTA_CHALKBOARD.defaultBlockState().getShape(null, BlockPos.ZERO));
    }

    @Test
    void easelHalvesFindTheLowerPosition() {
        BlockPos lower = new BlockPos(3, 70, 4);
        BlockState lowerState = DWMBlocks.TOYOTA_CHALKBOARD_EASEL.defaultBlockState();
        BlockState upperState = lowerState.setValue(ToyotaChalkboardEaselBlock.HALF, DoubleBlockHalf.UPPER);
        assertEquals(lower, ToyotaChalkboardEaselBlock.lowerPos(lowerState, lower));
        assertEquals(lower, ToyotaChalkboardEaselBlock.lowerPos(upperState, lower.above()));
        assertEquals(lower, ChalkboardServer.boardPos(upperState, lower.above()));
        assertEquals(lower, ChalkboardServer.boardPos(lowerState, lower));
    }

    @Test
    void onlyTheLowerEaselHalfHasABlockEntity() {
        BlockState lower = DWMBlocks.TOYOTA_CHALKBOARD_EASEL.defaultBlockState();
        BlockState upper = lower.setValue(ToyotaChalkboardEaselBlock.HALF, DoubleBlockHalf.UPPER);
        assertNotNull(((ToyotaChalkboardEaselBlock) DWMBlocks.TOYOTA_CHALKBOARD_EASEL).newBlockEntity(BlockPos.ZERO, lower));
        assertNull(((ToyotaChalkboardEaselBlock) DWMBlocks.TOYOTA_CHALKBOARD_EASEL).newBlockEntity(BlockPos.ZERO.above(), upper));
    }
}
