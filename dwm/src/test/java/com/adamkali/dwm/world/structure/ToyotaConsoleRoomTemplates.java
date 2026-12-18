package com.adamkali.dwm.world.structure;

import com.adamkali.dwm.block.AbstractConsoleBlock;
import com.adamkali.dwm.block.DWMBlocks;
import com.adamkali.dwm.block.Series7InteriorDoorBlock;
import com.adamkali.dwm.block.TardisInteriorDoorBlock;
import com.adamkali.dwm.block.ToyotaChalkboardBlock;
import com.adamkali.dwm.block.ToyotaCircuitPanelBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Layout for {@code dwm:toyota_console_room}: the Series 7 console room, 23 x 20 x 23, round, entrance on the north
 * side. Three levels, after the show set:
 *
 * <ul>
 *   <li><b>Floor</b> (y 0, walk at y 1): plate with lit grilles, open under the platform.</li>
 *   <li><b>Console platform</b>: a hexagonal deck (y 3, walk at y 4) on pillars, lit rim. The Series 7 console stands
 *       on it at (11, 4, 11); its rotor column (8..12) rises to a tiered studded ceiling cone, and a lit core of hex
 *       panels shows under the deck. Desks and benches stand on the deck. A stair climbs to it from the south floor;
 *       the entrance stair arrives on its north edge.</li>
 *   <li><b>Ring platform</b> (y 6, walk at y 7): two cells wide, all round the room behind the arches, with a railing
 *       on the room side. It stops at the entrance: the 3 x 2 door bank at (10, 7, 1) opens onto a landing whose
 *       stair descends to the console platform. Stairs east and west climb from the console platform to the ring.
 *       Bookshelves and a chalkboard stand on the south arc of the ring.</li>
 * </ul>
 *
 * <p>Walls: teal hex panels (y 1..5), copper ledge (y 6), pale bays with roundels (y 7..14), a light row (y 15), dark
 * dome (y 16..18), ceiling (y 19). Twelve arch ribs stand on the ring in front of the bays.
 *
 * <p>Decor blocks are placed with {@code facing} opposite the way their decorated face points, as the blocks do when a
 * player places them. Regenerate the committed template with {@code ./gradlew generateStructureTemplates}.
 */
public final class ToyotaConsoleRoomTemplates {
    public static final String PATH = "toyota_console_room";

    public static final int SIZE_X = 23;
    public static final int SIZE_Y = 14;
    public static final int SIZE_Z = 23;
    public static final int CENTRE = 11;
    public static final int DECK_Y = 4;
    public static final int RING_Y = 7;
    public static final int CEILING_Y = SIZE_Y - 1;
    private static final int RIB_COUNT = 12;

    public static final BlockPos LOCAL_DOOR_ORIGIN = new BlockPos(10, 5, 1);
    public static final BlockPos LOCAL_ENTRANCE = new BlockPos(11, 5, 2);
    public static final BlockPos LOCAL_CONSOLE = new BlockPos(11, 5, 11);
    public static final BlockPos LOCAL_CONSOLE_LIGHT = new BlockPos(11, 8, 11);
    /** The rotor crown: a neck and three roundel rings, four blocks tall, from y9 up to the ceiling at y13. */
    public static final BlockPos LOCAL_CROWN = new BlockPos(11, 9, 11);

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

    private static boolean touches(int x, int z, java.util.function.BiPredicate<Integer, Integer> test) {
        for (Direction d : Direction.Plane.HORIZONTAL) {
            if (test.test(x + d.getStepX(), z + d.getStepZ())) {
                return true;
            }
        }
        return false;
    }

    /** Outer ring cell: inside, not wall, touching the wall. */
    static boolean isOuterRing(int x, int z) {
        return inside(x, z) && !isWall(x, z) && touches(x, z, ToyotaConsoleRoomTemplates::isWall);
    }

    /** Inner ring cell: touching the outer ring. */
    static boolean isInnerRing(int x, int z) {
        return inside(x, z) && !isWall(x, z) && !isOuterRing(x, z) && touches(x, z, ToyotaConsoleRoomTemplates::isOuterRing);
    }

    /** The north opening where the ring stops for the entrance. */
    static boolean isEntranceGap(int x, int z) {
        return z <= 4 && x >= 8 && x <= 14;
    }

    /** Third ring band: touching the inner ring. */
    static boolean isThirdRing(int x, int z) {
        return inside(x, z) && !isWall(x, z) && !isOuterRing(x, z) && !isInnerRing(x, z)
                && touches(x, z, ToyotaConsoleRoomTemplates::isInnerRing);
    }

    /** Innermost ring band: touching the third band (the ring is four cells wide). */
    static boolean isInnermostRing(int x, int z) {
        return inside(x, z) && !isWall(x, z) && !isOuterRing(x, z) && !isInnerRing(x, z) && !isThirdRing(x, z)
                && touches(x, z, ToyotaConsoleRoomTemplates::isThirdRing);
    }

    static boolean isRing(int x, int z) {
        return (isOuterRing(x, z) || isInnerRing(x, z) || isThirdRing(x, z) || isInnermostRing(x, z))
                && !isEntranceGap(x, z);
    }

    /** Hexagonal console deck: 11 wide at the centre row, 11 deep. */
    static boolean inDeck(int x, int z) {
        int dx = x - CENTRE;
        int dz = z - CENTRE;
        return Math.abs(dz) <= 5 && Math.abs(dx) + Math.abs(dz) / 2.0 <= 5.5;
    }

    private static boolean onDeckEdge(int x, int z) {
        return inDeck(x, z) && (!inDeck(x - 1, z) || !inDeck(x + 1, z) || !inDeck(x, z - 1) || !inDeck(x, z + 1));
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

    private static boolean nearStairMouth(int x, int z) {
        return z >= 9 && z <= 13 && (x <= 4 || x >= 18);
    }

    /** Outer ring cells that carry an arch rib: the cell nearest each of twelve evenly spaced bearings. */
    static Set<BlockPos> ribCells() {
        Set<BlockPos> ribs = new LinkedHashSet<>();
        for (int k = 0; k < RIB_COUNT; k++) {
            double angle = Math.toRadians(15 + 30.0 * k);
            BlockPos best = null;
            double bestScore = Double.MAX_VALUE;
            for (int z = 0; z < SIZE_Z; z++) {
                for (int x = 0; x < SIZE_X; x++) {
                    if (!isOuterRing(x, z) || isEntranceGap(x, z) || nearStairMouth(x, z) || (z <= 5 && x >= 7 && x <= 15)) {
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

    /** Outer ring cells on the south arc that hold bookshelves (ribs and the chalkboard column excluded). */
    static List<BlockPos> shelfCells(Set<BlockPos> ribs) {
        List<BlockPos> cells = new ArrayList<>();
        for (int z = 16; z < SIZE_Z; z++) {
            for (int x = 4; x <= 18; x++) {
                if (isOuterRing(x, z) && !ribs.contains(new BlockPos(x, 0, z)) && Math.abs(x - CENTRE) >= 1) {
                    cells.add(new BlockPos(x, 0, z));
                }
            }
        }
        return cells;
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
        placeEntrance(grid);
        placeShelves(grid, ribs);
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

    private static BlockState stairs(Direction climbing) {
        // Vanilla stairs FACING is the climb direction: the tall back is on that side (as when a player places them
        // while walking up).
        return DWMBlocks.TOYOTA_FLOOR_PLATE_STAIRS.defaultBlockState()
                .setValue(HorizontalDirectionalBlock.FACING, climbing);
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
            boolean grille = !wall && r2 <= 40 && ((dx + dz) & 1) == 0;
            return grille ? DWMBlocks.TOYOTA_FLOOR_GRILLE.defaultBlockState() : plate();
        }
        if (y == CEILING_Y) {
            return DWMBlocks.TOYOTA_WALL_PANEL.defaultBlockState();
        }
        if (wall) {
            return wallCell(x, y, z);
        }
        BlockState stair = stairCell(x, y, z);
        if (stair != null) {
            return stair;
        }
        if (isRing(x, z)) {
            return ringCell(x, y, z, ribs);
        }
        if (dx == 0 && dz == 0) {
            return axisCell(y);
        }
        if (inDeck(x, z)) {
            return deckCell(x, y, z);
        }
        return air();
    }

    private static BlockState axisCell(int y) {
        if (y >= 1 && y < DECK_Y) {
            return DWMBlocks.TOYOTA_LED_STRIP.defaultBlockState(); // rotor core under the deck
        }
        if (y == DECK_Y) {
            return plate();
        }
        if (y == LOCAL_CONSOLE.getY()) {
            return DWMBlocks.SERIES_7_CONSOLE.defaultBlockState().setValue(AbstractConsoleBlock.FACING, Direction.NORTH);
        }
        if (y == LOCAL_CROWN.getY()) {
            return DWMBlocks.TIME_ROTOR_CROWN.defaultBlockState();
        }
        if (y == LOCAL_CONSOLE_LIGHT.getY()) {
            return Blocks.LIGHT.defaultBlockState();
        }
        return air();
    }

    /** The console deck: plate rim on pillars, a grille ring round the rotor core, plate elsewhere. */
    private static BlockState deckCell(int x, int y, int z) {
        int dx = x - CENTRE;
        int dz = z - CENTRE;
        boolean edge = onDeckEdge(x, z);
        if (y == DECK_Y) {
            if (edge) {
                return plate();
            }
            return dx * dx + dz * dz <= 2 ? DWMBlocks.TOYOTA_FLOOR_GRILLE.defaultBlockState() : plate();
        }
        if (y >= 1 && y < DECK_Y && edge && ((dx + dz) & 1) == 0) {
            return panel(); // pillar
        }
        return air();
    }

    /** Stairs: floor to deck (south), deck to ring (east, west), entrance landing down to the deck (north). */
    private static BlockState stairCell(int x, int y, int z) {
        if (x >= 10 && x <= 12) {
            if (z >= 17 && z <= 20 && y == 21 - z) {
                return stairs(Direction.NORTH);
            }
        }
        if (z >= 10 && z <= 12) {
            if (x >= 16 && x <= 18 && y == x - 11) {
                return stairs(Direction.EAST);
            }
            if (x >= 4 && x <= 6 && y == 11 - x) {
                return stairs(Direction.WEST);
            }
        }
        return null;
    }

    private static BlockState panel() {
        return DWMBlocks.TOYOTA_WALL_PANEL.defaultBlockState();
    }

    private static BlockState trace(Direction face, boolean vertical) {
        return decor(DWMBlocks.TOYOTA_CIRCUIT_PANEL_STRAIGHT, face)
                .setValue(ToyotaCircuitPanelBlock.ROTATION, vertical ? 1 : 0);
    }

    /** The original wall bands (#386/#387 blocks): trim, roundels and traces, LED strip, ring lights. */
    private static BlockState wallCell(int x, int y, int z) {
        Direction inward = towardCentre(x, z);
        int u = inward.getAxis() == Direction.Axis.Z ? x : z;
        boolean doorFront = z <= 1 && x >= 9 && x <= 13;
        if (doorFront && y <= LOCAL_DOOR_ORIGIN.getY() + Series7InteriorDoorBlock.BANK_HEIGHT) {
            return panel();
        }
        if (y == 1 || y == RING_Y || y == CEILING_Y - 1) {
            return DWMBlocks.TOYOTA_COPPER_TRIM.defaultBlockState();
        }
        if (y >= 2 && y < RING_Y - 1) {
            return (u & 1) == 1 ? decor(DWMBlocks.TOYOTA_ROUNDEL, inward) : trace(inward, true);
        }
        if (y == RING_Y - 1) {
            return decor(DWMBlocks.TOYOTA_LED_STRIP, inward);
        }
        if (y == RING_Y + 2) {
            return (u - 5) % 3 == 0 ? decor(DWMBlocks.TOYOTA_RING_LIGHT, inward) : trace(inward, false);
        }
        return panel();
    }

    /** Ring cell: floor at y 6, ribs on the outer cells, a railing on cells that border open space. */
    private static BlockState ringCell(int x, int y, int z, Set<BlockPos> ribs) {
        boolean rib = ribs.contains(new BlockPos(x, 0, z));
        Direction face = towardCentre(x, z);
        if (y == RING_Y) {
            return plate();
        }
        if (rib && y >= RING_Y + 1 && y <= RING_Y + 3) {
            return decor(DWMBlocks.TOYOTA_ARCH_RIB, face);
        }
        if (rib && y == RING_Y + 4) {
            return decor(DWMBlocks.TOYOTA_ARCH_RIB_TOP, face);
        }
        if (y == RING_Y + 1 && !rib && bordersOpenSpace(x, z) && !stairMouth(x, z)) {
            return DWMBlocks.TOYOTA_RAILING.defaultBlockState();
        }
        return air();
    }

    private static boolean bordersOpenSpace(int x, int z) {
        return touches(x, z, (nx, nz) -> inside(nx, nz) && !isWall(nx, nz) && !isRing(nx, nz));
    }

    /** The ring cells where an east or west stair arrives stay open. */
    private static boolean stairMouth(int x, int z) {
        return z >= 10 && z <= 12 && (x <= 4 || x >= 18);
    }

    /** Door bank on a platform-level walkway from the deck, three blocks wide, in wall panel, with railings along its edges. */
    private static void placeEntrance(BlockState[][][] grid) {
        for (int x = 9; x <= 13; x++) {
            grid[DECK_Y][1][x] = plate(); // under the door frame
        }
        for (int z = 2; z <= 5; z++) {
            for (int x = 10; x <= 12; x++) {
                grid[DECK_Y][z][x] = plate(); // the walkway: three blocks wide
            }
            grid[DECK_Y + 1][z][10] = DWMBlocks.TOYOTA_RAILING.defaultBlockState();
            grid[DECK_Y + 1][z][12] = DWMBlocks.TOYOTA_RAILING.defaultBlockState();
        }
        Direction facing = Direction.SOUTH;
        for (int row = 0; row < Series7InteriorDoorBlock.BANK_HEIGHT; row++) {
            for (int slot = 0; slot < TardisInteriorDoorBlock.BANK_WIDTH; slot++) {
                BlockPos cell = TardisInteriorDoorBlock.cellPos(LOCAL_DOOR_ORIGIN, facing, row, slot);
                grid[cell.getY()][cell.getZ()][cell.getX()] =
                        Series7InteriorDoorBlock.cellState(DWMBlocks.SERIES_7_INTERIOR_DOOR, facing, row, slot, false);
            }
        }
        // The door's own model draws its mint portal frame (proud of the wall, top band over the bank);
        // the jambs and lintel around it are plain dark wall panel, as on the set.
        int lintel = LOCAL_DOOR_ORIGIN.getY() + Series7InteriorDoorBlock.BANK_HEIGHT;
        for (int y = LOCAL_DOOR_ORIGIN.getY(); y <= lintel; y++) {
            grid[y][1][9] = panel();
            grid[y][1][13] = panel();
        }
        for (int x = 10; x <= 12; x++) {
            grid[lintel][1][x] = panel();
        }
    }

    /** Bookshelves two high along the south arc of the ring, with a chalkboard over the middle shelf. */
    private static void placeShelves(BlockState[][][] grid, Set<BlockPos> ribs) {
        BlockState shelf = Blocks.BOOKSHELF.defaultBlockState();
        for (BlockPos cell : shelfCells(ribs)) {
            grid[RING_Y + 1][cell.getZ()][cell.getX()] = shelf;
            grid[RING_Y + 2][cell.getZ()][cell.getX()] = shelf;
        }
        // The chalkboard's back is against the wall: FACING points at the wall (south).
        grid[RING_Y + 2][21][CENTRE] = DWMBlocks.TOYOTA_CHALKBOARD.defaultBlockState()
                .setValue(ToyotaChalkboardBlock.FACING, Direction.SOUTH);
        grid[RING_Y + 1][21][CENTRE] = shelf;
    }

    /** A console desk and a bench on each flank of the deck, fronts toward the console. */
    private static void placeSeating(BlockState[][][] grid) {
        int y = DECK_Y + 1;
        grid[y][8][7] = decor(DWMBlocks.TOYOTA_DESK, Direction.EAST);
        grid[y][8][15] = decor(DWMBlocks.TOYOTA_DESK, Direction.WEST);
        grid[y][14][7] = decor(DWMBlocks.TOYOTA_BENCH, Direction.EAST);
        grid[y][14][15] = decor(DWMBlocks.TOYOTA_BENCH, Direction.WEST);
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
