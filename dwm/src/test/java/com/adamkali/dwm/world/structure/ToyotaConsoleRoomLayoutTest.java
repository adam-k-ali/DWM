package com.adamkali.dwm.world.structure;

import com.adamkali.dwm.MinecraftTestBootstrap;
import com.adamkali.dwm.block.DWMBlocks;
import com.adamkali.dwm.block.TardisInteriorDoorBlock;
import com.adamkali.dwm.tardis.interior.TardisDimensions;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ToyotaConsoleRoomLayoutTest {
    private static TemplateLayout layout;

    @BeforeAll
    static void bootstrap() {
        MinecraftTestBootstrap.ensure();
        layout = ToyotaConsoleRoomTemplates.consoleRoom();
    }

    private static BlockState at(int x, int y, int z) {
        char symbol = layout.layers().get(y).get(z).charAt(x);
        return layout.legend().get(symbol).state();
    }

    @Test
    void sizeAndIdMatchThePlan() {
        assertEquals(23, layout.sizeX());
        assertEquals(16, layout.sizeY());
        assertEquals(23, layout.sizeZ());
        assertEquals(layout.path(), TardisDimensions.TOYOTA_CONSOLE_ROOM_STRUCTURE_ID.getPath());
    }

    @Test
    void anchorsSitWhereThePlanPutsThem() {
        assertTrue(at(11, 2, 11).is(DWMBlocks.SERIES_7_CONSOLE));
        assertTrue(at(11, 1, 11).is(DWMBlocks.TOYOTA_FLOOR_PLATE), "console stands on the dais");
        assertTrue(at(11, 5, 11).is(Blocks.LIGHT));
        assertTrue(at(11, 6, 11).is(DWMBlocks.TIME_ROTOR_COLUMN));
        for (int y = 7; y <= 10; y++) {
            assertTrue(at(11, y, 11).isAir(), "rotor shaft is open above the controller at y=" + y);
        }
        for (int y = 11; y <= 14; y++) {
            assertTrue(at(11, y, 11).is(DWMBlocks.TOYOTA_CEILING_RING), "ceiling cone at y=" + y);
        }
        assertTrue(at(11, 15, 11).is(DWMBlocks.TOYOTA_WALL_PANEL), "ceiling");
    }

    @Test
    void doorBankIsAFullThreeByTwoInAPaleFrameAndTheEntranceIsClear() {
        for (DoubleBlockHalf half : DoubleBlockHalf.values()) {
            for (int slot = 0; slot < TardisInteriorDoorBlock.BANK_WIDTH; slot++) {
                BlockPos cell = TardisInteriorDoorBlock.cellPos(
                        ToyotaConsoleRoomTemplates.LOCAL_DOOR_ORIGIN, Direction.SOUTH, half, slot);
                BlockState state = at(cell.getX(), cell.getY(), cell.getZ());
                assertTrue(state.is(DWMBlocks.TARDIS_INTERIOR_DOOR), cell.toString());
                assertEquals(slot, state.getValue(TardisInteriorDoorBlock.SLOT));
            }
        }
        for (int y = 1; y <= 3; y++) {
            assertTrue(at(9, y, 1).is(DWMBlocks.TOYOTA_DOOR_FRAME));
            assertTrue(at(13, y, 1).is(DWMBlocks.TOYOTA_DOOR_FRAME));
        }
        for (int x = 10; x <= 12; x++) {
            assertTrue(at(x, 3, 1).is(DWMBlocks.TOYOTA_DOOR_FRAME));
        }
        BlockPos feet = ToyotaConsoleRoomTemplates.LOCAL_ENTRANCE;
        assertTrue(at(feet.getX(), feet.getY(), feet.getZ()).isAir());
        assertTrue(at(feet.getX(), feet.getY() + 1, feet.getZ()).isAir());
    }

    @Test
    void roomIsRoundWithAWalkwayRingBehindTheArches() {
        // Wall and walkway rings exist at every compass point.
        for (int[] p : new int[][]{{11, 0}, {11, 22}, {0, 11}, {22, 11}}) {
            assertTrue(ToyotaConsoleRoomTemplates.isWall(p[0], p[1]), p[0] + "," + p[1]);
        }
        assertTrue(ToyotaConsoleRoomTemplates.isWalkway(11, 21));
        assertTrue(at(11, 5, 21).is(DWMBlocks.TOYOTA_FLOOR_PLATE), "walkway floor at y 5");
        assertTrue(at(11, 1, 21).isAir() && at(11, 4, 21).isAir(), "open under the walkway");
        assertTrue(at(11, 2, 22).is(DWMBlocks.TOYOTA_HEX_PANEL) || at(11, 2, 22).is(DWMBlocks.TOYOTA_HEX_PANEL_LIT));
        assertTrue(at(11, 5, 22).is(DWMBlocks.TOYOTA_COPPER_TRIM));
        assertTrue(at(11, 7, 22).is(DWMBlocks.TOYOTA_PALE_PANEL));
        assertTrue(at(11, 12, 22).is(DWMBlocks.TOYOTA_LIGHT_ROW));
        // Decorated faces point into the room: on the south wall the light row faces north, so FACING is south.
        assertEquals(Direction.SOUTH, at(11, 12, 22).getValue(HorizontalDirectionalBlock.FACING));
    }

    @Test
    void twelveArchRibsStandOnTheWalkway() {
        int ribs = 0;
        for (int z = 0; z < 23; z++) {
            for (int x = 0; x < 23; x++) {
                if (at(x, 6, z).is(DWMBlocks.TOYOTA_ARCH_RIB)) {
                    ribs++;
                    assertTrue(at(x, 11, z).is(DWMBlocks.TOYOTA_ARCH_RIB));
                    assertTrue(at(x, 12, z).is(DWMBlocks.TOYOTA_ARCH_RIB_TOP));
                    assertTrue(at(x, 5, z).is(DWMBlocks.TOYOTA_FLOOR_PLATE));
                }
            }
        }
        assertEquals(12, ribs);
    }

    @Test
    void stairsReachTheWalkwayFromBothSides() {
        for (int step = 1; step <= 5; step++) {
            assertTrue(at(15 + step, step, 11).is(DWMBlocks.TOYOTA_FLOOR_PLATE_STAIRS), "east step " + step);
            assertTrue(at(7 - step, step, 11).is(DWMBlocks.TOYOTA_FLOOR_PLATE_STAIRS), "west step " + step);
        }
        assertTrue(at(21, 5, 11).is(DWMBlocks.TOYOTA_FLOOR_PLATE));
        assertTrue(at(1, 5, 11).is(DWMBlocks.TOYOTA_FLOOR_PLATE));
        assertTrue(at(21, 6, 11).isAir() && at(1, 6, 11).isAir(), "walkway is open where stairs arrive");
        assertTrue(at(20, 6, 11).isAir() && at(2, 6, 11).isAir());
    }

    @Test
    void seatingFlanksTheDais() {
        assertTrue(at(6, 1, 8).is(DWMBlocks.TOYOTA_DESK));
        assertTrue(at(16, 1, 8).is(DWMBlocks.TOYOTA_DESK));
        assertTrue(at(6, 1, 14).is(DWMBlocks.TOYOTA_BENCH));
        assertTrue(at(16, 1, 14).is(DWMBlocks.TOYOTA_BENCH));
    }

    @Test
    void roomIsMirrorSymmetricAcrossTheEastWestAxis() {
        for (int y = 0; y < layout.sizeY(); y++) {
            for (int z = 0; z < layout.sizeZ(); z++) {
                for (int x = 0; x <= 11; x++) {
                    BlockState west = at(x, y, z);
                    BlockState east = at(22 - x, y, z);
                    if (west.is(DWMBlocks.TOYOTA_ARCH_RIB) || east.is(DWMBlocks.TOYOTA_ARCH_RIB)
                            || west.is(DWMBlocks.TOYOTA_ARCH_RIB_TOP) || east.is(DWMBlocks.TOYOTA_ARCH_RIB_TOP)) {
                        continue; // bearings are evenly spaced, not guaranteed to land on mirrored cells
                    }
                    assertEquals(west.getBlock(), east.getBlock(), "block mismatch at " + x + "," + y + "," + z);
                }
            }
        }
    }
}
