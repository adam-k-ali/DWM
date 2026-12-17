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
}
