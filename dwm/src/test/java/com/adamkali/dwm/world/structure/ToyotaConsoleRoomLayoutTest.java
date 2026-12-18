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
        assertEquals(14, layout.sizeY());
        assertEquals(23, layout.sizeZ());
        assertEquals(layout.path(), TardisDimensions.TOYOTA_CONSOLE_ROOM_STRUCTURE_ID.getPath());
    }

    @Test
    void consoleStandsOnTheRaisedPlatformWithTheRotorThroughIt() {
        assertTrue(at(11, 4, 11).is(DWMBlocks.TOYOTA_FLOOR_PLATE), "platform deck");
        assertTrue(at(11, 5, 11).is(DWMBlocks.SERIES_7_CONSOLE));
        assertTrue(at(11, 8, 11).is(Blocks.LIGHT));
        assertTrue(at(11, 9, 11).is(DWMBlocks.TIME_ROTOR_CROWN), "rotor crown: neck from the console rotor up to the ceiling");
        assertTrue(at(11, 10, 11).isAir() && at(11, 12, 11).isAir(), "no separate rotor column");
        assertTrue(at(11, 1, 11).is(DWMBlocks.TOYOTA_LED_STRIP) && at(11, 3, 11).is(DWMBlocks.TOYOTA_LED_STRIP),
                "rotor core runs down to the floor under the deck");
        assertTrue(at(11, 0, 11).is(DWMBlocks.TOYOTA_FLOOR_PLATE) || at(11, 0, 11).is(DWMBlocks.TOYOTA_FLOOR_GRILLE));
        assertTrue(at(11, 13, 11).is(DWMBlocks.TOYOTA_WALL_PANEL), "ceiling sits on the rotor crown");
    }

    @Test
    void wallsUseTheOriginalMergedWallBlocks() {
        // South wall, centre: trim, roundel/trace bands, LED strip, ring light or trace, wall panel.
        assertTrue(at(11, 1, 22).is(DWMBlocks.TOYOTA_COPPER_TRIM));
        assertTrue(at(11, 2, 22).is(DWMBlocks.TOYOTA_ROUNDEL));
        assertTrue(at(12, 2, 22).is(DWMBlocks.TOYOTA_CIRCUIT_PANEL_STRAIGHT));
        assertTrue(at(11, 5, 22).is(DWMBlocks.TOYOTA_ROUNDEL), "roundel band runs down to the lowered floor");
        assertTrue(at(11, 6, 22).is(DWMBlocks.TOYOTA_LED_STRIP));
        assertTrue(at(11, 7, 22).is(DWMBlocks.TOYOTA_COPPER_TRIM));
        assertTrue(at(11, 10, 22).is(DWMBlocks.TOYOTA_WALL_PANEL));
        assertTrue(at(11, 12, 22).is(DWMBlocks.TOYOTA_COPPER_TRIM));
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
        for (int y = 5; y <= 8; y++) {
            assertTrue(at(9, y, 1).is(DWMBlocks.TOYOTA_WALL_PANEL), "west jamb y" + y);
            assertTrue(at(13, y, 1).is(DWMBlocks.TOYOTA_WALL_PANEL), "east jamb y" + y);
        }
        for (int x = 10; x <= 12; x++) {
            assertTrue(at(x, 8, 1).is(DWMBlocks.TOYOTA_WALL_PANEL), "lintel x" + x);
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
                if (at(x, 4, z).is(DWMBlocks.TOYOTA_FLOOR_PLATE)) {
                    width++;
                }
            }
            assertEquals(3, width, "walkway width at z=" + z);
        }
    }

    @Test
    void upperRingIsFourWideAndStopsAtTheEntrance() {
        int width = 0;
        for (int z = 0; z < 23; z++) {
            if (at(11, 7, z).is(DWMBlocks.TOYOTA_FLOOR_PLATE) && ToyotaConsoleRoomTemplates.isRing(11, z)) {
                width++;
            }
        }
        assertEquals(4, width, "ring is four blocks wide on the south side");
        // North side: the entrance gap is not ring.
        for (int x = 8; x <= 14; x++) {
            assertTrue(!ToyotaConsoleRoomTemplates.isRing(x, 3), "gap at " + x);
        }
        assertTrue(at(2, 7, 11).is(DWMBlocks.TOYOTA_FLOOR_PLATE));
    }

    @Test
    void twelveArchRibsStandOnTheRing() {
        int ribs = 0;
        for (int z = 0; z < 23; z++) {
            for (int x = 0; x < 23; x++) {
                if (at(x, 8, z).is(DWMBlocks.TOYOTA_ARCH_RIB)) {
                    ribs++;
                    assertTrue(at(x, 10, z).is(DWMBlocks.TOYOTA_ARCH_RIB));
                    assertTrue(at(x, 11, z).is(DWMBlocks.TOYOTA_ARCH_RIB_TOP));
                    assertTrue(at(x, 7, z).is(DWMBlocks.TOYOTA_FLOOR_PLATE));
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
                if (at(x, 8, z).is(Blocks.BOOKSHELF)) {
                    shelves++;
                    assertTrue(ToyotaConsoleRoomTemplates.isRing(x, z));
                    assertTrue(at(x, 7, z).is(DWMBlocks.TOYOTA_FLOOR_PLATE));
                }
            }
        }
        assertTrue(shelves >= 6, "shelves: " + shelves);
        assertTrue(at(11, 9, 21).is(DWMBlocks.TOYOTA_CHALKBOARD));
    }

    @Test
    void stairsLinkFloorPlatformAndRing() {
        // Floor to platform (south), platform to ring (east and west), entrance walkway is level with the platform.
        // Vanilla stair FACING is the climb direction (the tall back on that side).
        for (int z = 17; z <= 20; z++) {
            BlockState stair = at(11, 21 - z, z);
            assertTrue(stair.is(DWMBlocks.TOYOTA_FLOOR_PLATE_STAIRS), "south stair z=" + z);
            assertEquals(Direction.NORTH, stair.getValue(HorizontalDirectionalBlock.FACING));
        }
        assertTrue(at(11, 1, 20).is(DWMBlocks.TOYOTA_FLOOR_PLATE_STAIRS), "bottom step meets the lowered floor");
        for (int x = 16; x <= 18; x++) {
            BlockState stair = at(x, x - 11, 11);
            assertTrue(stair.is(DWMBlocks.TOYOTA_FLOOR_PLATE_STAIRS), "east stair x=" + x);
            assertEquals(Direction.EAST, stair.getValue(HorizontalDirectionalBlock.FACING));
        }
        for (int x = 4; x <= 6; x++) {
            BlockState stair = at(x, 11 - x, 11);
            assertTrue(stair.is(DWMBlocks.TOYOTA_FLOOR_PLATE_STAIRS), "west stair x=" + x);
            assertEquals(Direction.WEST, stair.getValue(HorizontalDirectionalBlock.FACING));
        }
    }

    @Test
    void seatingStandsOnThePlatform() {
        assertTrue(at(7, 5, 8).is(DWMBlocks.TOYOTA_DESK));
        assertTrue(at(15, 5, 8).is(DWMBlocks.TOYOTA_DESK));
        assertTrue(at(7, 5, 14).is(DWMBlocks.TOYOTA_BENCH));
        assertTrue(at(15, 5, 14).is(DWMBlocks.TOYOTA_BENCH));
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

    @Test
    void pillarsAndRotorCoreMeetTheLoweredFloor() {
        // Every column under the deck runs from the lower floor (y 0) to the deck (y 4) without a gap.
        int pillars = 0;
        for (int z = 0; z < 23; z++) {
            for (int x = 0; x < 23; x++) {
                if (at(x, 3, z).is(DWMBlocks.TOYOTA_WALL_PANEL) && !ToyotaConsoleRoomTemplates.isWall(x, z)) {
                    pillars++;
                    for (int y = 1; y <= 3; y++) {
                        assertTrue(at(x, y, z).is(DWMBlocks.TOYOTA_WALL_PANEL), "pillar " + x + "," + y + "," + z);
                    }
                    assertTrue(at(x, 4, z).is(DWMBlocks.TOYOTA_FLOOR_PLATE));
                }
            }
        }
        assertTrue(pillars > 0);
        for (int y = 1; y <= 3; y++) {
            assertTrue(at(11, y, 11).is(DWMBlocks.TOYOTA_LED_STRIP), "rotor core y" + y);
        }
    }

    @Test
    void stairsAndWalkwayHaveHeadroomUnderTheRing() {
        // Two clear blocks above every stair tread and walkway cell, so the wider ring never caps a route.
        for (int z = 0; z < 23; z++) {
            for (int x = 0; x < 23; x++) {
                for (int y = 1; y < 12; y++) {
                    if (!at(x, y, z).is(DWMBlocks.TOYOTA_FLOOR_PLATE_STAIRS)) {
                        continue;
                    }
                    for (int h = 1; h <= 2; h++) {
                        BlockState above = at(x, y + h, z);
                        assertTrue(above.isAir() || above.is(DWMBlocks.TOYOTA_FLOOR_PLATE_STAIRS) || above.is(DWMBlocks.TOYOTA_RAILING),
                                "headroom over stair " + x + "," + y + "," + z + ": " + above);
                    }
                }
            }
        }
        for (int z = 2; z <= 5; z++) {
            for (int y = 5; y <= 7; y++) {
                assertTrue(at(11, y, z).isAir(), "walkway headroom z" + z + " y" + y);
            }
        }
    }
}
