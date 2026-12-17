package com.adamkali.dwm.world.structure;

import com.adamkali.dwm.MinecraftTestBootstrap;
import com.adamkali.dwm.block.DWMBlocks;
import com.adamkali.dwm.block.TardisInteriorDoorBlock;
import com.adamkali.dwm.tardis.interior.TardisDimensions;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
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
        assertEquals(12, layout.sizeY());
        assertEquals(23, layout.sizeZ());
        assertEquals("toyota_console_room", TardisDimensions.TOYOTA_CONSOLE_ROOM_STRUCTURE_ID.getPath());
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
        assertTrue(at(11, 11, 11).is(DWMBlocks.TOYOTA_WALL_PANEL), "ceiling");
    }

    @Test
    void doorBankIsAFullThreeByTwoFacingSouthAndTheEntranceIsClear() {
        for (DoubleBlockHalf half : DoubleBlockHalf.values()) {
            for (int slot = 0; slot < TardisInteriorDoorBlock.BANK_WIDTH; slot++) {
                BlockPos cell = TardisInteriorDoorBlock.cellPos(
                        ToyotaConsoleRoomTemplates.LOCAL_DOOR_ORIGIN, Direction.SOUTH, half, slot);
                BlockState state = at(cell.getX(), cell.getY(), cell.getZ());
                assertTrue(state.is(DWMBlocks.TARDIS_INTERIOR_DOOR), cell.toString());
                assertEquals(slot, state.getValue(TardisInteriorDoorBlock.SLOT));
            }
        }
        BlockPos feet = ToyotaConsoleRoomTemplates.LOCAL_ENTRANCE;
        assertTrue(at(feet.getX(), feet.getY(), feet.getZ()).isAir());
        assertTrue(at(feet.getX(), feet.getY() + 1, feet.getZ()).isAir());
        assertTrue(at(feet.getX(), feet.getY() - 1, feet.getZ()).is(DWMBlocks.TOYOTA_FLOOR_PLATE)
                || at(feet.getX(), feet.getY() - 1, feet.getZ()).is(DWMBlocks.TOYOTA_FLOOR_GRILLE));
    }

    @Test
    void galleriesAreFloored_railed_andReachedByStairs() {
        for (int x : new int[]{1, 3, 19, 21}) {
            assertTrue(at(x, 3, 8).is(DWMBlocks.TOYOTA_FLOOR_PLATE));
            assertTrue(at(x, 4, 8).isAir());
            assertTrue(at(x, 1, 8).isAir(), "open space under the gallery");
        }
        assertTrue(at(5, 4, 8).is(DWMBlocks.TOYOTA_RAILING));
        assertTrue(at(17, 4, 8).is(DWMBlocks.TOYOTA_RAILING));
        for (int x : new int[]{2, 3, 4, 18, 19, 20}) {
            assertTrue(at(x, 4, 13).isAir(), "the stair mouth is not railed");
            assertTrue(at(x, 1, 16).is(DWMBlocks.TOYOTA_FLOOR_PLATE_STAIRS));
            assertTrue(at(x, 2, 15).is(DWMBlocks.TOYOTA_FLOOR_PLATE_STAIRS));
            assertTrue(at(x, 3, 14).is(DWMBlocks.TOYOTA_FLOOR_PLATE_STAIRS));
            // Headroom over each step.
            assertTrue(at(x, 2, 16).isAir() && at(x, 3, 16).isAir());
            assertTrue(at(x, 4, 15).isAir() && at(x, 5, 15).isAir());
            assertTrue(at(x, 5, 14).isAir() && at(x, 6, 14).isAir());
        }
    }

    @Test
    void roomIsMirrorSymmetricAcrossTheEastWestAxis() {
        for (int y = 0; y < layout.sizeY(); y++) {
            for (int z = 0; z < layout.sizeZ(); z++) {
                for (int x = 0; x <= 11; x++) {
                    BlockState west = at(x, y, z);
                    BlockState east = at(22 - x, y, z);
                    assertEquals(west.getBlock(), east.getBlock(),
                            "block mismatch at " + x + "," + y + "," + z);
                }
            }
        }
    }

    @Test
    void wallBandsFollowTheElevation() {
        // North flat, x 5..17: trim y1/y9, roundels in odd columns, LED strip y5, rings every third column on y7.
        assertTrue(at(7, 1, 0).is(DWMBlocks.TOYOTA_COPPER_TRIM));
        assertTrue(at(7, 9, 0).is(DWMBlocks.TOYOTA_COPPER_TRIM));
        assertTrue(at(7, 3, 0).is(DWMBlocks.TOYOTA_ROUNDEL));
        assertTrue(at(8, 3, 0).is(DWMBlocks.TOYOTA_CIRCUIT_PANEL_STRAIGHT));
        assertTrue(at(7, 5, 0).is(DWMBlocks.TOYOTA_LED_STRIP));
        assertTrue(at(8, 7, 0).is(DWMBlocks.TOYOTA_RING_LIGHT));
        assertTrue(at(9, 7, 0).is(DWMBlocks.TOYOTA_CIRCUIT_PANEL_STRAIGHT));
        // Door front: lintel at y3, roundel kept at (11, 4).
        assertTrue(at(11, 3, 0).is(DWMBlocks.TOYOTA_COPPER_TRIM));
        assertTrue(at(11, 4, 0).is(DWMBlocks.TOYOTA_ROUNDEL));
        // Decorated faces point into the room: roundel faces SOUTH on the north wall, so FACING is NORTH.
        assertEquals(Direction.NORTH, at(7, 3, 0).getValue(net.minecraft.world.level.block.HorizontalDirectionalBlock.FACING));
        // Diagonal walls carry circuit panels only.
        assertTrue(at(3, 5, 3).is(DWMBlocks.TOYOTA_CIRCUIT_PANEL_STRAIGHT) || at(3, 5, 3).isAir());
    }
}
