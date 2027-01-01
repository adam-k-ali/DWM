package com.adamkali.dwm.block;

import com.adamkali.dwm.MinecraftTestBootstrap;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

class Series7InteriorDoorBlockTest {
    @BeforeAll
    static void bootstrap() {
        MinecraftTestBootstrap.ensure();
    }

    @Test
    void isAnInteriorDoorBankBlock() {
        assertInstanceOf(TardisInteriorDoorBlock.class, DWMBlocks.SERIES_7_INTERIOR_DOOR);
        BlockState cell = TardisInteriorDoorBlock.bankCellState(
                DWMBlocks.SERIES_7_INTERIOR_DOOR, Direction.SOUTH, DoubleBlockHalf.LOWER, 0, false);
        assertTrue(TardisInteriorDoorBlock.isDoor(cell));
        assertTrue(TardisInteriorDoorBlock.isOrigin(cell));
        assertFalse(cell.getValue(TardisInteriorDoorBlock.OPEN));
        assertEquals(DWMBlocks.SERIES_7_INTERIOR_DOOR, cell.getBlock());
    }

    @Test
    void classicBankCellsStillBuildTheClassicBlock() {
        BlockState cell = TardisInteriorDoorBlock.bankCellState(Direction.NORTH, DoubleBlockHalf.UPPER, 2, true);
        assertEquals(DWMBlocks.TARDIS_INTERIOR_DOOR, cell.getBlock());
        assertTrue(TardisInteriorDoorBlock.isDoor(cell));
    }

    @Test
    void sharesTheBankBlockEntityType() {
        assertTrue(com.adamkali.dwm.block.entities.DWMBlockEntities.TARDIS_INTERIOR_DOOR_BLOCK_ENTITY
                .isValid(DWMBlocks.SERIES_7_INTERIOR_DOOR.defaultBlockState()));
    }

    @Test
    void bankIsThreeRowsTallWithItsOwnRowProperty() {
        assertEquals(3, Series7InteriorDoorBlock.BANK_HEIGHT);
        BlockState top = Series7InteriorDoorBlock.cellState(
                DWMBlocks.SERIES_7_INTERIOR_DOOR, Direction.SOUTH, 2, 2, true);
        assertEquals(2, TardisInteriorDoorBlock.rowOf(top));
        assertEquals(3, TardisInteriorDoorBlock.bankHeightOf(top));
        assertFalse(TardisInteriorDoorBlock.isOrigin(top));
        net.minecraft.core.BlockPos origin = new net.minecraft.core.BlockPos(4, 1, 0);
        net.minecraft.core.BlockPos cell = TardisInteriorDoorBlock.cellPos(origin, Direction.SOUTH, 2, 2);
        assertEquals(new net.minecraft.core.BlockPos(6, 3, 0), cell);
        assertEquals(origin, TardisInteriorDoorBlock.originPos(cell, top));
    }

    @Test
    void shapesCoverThreeRows() {
        for (int row = 0; row < 3; row++) {
            BlockState cell = Series7InteriorDoorBlock.cellState(
                    DWMBlocks.SERIES_7_INTERIOR_DOOR, Direction.SOUTH, row, 1, false);
            assertFalse(com.adamkali.dwm.tardis.interior.TardisInteriorDoorShapes.outline(cell).isEmpty(), "row " + row);
        }
    }
}
