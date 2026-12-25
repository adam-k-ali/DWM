package com.adamkali.dwm.world.structure;

import com.adamkali.dwm.world.structure.ThalSettlementLayout.Cell;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Util;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Pure plan of a refuge around {@code (0, 0)}: a plaza with a warm pool, eight building slots around it and the
 * cavern that holds them. The shaft takes one of the four side slots, two Heatroot farms take corners, and homes
 * take the rest, apart from one side slot that is sometimes left open.
 */
public final class MondasianRefugeLayout {
    public static final int FARM_COUNT = 2;
    public static final int HOME_MIN = 4;
    public static final int HOME_MAX = 5;
    public static final int RESIDENTS_PER_HOME = 2;

    /** Distance from the centre to the outer wall of the furthest building. */
    public static final int BUILDING_BOUND = 12;
    /** Nothing of the cavern, its sealed shell included, reaches further than this from the centre. */
    public static final int CAVERN_BOUND = 26;
    /** Highest ceiling above the floor layer. */
    public static final int CAVERN_HEIGHT = 14;
    private static final int CAVERN_EDGE_HEIGHT = 4;
    private static final double CAVERN_RADIUS = 21.0;

    /** Inner and outer ring of the two-wide path, as distance from the centre along the larger axis. */
    private static final int PATH_INNER = 4;
    private static final int PATH_OUTER = 5;
    private static final int SIDE_SLOT = PATH_OUTER + 2;
    private static final int CORNER_SLOT = PATH_OUTER + 1;
    /** How far the lanes run out along the x axis to reach the corner doors. */
    private static final int LANE_END = 10;
    private static final double EMPTY_SLOT_CHANCE = 0.4;

    private MondasianRefugeLayout() {
    }

    /** Every frame faces the plaza or the lane beside it. */
    public record Layout(ThalFrame shaft, List<ThalFrame> homes, List<ThalFrame> farms) {
        public List<ThalFrame> buildings() {
            List<ThalFrame> all = new ArrayList<>(homes);
            all.addAll(farms);
            all.add(shaft);
            return all;
        }
    }

    public static Layout plan(long seed, Direction shaftSide) {
        RandomSource random = RandomSource.create(seed);
        List<ThalFrame> homes = new ArrayList<>();
        List<ThalFrame> farms = new ArrayList<>();

        List<Direction> sides = new ArrayList<>(Direction.Plane.HORIZONTAL.stream().filter(side -> side != shaftSide).toList());
        Util.shuffle(sides, random);
        if (random.nextDouble() < EMPTY_SLOT_CHANCE) {
            sides.removeLast();
        }
        for (Direction side : sides) {
            homes.add(sideFrame(side, RefugeHomePiece.WIDTH, RefugeHomePiece.DEPTH));
        }

        List<int[]> corners = new ArrayList<>(List.of(
                new int[]{1, 1}, new int[]{1, -1}, new int[]{-1, 1}, new int[]{-1, -1}));
        Util.shuffle(corners, random);
        for (int i = 0; i < corners.size(); i++) {
            int[] corner = corners.get(i);
            if (i < FARM_COUNT) {
                farms.add(cornerFrame(corner[0], corner[1], RefugeFarmPiece.SIZE, RefugeFarmPiece.SIZE));
            } else {
                homes.add(cornerFrame(corner[0], corner[1], RefugeHomePiece.WIDTH, RefugeHomePiece.DEPTH));
            }
        }
        return new Layout(shaftFrame(shaftSide), List.copyOf(homes), List.copyOf(farms));
    }

    public static ThalFrame shaftFrame(Direction side) {
        return sideFrame(side, RefugeShaftPiece.SIZE, RefugeShaftPiece.SIZE);
    }

    /** A building centred on one side of the plaza, its door facing the middle. */
    private static ThalFrame sideFrame(Direction side, int width, int depth) {
        int across = -(width / 2);
        int near = side.getAxisDirection() == Direction.AxisDirection.POSITIVE ? SIDE_SLOT : -SIDE_SLOT - depth + 1;
        return side.getAxis() == Direction.Axis.X
                ? new ThalFrame(near, across, width, depth, side.getOpposite())
                : new ThalFrame(across, near, width, depth, side.getOpposite());
    }

    /** A building diagonal to the plaza, its door on the lane that runs along the x axis. */
    private static ThalFrame cornerFrame(int signX, int signZ, int width, int depth) {
        int minX = signX > 0 ? CORNER_SLOT : -CORNER_SLOT - width + 1;
        int minZ = signZ > 0 ? CORNER_SLOT : -CORNER_SLOT - depth + 1;
        return new ThalFrame(minX, minZ, width, depth, signZ > 0 ? Direction.NORTH : Direction.SOUTH);
    }

    /** The two-wide ring round the plaza, the lanes to the corners and the cell in front of every door. */
    public static Set<Cell> pathCells(Layout layout) {
        Set<Cell> cells = new LinkedHashSet<>();
        for (int x = -LANE_END; x <= LANE_END; x++) {
            for (int z = -PATH_OUTER; z <= PATH_OUTER; z++) {
                int distance = Math.max(Math.abs(x), Math.abs(z));
                boolean ring = distance == PATH_INNER || distance == PATH_OUTER;
                boolean lane = Math.abs(z) >= PATH_INNER && Math.abs(x) >= PATH_INNER;
                if (ring || lane) {
                    cells.add(new Cell(x, z));
                }
            }
        }
        for (ThalFrame building : layout.buildings()) {
            cells.add(building.entranceCell());
        }
        return cells;
    }

    /** Cavern radius in the direction of {@code (dx, dz)}: a wavy circle that always clears the buildings. */
    public static double cavernRadius(long seed, int dx, int dz) {
        double angle = Math.atan2(dz, dx);
        double phase = (seed & 0xFFFF) / 65536.0 * Math.PI * 2.0;
        return CAVERN_RADIUS + 1.5 * Math.sin(3.0 * angle + phase) + Math.sin(5.0 * angle + 2.0 * phase);
    }

    /** Air above the floor layer at {@code (dx, dz)}, or 0 outside the cavern. */
    public static int cavernHeight(long seed, int dx, int dz) {
        double radius = cavernRadius(seed, dx, dz);
        double ratio = (dx * dx + dz * dz) / (radius * radius);
        if (ratio >= 1.0) {
            return 0;
        }
        double dome = CAVERN_EDGE_HEIGHT + (CAVERN_HEIGHT - CAVERN_EDGE_HEIGHT) * Math.sqrt(1.0 - ratio);
        // Bumps in the rock, only ever lowering the ceiling, so the dome doesn't look turned on a lathe.
        double phase = seed & 0xFF;
        double bump = Math.sin(dx * 0.9 + phase) * Math.cos(dz * 0.8 - phase) + Math.sin(dx * 0.37 - dz * 0.53 + phase);
        return (int) (dome - 0.9 * Math.abs(bump));
    }
}
