package com.adamkali.dwm.world.structure;

import com.adamkali.dwm.MinecraftTestBootstrap;
import com.adamkali.dwm.world.structure.MondasianRefugeLayout.Layout;
import com.adamkali.dwm.world.structure.ThalSettlementLayout.Cell;
import net.minecraft.core.Direction;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.List;
import java.util.OptionalInt;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.IntPredicate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MondasianRefugeLayoutTest {
    private static final int SEEDS = 200;

    @BeforeAll
    static void bootstrap() {
        MinecraftTestBootstrap.ensure();
    }

    private static void forEveryLayout(BiConsumer<String, Layout> check) {
        for (long seed = 0; seed < SEEDS; seed++) {
            for (Direction side : Direction.Plane.HORIZONTAL) {
                check.accept("seed " + seed + " shaft " + side, MondasianRefugeLayout.plan(seed, side));
            }
        }
    }

    @Test
    void everyRefugeHasHomesAndTwoFarms() {
        Set<Integer> homeCounts = new HashSet<>();
        forEveryLayout((name, layout) -> {
            assertEquals(MondasianRefugeLayout.FARM_COUNT, layout.farms().size(), name);
            homeCounts.add(layout.homes().size());
        });
        assertEquals(Set.of(MondasianRefugeLayout.HOME_MIN, MondasianRefugeLayout.HOME_MAX), homeCounts);
    }

    @Test
    void buildingsKeepClearOfEachOtherAndOfThePaths() {
        forEveryLayout((name, layout) -> {
            Set<Cell> used = new HashSet<>(MondasianRefugeLayout.pathCells(layout));
            for (ThalFrame building : layout.buildings()) {
                for (int x = building.minX(); x <= building.maxX(); x++) {
                    for (int z = building.minZ(); z <= building.maxZ(); z++) {
                        assertTrue(used.add(new Cell(x, z)), name + " overlaps at " + x + ", " + z);
                    }
                }
            }
        });
    }

    @Test
    void pathsJoinEveryDoor() {
        forEveryLayout((name, layout) -> {
            Set<Cell> paths = MondasianRefugeLayout.pathCells(layout);
            Set<Cell> reached = new HashSet<>();
            ArrayDeque<Cell> queue = new ArrayDeque<>(List.of(layout.shaft().entranceCell()));
            while (!queue.isEmpty()) {
                Cell cell = queue.poll();
                if (!paths.contains(cell) || !reached.add(cell)) {
                    continue;
                }
                for (Direction step : Direction.Plane.HORIZONTAL) {
                    queue.add(new Cell(cell.x() + step.getStepX(), cell.z() + step.getStepZ()));
                }
            }
            for (ThalFrame building : layout.buildings()) {
                assertTrue(reached.contains(building.entranceCell()), name + " cannot reach " + building);
            }
        });
    }

    @Test
    void theCavernHoldsEveryRoofAndStaysInsideItsBox() {
        for (long seed = 0; seed < 0x10000; seed += 257) {
            for (int angle = 0; angle < 360; angle++) {
                int dx = (int) Math.round(1000 * Math.cos(Math.toRadians(angle)));
                int dz = (int) Math.round(1000 * Math.sin(Math.toRadians(angle)));
                assertTrue(MondasianRefugeLayout.cavernRadius(seed, dx, dz) + 2 <= MondasianRefugeLayout.CAVERN_BOUND);
            }
            int bound = MondasianRefugeLayout.BUILDING_BOUND;
            for (int x = -bound; x <= bound; x++) {
                for (int z = -bound; z <= bound; z++) {
                    int height = MondasianRefugeLayout.cavernHeight(seed, x, z);
                    assertTrue(height >= 6 && height <= MondasianRefugeLayout.CAVERN_HEIGHT,
                            "height " + height + " at " + x + ", " + z + " seed " + seed);
                }
            }
        }
    }

    @Test
    void landingsNeverLeaveALongDropOrBlockTheFoot() {
        for (int depth = 20; depth <= 160; depth++) {
            List<Integer> landings = RefugeShaftPiece.landings(0, depth);
            int above = depth;
            for (int landing : landings) {
                assertEquals(RefugeShaftPiece.LANDING_SPACING, above - landing);
                above = landing;
            }
            assertTrue(above >= 5 && above < 5 + RefugeShaftPiece.LANDING_SPACING, "lowest landing at " + above);
        }
    }

    @Test
    void theLadderNeverHangsAcrossADoorway() {
        for (Direction plazaDoor : Direction.Plane.HORIZONTAL) {
            for (Direction exit : Direction.Plane.HORIZONTAL) {
                Direction wall = RefugeShaftPiece.ladderWall(plazaDoor, exit);
                assertFalse(wall == plazaDoor || wall == exit);
            }
        }
    }

    @Test
    void theHighestRoomyCaveFloorIsChosen() {
        // Air at 5..8 (four high), 20..22 (too low) and 30..40 (too close to the surface).
        IntPredicate air = y -> (y >= 5 && y <= 8) || (y >= 20 && y <= 22) || (y >= 30 && y <= 40);
        assertEquals(OptionalInt.of(4), MondasianRefugeStructure.highestCaveFloor(air, air.negate(), 0, 25));
        assertEquals(OptionalInt.of(29), MondasianRefugeStructure.highestCaveFloor(air, air.negate(), 0, 29));
        assertEquals(OptionalInt.empty(), MondasianRefugeStructure.highestCaveFloor(air, air.negate(), 10, 25));
        assertEquals(OptionalInt.empty(), MondasianRefugeStructure.highestCaveFloor(air, y -> false, 0, 29),
                "a lake is not a floor");
    }
}
