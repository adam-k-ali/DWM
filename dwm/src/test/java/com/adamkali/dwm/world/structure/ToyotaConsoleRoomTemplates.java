package com.adamkali.dwm.world.structure;

import com.adamkali.dwm.block.AbstractConsoleBlock;
import com.adamkali.dwm.block.DWMBlocks;
import com.adamkali.dwm.block.TardisInteriorDoorBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Layout for {@code dwm:toyota_console_room}: the Series 7 console room, 23 x 16 x 23, round, door on the north
 * wall. Built from the Series 7 set stills:
 *
 * <ul>
 *   <li>Footprint: a circle of radius 11.5 around (11, 11). The outer ring of cells (W) is the wall, the next ring
 *       (V) is a one-wide walkway at y 5 behind the arches, with a railing on its room side.</li>
 *   <li>Lower wall y 1..4: teal hex panels, every fourth one lit. y 5: copper ledge.</li>
 *   <li>Upper wall y 6..11: pale panels with a pale roundel row at y 8; y 12 white light row; y 13..14 dark dome;
 *       y 15 ceiling.</li>
 *   <li>Twelve arch ribs stand on the walkway (y 6..11, crown at y 12) in front of the pale bays.</li>
 *   <li>Floor y 0 plate with lit grilles; hexagonal dais at y 1 with a lit rim; Series 7 console at (11, 2, 11),
 *       its light at (11, 5, 11), rotor column controller at (11, 6, 11), and a tiered studded ceiling cone
 *       (y 11..14) over the shaft.</li>
 *   <li>Entrance: 3 x 2 door bank at (10, 1, 1), in a pale door frame (jambs and lintel); entrance (11, 1, 2).</li>
 *   <li>Stairs east and west (x 16..20 and 6..2, z 10..12) climb to the walkway; a console desk and a bench stand
 *       on each flank of the dais.</li>
 * </ul>
 *
 * <p>Decor blocks are placed with {@code facing} opposite the way their decorated face points, as the blocks do when a
 * player places them. Regenerate the committed template with {@code ./gradlew generateStructureTemplates}.
 */
public final class ToyotaConsoleRoomTemplates {
    public static final String PATH = "toyota_console_room";

    public static final int SIZE_X = 23;
    public static final int SIZE_Y = 16;
    public static final int SIZE_Z = 23;
    public static final int CENTRE = 11;
    public static final int WALKWAY_Y = 5;
    public static final int CEILING_Y = SIZE_Y - 1;
    private static final int RIB_COUNT = 12;

    public static final BlockPos LOCAL_DOOR_ORIGIN = new BlockPos(10, 1, 1);
    public static final BlockPos LOCAL_ENTRANCE = new BlockPos(11, 1, 2);
    public static final BlockPos LOCAL_CONSOLE = new BlockPos(11, 2, 11);
    public static final BlockPos LOCAL_CONSOLE_LIGHT = new BlockPos(11, 5, 11);
    public static final BlockPos LOCAL_ROTOR = new BlockPos(11, 6, 11);

    private ToyotaConsoleRoomTemplates() {
    }

    public static List<TemplateLayout> all() {
        return List.of(consoleRoom());
    }

    /** True for cells inside the circular footprint (wall included). */
    static boolean inside(int x, int z) {
        int dx = x - CENTRE;
        int dz = z - CENTRE;
        return dx * dx + dz * dz <= 132;
    }

    static boolean isWall(int x, int z) {
        return inside(x, z) && (!inside(x - 1, z) || !inside(x + 1, z) || !inside(x, z - 1) || !inside(x, z + 1));
    }

    /** Walkway ring: inside, not wall, and touching a wall cell. */
    static boolean isWalkway(int x, int z) {
        if (!inside(x, z) || isWall(x, z)) {
            return false;
        }
        for (Direction d : Direction.Plane.HORIZONTAL) {
            if (isWall(x + d.getStepX(), z + d.getStepZ())) {
                return true;
            }
        }
        return false;
    }

    static boolean isRoomFloor(int x, int z) {
        return inside(x, z) && !isWall(x, z) && !isWalkway(x, z);
    }

    /** Stair runs: east x 16..20 (climbing east), west x 2..6 (climbing west), z 10..12. */
    static boolean isStairCell(int x, int z) {
        return z >= 10 && z <= 12 && ((x >= 16 && x <= 20) || (x >= 2 && x <= 6));
    }

    private static boolean inHexDais(int dx, int dz) {
        return Math.abs(dz) <= 4 && Math.abs(dx) + Math.abs(dz) / 2.0 <= 4.5;
    }

    private static boolean onDaisRim(int dx, int dz) {
        return Math.abs(dz) == 4 || Math.abs(dx) + Math.abs(dz) / 2.0 > 3.5;
    }

    /** The horizontal direction from a cell toward the room centre, along its dominant axis. */
    static Direction towardCentre(int x, int z) {
        int dx = CENTRE - x;
        int dz = CENTRE - z;
        if (Math.abs(dx) >= Math.abs(dz)) {
            return dx > 0 ? Direction.EAST : Direction.WEST;
        }
        return dz > 0 ? Direction.SOUTH : Direction.NORTH;
    }

    /** Walkway cells that carry an arch rib: the cell nearest each of twelve evenly spaced bearings. */
    static Set<BlockPos> ribCells() {
        Set<BlockPos> ribs = new LinkedHashSet<>();
        for (int k = 0; k < RIB_COUNT; k++) {
            double angle = Math.toRadians(15 + 30.0 * k);
            BlockPos best = null;
            double bestScore = Double.MAX_VALUE;
            for (int z = 0; z < SIZE_Z; z++) {
                for (int x = 0; x < SIZE_X; x++) {
                    if (!isWalkway(x, z) || isStairCell(x, z) || isNearStair(x, z) || nearDoor(x, z)) {
                        continue;
                    }
                    double a = Math.atan2(z - CENTRE, x - CENTRE);
                    double diff = Math.abs(Math.atan2(Math.sin(a - angle), Math.cos(a - angle)));
                    double score = diff * 100 + Math.hypot(x - CENTRE, z - CENTRE) * 0.001;
                    if (score < bestScore) {
                        bestScore = score;
                        best = new BlockPos(x, 0, z);
                    }
                }
            }
            ribs.add(best);
        }
        return ribs;
    }

    private static boolean nearDoor(int x, int z) {
        return z <= 2 && x >= 8 && x <= 14;
    }

    private static boolean isNearStair(int x, int z) {
        return z >= 9 && z <= 13 && (x <= 2 || x >= 20);
    }

    static TemplateLayout consoleRoom() {
        BlockState[][][] grid = new BlockState[SIZE_Y][SIZE_Z][SIZE_X];
        Set<BlockPos> ribs = ribCells();
        for (int y = 0; y < SIZE_Y; y++) {
            for (int z = 0; z < SIZE_Z; z++) {
                for (int x = 0; x < SIZE_X; x++) {
                    grid[y][z][x] = cell(x, y, z, ribs);
                }
            }
        }
        placeDoorBank(grid);
        placeDoorFrame(grid);
        placeSeating(grid);
        connectRailings(grid);

        // One legend character per distinct state, assigned in first-seen order so the output is deterministic.
        Map<BlockState, Character> symbols = new LinkedHashMap<>();
        char[][][] chars = new char[SIZE_Y][SIZE_Z][SIZE_X];
        char next = 'A';
        for (int y = 0; y < SIZE_Y; y++) {
            for (int z = 0; z < SIZE_Z; z++) {
                for (int x = 0; x < SIZE_X; x++) {
                    BlockState state = grid[y][z][x];
                    Character symbol = symbols.get(state);
                    if (symbol == null) {
                        symbol = next++;
                        symbols.put(state, symbol);
                    }
                    chars[y][z][x] = symbol;
                }
            }
        }
        TemplateLayout.Builder builder = TemplateLayout.builder(PATH);
        symbols.forEach((state, symbol) -> builder.legend(symbol, state, blockEntityNbt(state)));
        for (int y = 0; y < SIZE_Y; y++) {
            String[] rows = new String[SIZE_Z];
            for (int z = 0; z < SIZE_Z; z++) {
                rows[z] = new String(chars[y][z]);
            }
            builder.layer(rows);
        }
        return builder.build();
    }

    /** The room's rotor is turquoise, as on the show set; the colour is plain block entity data on the column. */
    private static CompoundTag blockEntityNbt(BlockState state) {
        String id;
        if (state.is(DWMBlocks.TIME_ROTOR_COLUMN)) {
            id = "dwm:time_rotor_column";
        } else if (state.is(DWMBlocks.SERIES_7_CONSOLE)) {
            id = "dwm:series_7_console"; // the console hands its colour to the column on every display refresh
        } else {
            return null;
        }
        CompoundTag tag = new CompoundTag();
        tag.putString("id", id);
        tag.putString("rotor_colour", "turquoise");
        return tag;
    }

    private static BlockState air() {
        return Blocks.AIR.defaultBlockState();
    }

    private static BlockState plate() {
        return DWMBlocks.TOYOTA_FLOOR_PLATE.defaultBlockState();
    }

    /** A decor block whose decorated face points {@code face} (into the room). */
    private static BlockState decor(Block block, Direction face) {
        return block.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, face.getOpposite());
    }

    private static BlockState cell(int x, int y, int z, Set<BlockPos> ribs) {
        if (!inside(x, z)) {
            return air();
        }
        int dx = x - CENTRE;
        int dz = z - CENTRE;
        int r2 = dx * dx + dz * dz;
        boolean wall = isWall(x, z);

        if (y == 0) {
            boolean grille = !wall && r2 <= 30 && ((dx + dz) & 1) == 0;
            return grille ? DWMBlocks.TOYOTA_FLOOR_GRILLE.defaultBlockState() : plate();
        }
        if (y == CEILING_Y) {
            return DWMBlocks.TOYOTA_WALL_PANEL.defaultBlockState();
        }
        if (wall) {
            return wallCell(x, y, z);
        }
        if (isWalkway(x, z)) {
            return walkwayCell(x, y, z, ribs);
        }

        if (dx == 0 && dz == 0) {
            return axisCell(y);
        }
        BlockState cone = coneCell(dx, dz, y);
        if (cone != null) {
            return cone;
        }
        if (y == 1 && inHexDais(dx, dz)) {
            return onDaisRim(dx, dz) ? DWMBlocks.TOYOTA_DAIS_RIM.defaultBlockState() : plate();
        }
        if (isStairCell(x, z)) {
            return stairCell(x, y);
        }
        return air();
    }

    private static BlockState axisCell(int y) {
        if (y == 1) {
            return plate();
        }
        if (y == LOCAL_CONSOLE.getY()) {
            return DWMBlocks.SERIES_7_CONSOLE.defaultBlockState().setValue(AbstractConsoleBlock.FACING, Direction.NORTH);
        }
        if (y == LOCAL_CONSOLE_LIGHT.getY()) {
            return Blocks.LIGHT.defaultBlockState();
        }
        if (y == LOCAL_ROTOR.getY()) {
            return DWMBlocks.TIME_ROTOR_COLUMN.defaultBlockState();
        }
        if (y >= 11 && y <= 14) {
            return DWMBlocks.TOYOTA_CEILING_RING.defaultBlockState();
        }
        return air();
    }

    /** Tiered studded cone over the rotor: widest at y 13. Null outside it. */
    private static BlockState coneCell(int dx, int dz, int y) {
        int r2 = dx * dx + dz * dz;
        int limit = switch (y) {
            case 11 -> 4;
            case 12 -> 9;
            case 13 -> 13;
            case 14 -> 4;
            default -> -1;
        };
        return limit >= 0 && r2 <= limit ? DWMBlocks.TOYOTA_CEILING_RING.defaultBlockState() : null;
    }

    private static BlockState stairCell(int x, int y) {
        boolean east = x >= 16;
        int step = east ? x - 15 : 7 - x;
        if (y != step) {
            return air();
        }
        // Stairs face away from the climb: climbing east means facing west.
        return DWMBlocks.TOYOTA_FLOOR_PLATE_STAIRS.defaultBlockState()
                .setValue(HorizontalDirectionalBlock.FACING, east ? Direction.WEST : Direction.EAST);
    }

    private static BlockState wallCell(int x, int y, int z) {
        Direction face = towardCentre(x, z);
        int dx = x - CENTRE;
        int dz = z - CENTRE;
        if (y <= 4) {
            boolean lit = ((Math.abs(dx) + Math.abs(dz)) & 3) == 0 && y >= 2 && y <= 3;
            return (lit ? DWMBlocks.TOYOTA_HEX_PANEL_LIT : DWMBlocks.TOYOTA_HEX_PANEL).defaultBlockState();
        }
        if (y == 5) {
            return DWMBlocks.TOYOTA_COPPER_TRIM.defaultBlockState();
        }
        if (y == 8 && ((x + z) & 1) == 0) {
            return decor(DWMBlocks.TOYOTA_PALE_ROUNDEL, face);
        }
        if (y >= 6 && y <= 11) {
            return DWMBlocks.TOYOTA_PALE_PANEL.defaultBlockState();
        }
        if (y == 12) {
            return decor(DWMBlocks.TOYOTA_LIGHT_ROW, face);
        }
        return DWMBlocks.TOYOTA_WALL_PANEL.defaultBlockState();
    }

    /** Walkway ring: a floor at y 5, ribs standing on it, and a railing on the room side. */
    private static BlockState walkwayCell(int x, int y, int z, Set<BlockPos> ribs) {
        boolean rib = ribs.contains(new BlockPos(x, 0, z));
        Direction face = towardCentre(x, z);
        if (y == WALKWAY_Y) {
            return plate();
        }
        if (rib && y >= 6 && y <= 11) {
            return decor(DWMBlocks.TOYOTA_ARCH_RIB, face);
        }
        if (rib && y == 12) {
            return decor(DWMBlocks.TOYOTA_ARCH_RIB_TOP, face);
        }
        if (y == WALKWAY_Y + 1 && !rib && hasRoomNeighbour(x, z) && !stairMouth(x, z)) {
            return DWMBlocks.TOYOTA_RAILING.defaultBlockState();
        }
        return air();
    }

    private static boolean hasRoomNeighbour(int x, int z) {
        for (Direction d : Direction.Plane.HORIZONTAL) {
            if (isRoomFloor(x + d.getStepX(), z + d.getStepZ())) {
                return true;
            }
        }
        return false;
    }

    /** The walkway cells where a stair arrives stay open. */
    private static boolean stairMouth(int x, int z) {
        return z >= 10 && z <= 12 && (x <= 1 || x >= 21);
    }

    private static void placeDoorBank(BlockState[][][] grid) {
        Direction facing = Direction.SOUTH;
        for (DoubleBlockHalf half : DoubleBlockHalf.values()) {
            for (int slot = 0; slot < TardisInteriorDoorBlock.BANK_WIDTH; slot++) {
                BlockPos cell = TardisInteriorDoorBlock.cellPos(LOCAL_DOOR_ORIGIN, facing, half, slot);
                grid[cell.getY()][cell.getZ()][cell.getX()] =
                        TardisInteriorDoorBlock.bankCellState(facing, half, slot, false);
            }
        }
    }

    /** Pale frame around the door bank: jambs at x 9 and 13 (y 1..3) and a lintel above it (y 3). */
    private static void placeDoorFrame(BlockState[][][] grid) {
        BlockState frame = decor(DWMBlocks.TOYOTA_DOOR_FRAME, Direction.SOUTH);
        for (int y = 1; y <= 3; y++) {
            grid[y][1][9] = frame;
            grid[y][1][13] = frame;
        }
        for (int x = 10; x <= 12; x++) {
            grid[3][1][x] = frame;
        }
    }

    /** A console desk and a bench on each flank of the dais, fronts toward the console. */
    private static void placeSeating(BlockState[][][] grid) {
        grid[1][8][6] = decor(DWMBlocks.TOYOTA_DESK, Direction.EAST);
        grid[1][8][16] = decor(DWMBlocks.TOYOTA_DESK, Direction.WEST);
        grid[1][14][6] = decor(DWMBlocks.TOYOTA_BENCH, Direction.EAST);
        grid[1][14][16] = decor(DWMBlocks.TOYOTA_BENCH, Direction.WEST);
    }

    /** Connects each railing to railings beside it, so the template matches what vanilla bars would settle to. */
    private static void connectRailings(BlockState[][][] grid) {
        for (int y = 0; y < SIZE_Y; y++) {
            for (int z = 0; z < SIZE_Z; z++) {
                for (int x = 0; x < SIZE_X; x++) {
                    if (!grid[y][z][x].is(DWMBlocks.TOYOTA_RAILING)) {
                        continue;
                    }
                    BlockState state = grid[y][z][x];
                    for (Direction d : Direction.Plane.HORIZONTAL) {
                        int nx = x + d.getStepX();
                        int nz = z + d.getStepZ();
                        if (nx >= 0 && nx < SIZE_X && nz >= 0 && nz < SIZE_Z
                                && grid[y][nz][nx].is(DWMBlocks.TOYOTA_RAILING)) {
                            state = state.setValue(IronBarsBlock.PROPERTY_BY_DIRECTION.get(d), true);
                        }
                    }
                    grid[y][z][x] = state;
                }
            }
        }
    }
}
