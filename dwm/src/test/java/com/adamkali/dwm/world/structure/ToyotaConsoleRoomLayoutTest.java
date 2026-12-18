package com.adamkali.dwm.world.structure;

import com.adamkali.dwm.MinecraftTestBootstrap;
import com.adamkali.dwm.block.DWMBlocks;
import com.adamkali.dwm.block.Series7InteriorDoorBlock;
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
        assertEquals(13, layout.sizeY());
        assertEquals(23, layout.sizeZ());
        assertEquals(layout.path(), TardisDimensions.TOYOTA_CONSOLE_ROOM_STRUCTURE_ID.getPath());
    }

    @Test
    void consoleStandsOnTheRaisedPlatformWithTheRotorThroughIt() {
        assertTrue(at(11, 3, 11).is(DWMBlocks.TOYOTA_FLOOR_PLATE), "platform deck");
        assertTrue(at(11, 4, 11).is(DWMBlocks.SERIES_7_CONSOLE));
        assertTrue(at(11, 7, 11).is(Blocks.LIGHT));
        assertTrue(at(11, 8, 11).is(DWMBlocks.TIME_ROTOR_CROWN), "rotor crown: neck from the console rotor up to the ceiling");
        assertTrue(at(11, 9, 11).isAir() && at(11, 11, 11).isAir(), "no separate rotor column");
        assertTrue(at(11, 1, 11).is(DWMBlocks.TOYOTA_LED_STRIP) && at(11, 2, 11).is(DWMBlocks.TOYOTA_LED_STRIP),
                "rotor core runs down to the floor under the deck");
        assertTrue(at(11, 0, 11).is(DWMBlocks.TOYOTA_FLOOR_PLATE) || at(11, 0, 11).is(DWMBlocks.TOYOTA_FLOOR_GRILLE));
        assertTrue(at(11, 12, 11).is(DWMBlocks.TOYOTA_WALL_PANEL), "ceiling sits on the rotor crown");
    }

    @Test
    void wallsUseTheOriginalMergedWallBlocks() {
        // South wall, centre: trim, roundel/trace bands, LED strip, ring light or trace, wall panel.
        assertTrue(at(11, 1, 22).is(DWMBlocks.TOYOTA_COPPER_TRIM));
        assertTrue(at(11, 2, 22).is(DWMBlocks.TOYOTA_ROUNDEL));
        assertTrue(at(12, 2, 22).is(DWMBlocks.TOYOTA_CIRCUIT_PANEL_STRAIGHT));
        assertTrue(at(11, 5, 22).is(DWMBlocks.TOYOTA_LED_STRIP));
        assertTrue(at(11, 6, 22).is(DWMBlocks.TOYOTA_COPPER_TRIM));
        assertTrue(at(11, 9, 22).is(DWMBlocks.TOYOTA_WALL_PANEL));
        assertTrue(at(11, 11, 22).is(DWMBlocks.TOYOTA_COPPER_TRIM));
        // Decorated faces point into the room: on the south wall the roundel faces north, so FACING is south.
        assertEquals(Direction.SOUTH, at(11, 2, 22).getValue(HorizontalDirectionalBlock.FACING));
    }

    @Test
    void entranceIsLevelWithThePlatform() {
        for (int row = 0; row < Series7InteriorDoorBlock.BANK_HEIGHT; row++) {
            for (int slot = 0; slot < TardisInteriorDoorBlock.BANK_WIDTH; slot++) {
                BlockPos cell = TardisInteriorDoorBlock.cellPos(
                        ToyotaConsoleRoomTemplates.LOCAL_DOOR_ORIGIN, Direction.SOUTH, row, slot);
                BlockState state = at(cell.getX(), cell.getY(), cell.getZ());
                assertTrue(state.is(DWMBlocks.SERIES_7_INTERIOR_DOOR), cell.toString());
                assertEquals(slot, state.getValue(TardisInteriorDoorBlock.SLOT));
                assertEquals(row, state.getValue(Series7InteriorDoorBlock.ROW));
            }
        }
        for (int y = 4; y <= 7; y++) {
            assertTrue(at(9, y, 1).is(DWMBlocks.TOYOTA_WALL_PANEL), "west jamb y" + y);
            assertTrue(at(13, y, 1).is(DWMBlocks.TOYOTA_WALL_PANEL), "east jamb y" + y);
        }
        for (int x = 10; x <= 12; x++) {
            assertTrue(at(x, 7, 1).is(DWMBlocks.TOYOTA_WALL_PANEL), "lintel x" + x);
        }
        BlockPos feet = ToyotaConsoleRoomTemplates.LOCAL_ENTRANCE;
        assertTrue(at(feet.getX(), feet.getY(), feet.getZ()).isAir());
        assertTrue(at(feet.getX(), feet.getY() + 1, feet.getZ()).isAir());
    }

    @Test
    void entranceWalkwayIsThreeBlocksWide() {
        for (int z = 2; z <= 5; z++) {
            int width = 0;
            for (int x = 0; x < 23; x++) {
                if (at(x, 3, z).is(DWMBlocks.TOYOTA_FLOOR_PLATE)) {
                    width++;
                }
            }
            assertEquals(3, width, "walkway width at z=" + z);
        }
    }

    @Test
    void upperRingIsTwoWideAndStopsAtTheEntrance() {
        int width = 0;
        for (int z = 0; z < 23; z++) {
            if (at(11, 6, z).is(DWMBlocks.TOYOTA_FLOOR_PLATE) && ToyotaConsoleRoomTemplates.isRing(11, z)) {
                width++;
            }
        }
        assertEquals(2, width, "ring is two blocks wide on the south side");
        // North side: the entrance gap is not ring.
        for (int x = 8; x <= 14; x++) {
            assertTrue(!ToyotaConsoleRoomTemplates.isRing(x, 3), "gap at " + x);
        }
        assertTrue(at(4, 6, 11).is(DWMBlocks.TOYOTA_FLOOR_PLATE) || at(2, 6, 11).is(DWMBlocks.TOYOTA_FLOOR_PLATE));
    }

    @Test
    void twelveArchRibsStandOnTheRing() {
        int ribs = 0;
        for (int z = 0; z < 23; z++) {
            for (int x = 0; x < 23; x++) {
                if (at(x, 7, z).is(DWMBlocks.TOYOTA_ARCH_RIB)) {
                    ribs++;
                    assertTrue(at(x, 9, z).is(DWMBlocks.TOYOTA_ARCH_RIB));
                    assertTrue(at(x, 10, z).is(DWMBlocks.TOYOTA_ARCH_RIB_TOP));
                    assertTrue(at(x, 6, z).is(DWMBlocks.TOYOTA_FLOOR_PLATE));
                }
            }
        }
        assertEquals(12, ribs);
    }

    @Test
    void bookshelvesAndAChalkboardStandOnTheRing() {
        int shelves = 0;
        for (int z = 0; z < 23; z++) {
            for (int x = 0; x < 23; x++) {
                if (at(x, 7, z).is(Blocks.BOOKSHELF)) {
                    shelves++;
                    assertTrue(ToyotaConsoleRoomTemplates.isRing(x, z));
                    assertTrue(at(x, 6, z).is(DWMBlocks.TOYOTA_FLOOR_PLATE));
                }
            }
        }
        assertTrue(shelves >= 6, "shelves: " + shelves);
        assertTrue(at(11, 8, 21).is(DWMBlocks.TOYOTA_CHALKBOARD));
    }

    @Test
    void stairsLinkFloorPlatformAndRing() {
        // Floor to platform (south), platform to ring (east and west), entrance walkway is level with the platform.
        for (int z = 17; z <= 19; z++) {
            assertTrue(at(11, 20 - z, z).is(DWMBlocks.TOYOTA_FLOOR_PLATE_STAIRS), "south stair z=" + z);
        }
        for (int x = 17; x <= 19; x++) {
            assertTrue(at(x, x - 13, 11).is(DWMBlocks.TOYOTA_FLOOR_PLATE_STAIRS), "east stair x=" + x);
        }
        for (int x = 3; x <= 5; x++) {
            assertTrue(at(x, 9 - x, 11).is(DWMBlocks.TOYOTA_FLOOR_PLATE_STAIRS), "west stair x=" + x);
        }
    }

    @Test
    void seatingStandsOnThePlatform() {
        assertTrue(at(7, 4, 8).is(DWMBlocks.TOYOTA_DESK));
        assertTrue(at(15, 4, 8).is(DWMBlocks.TOYOTA_DESK));
        assertTrue(at(7, 4, 14).is(DWMBlocks.TOYOTA_BENCH));
        assertTrue(at(15, 4, 14).is(DWMBlocks.TOYOTA_BENCH));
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
