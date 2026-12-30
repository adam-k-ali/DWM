package com.adamkali.dwm.tardis.interior;

import com.adamkali.dwm.MinecraftTestBootstrap;
import com.adamkali.dwm.tardis.interior.ars.ArsCell;
import com.adamkali.dwm.tardis.interior.ars.ArsConnector;
import com.adamkali.dwm.tardis.interior.ars.ArsGeometry;
import com.adamkali.dwm.tardis.interior.ars.ArsGrid;
import com.adamkali.dwm.tardis.logic.ArsLayoutLogic;
import com.adamkali.dwm.world.structure.ToyotaConsoleRoomTemplates;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ConsoleRoomTypeTest {
    @BeforeAll
    static void bootstrap() {
        MinecraftTestBootstrap.ensure();
    }

    @Test
    void toyotaPositionsMatchItsTemplate() {
        ConsoleRoomType toyota = ConsoleRoomType.TOYOTA;
        BlockPos origin = toyota.templateOrigin();
        assertEquals(new Vec3i(ToyotaConsoleRoomTemplates.SIZE_X, ToyotaConsoleRoomTemplates.SIZE_Y,
                ToyotaConsoleRoomTemplates.SIZE_Z), toyota.size());
        assertEquals(origin.offset(ToyotaConsoleRoomTemplates.LOCAL_DOOR_ORIGIN), toyota.doorOrigin());
        assertEquals(origin.offset(ToyotaConsoleRoomTemplates.LOCAL_ENTRANCE), toyota.entrance());
        assertEquals(origin.offset(ToyotaConsoleRoomTemplates.LOCAL_CONSOLE), toyota.console());
        assertEquals(origin.offset(ToyotaConsoleRoomTemplates.LOCAL_CONSOLE_LIGHT), toyota.consoleLight());
    }

    @Test
    void roomDoorwaysAndLobbiesFitTheReservedCells() {
        for (ConsoleRoomType room : ConsoleRoomType.values()) {
            assertRoomDoorwaysAndLobbiesFitTheReservedCells(room);
        }
    }

    private static void assertRoomDoorwaysAndLobbiesFitTheReservedCells(ConsoleRoomType room) {
        // Grid-local: the anchor sits at CONSOLE_ORIGIN.
        BoundingBox box = room.worldBox(ArsGrid.CONSOLE_ORIGIN);
        assertReserved(room, box);
        assertTrue(box.getYSpan() <= ArsGrid.MAX_PIECE_HEIGHT);
        List<ArsGeometry.RootEntrance> entrances = ArsGeometry.rootEntrances(room);
        assertEquals(room.rootConnectors().stream().map(ArsLayoutLogic.Link::of).toList(),
                entrances.stream().map(ArsGeometry.RootEntrance::link).toList());
        for (int i = 0; i < entrances.size(); i++) {
            ArsGeometry.RootEntrance entrance = entrances.get(i);
            ArsConnector root = room.rootConnectors().get(i);
            assertFalse(room.isReserved(root.cell().x(), root.cell().z()));
            assertTrue(room.isReserved(root.facingCell().x(), root.facingCell().z()));
            boolean east = i == 0;
            assertEquals(east ? box.maxX() : box.minX(), entrance.doorwayX());
            // Doorway, lobby and piece follow each other with no gap.
            int cellEdge = ArsGrid.cellMinBlockX(root.cell().x()) + (east ? 0 : ArsGrid.CELL_SIZE - 1);
            assertEquals(Math.abs(cellEdge - entrance.doorwayX()) - 1, entrance.lobbySizeX());
            if (entrance.hasLobby()) {
                assertReserved(room, entrance.lobbyBox());
                assertEquals(east ? entrance.doorwayX() + 1 : cellEdge + 1, entrance.lobbyMinX());
            }
        }
    }

    @Test
    void reservedCellsListEveryReservedCell() {
        assertEquals(6, ConsoleRoomType.FIRST_DOCTOR.reservedCells().size());
        assertEquals(9, ConsoleRoomType.TOYOTA.reservedCells().size());
        assertTrue(ConsoleRoomType.TOYOTA.reservedCells().contains(new ArsCell(5, 5)));
        for (ConsoleRoomType room : ConsoleRoomType.values()) {
            assertTrue(room.reservedCells().stream().allMatch(cell -> room.isReserved(cell.x(), cell.z())));
            assertEquals(room, ConsoleRoomType.byId(room.id()));
        }
    }

    @Test
    void changeAreaIsTheLargerRoomsCells() {
        BoundingBox area = ConsoleRoomChangeService.area(ConsoleRoomType.FIRST_DOCTOR, ConsoleRoomType.TOYOTA);
        assertEquals(new BoundingBox(24, 0, 24, 47, 15, 47), area);
        assertEquals(area, ConsoleRoomChangeService.area(ConsoleRoomType.TOYOTA, ConsoleRoomType.FIRST_DOCTOR));
    }

    private static void assertReserved(ConsoleRoomType room, BoundingBox box) {
        for (int x : new int[]{box.minX(), box.maxX()}) {
            for (int z : new int[]{box.minZ(), box.maxZ()}) {
                assertTrue(room.isReserved(Math.floorDiv(x, ArsGrid.CELL_SIZE), Math.floorDiv(z, ArsGrid.CELL_SIZE)),
                        room + " leaves its cells at " + x + ", " + z);
            }
        }
    }
}
