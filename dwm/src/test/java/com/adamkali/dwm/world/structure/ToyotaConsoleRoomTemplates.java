package com.adamkali.dwm.world.structure;

import com.adamkali.dwm.block.AbstractConsoleBlock;
import com.adamkali.dwm.block.DWMBlocks;
import com.adamkali.dwm.block.TardisInteriorDoorBlock;
import com.adamkali.dwm.block.ToyotaCircuitPanelBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Layout for {@code dwm:toyota_console_room}: the Series 7 console room in its Toyota look, 23 × 12 × 23, door on the
 * north wall facing south. The geometry follows the "Toyota console room" design plan (plan, wall bands, section):
 *
 * <ul>
 *   <li>Footprint: {@code |dx|, |dz| <= 11 and |dx| + |dz| <= 17} around the centre (11, 11): an octagon whose four
 *       flat walls are 13 long (coordinates 5..17) joined by sawtooth diagonals.</li>
 *   <li>y 0 floor (lit grilles on a checker near the dais), y 1 dais ({@code dx² + dz² <= 20}), y 11 ceiling.</li>
 *   <li>Console at (11, 2, 11), console light at (11, 5, 11), time rotor column controller at (11, 6, 11).</li>
 *   <li>Galleries at x 1..5 and 17..21, z 6..13, floor y 3, rails on the room side and the open ends, with stairs
 *       at x 2..4 and 18..20, z 16 to 14.</li>
 *   <li>Door bank origin (10, 1, 1), slots running east; entrance (11, 1, 2).</li>
 * </ul>
 *
 * <p>Decor blocks are placed with {@code facing} opposite the way their decorated face points, as the blocks do when a
 * player places them. Regenerate the committed template with {@code ./gradlew generateStructureTemplates}.
 */
public final class ToyotaConsoleRoomTemplates {
    public static final String PATH = "toyota_console_room";

    public static final int SIZE_X = 23;
    public static final int SIZE_Y = 12;
    public static final int SIZE_Z = 23;
    public static final int CENTRE = 11;

    public static final BlockPos LOCAL_DOOR_ORIGIN = new BlockPos(10, 1, 1);
    public static final BlockPos LOCAL_ENTRANCE = new BlockPos(11, 1, 2);
    public static final BlockPos LOCAL_CONSOLE = new BlockPos(11, 2, 11);
    public static final BlockPos LOCAL_CONSOLE_LIGHT = new BlockPos(11, 5, 11);
    public static final BlockPos LOCAL_ROTOR = new BlockPos(11, 6, 11);

    private static final int CEILING_Y = SIZE_Y - 1;
    private static final int GALLERY_Y = 3;

    private ToyotaConsoleRoomTemplates() {
    }

    public static List<TemplateLayout> all() {
        return List.of(consoleRoom());
    }

    /** True for cells inside the octagonal footprint (walls included). */
    static boolean inside(int x, int z) {
        int dx = x - CENTRE;
        int dz = z - CENTRE;
        return Math.abs(dx) <= 11 && Math.abs(dz) <= 11 && Math.abs(dx) + Math.abs(dz) <= 17;
    }

    static boolean isWall(int x, int z) {
        return inside(x, z)
                && (!inside(x - 1, z) || !inside(x + 1, z) || !inside(x, z - 1) || !inside(x, z + 1));
    }

    static boolean isGalleryColumn(int x) {
        return (x >= 1 && x <= 5) || (x >= 17 && x <= 21);
    }

    static boolean isStairColumn(int x) {
        return (x >= 2 && x <= 4) || (x >= 18 && x <= 20);
    }

    static TemplateLayout consoleRoom() {
        BlockState[][][] grid = new BlockState[SIZE_Y][SIZE_Z][SIZE_X];
        for (int y = 0; y < SIZE_Y; y++) {
            for (int z = 0; z < SIZE_Z; z++) {
                for (int x = 0; x < SIZE_X; x++) {
                    grid[y][z][x] = cell(x, y, z);
                }
            }
        }
        placeDoorBank(grid);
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
        symbols.forEach((state, symbol) -> builder.legend(symbol, state));
        for (int y = 0; y < SIZE_Y; y++) {
            String[] rows = new String[SIZE_Z];
            for (int z = 0; z < SIZE_Z; z++) {
                rows[z] = new String(chars[y][z]);
            }
            builder.layer(rows);
        }
        return builder.build();
    }

    private static BlockState air() {
        return Blocks.AIR.defaultBlockState();
    }

    private static BlockState plate() {
        return DWMBlocks.TOYOTA_FLOOR_PLATE.defaultBlockState();
    }

    private static BlockState panel() {
        return DWMBlocks.TOYOTA_WALL_PANEL.defaultBlockState();
    }

    /** A decor block whose decorated face points {@code face} (into the room). */
    private static BlockState decor(net.minecraft.world.level.block.Block block, Direction face) {
        return block.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, face.getOpposite());
    }

    private static BlockState trace(Direction face, boolean vertical) {
        return decor(DWMBlocks.TOYOTA_CIRCUIT_PANEL_STRAIGHT, face)
                .setValue(ToyotaCircuitPanelBlock.ROTATION, vertical ? 1 : 0);
    }

    private static BlockState cell(int x, int y, int z) {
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
            return panel();
        }
        if (wall) {
            return wallCell(x, y, z);
        }

        if (x == CENTRE && z == CENTRE) {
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
            return air();
        }
        if (y == 1 && r2 <= 20) {
            return plate();
        }

        boolean galleryCell = isGalleryColumn(x) && z >= 6 && z <= 13;
        if (galleryCell && y == GALLERY_Y) {
            return plate();
        }
        if (galleryCell && y == GALLERY_Y + 1 && isRailCell(x, z)) {
            return DWMBlocks.TOYOTA_RAILING.defaultBlockState();
        }
        if (isStairColumn(x) && z >= 14 && z <= 16 && y == 1 + (16 - z)) {
            // Walkers climb north toward the gallery; vanilla stairs face away from the climb.
            return DWMBlocks.TOYOTA_FLOOR_PLATE_STAIRS.defaultBlockState()
                    .setValue(HorizontalDirectionalBlock.FACING, Direction.SOUTH);
        }
        return air();
    }

    /** Rails run along the room-side edge of each gallery and close its open ends, except where stairs arrive. */
    private static boolean isRailCell(int x, int z) {
        return x == 5 || x == 17 || z == 6 || (z == 13 && !isStairColumn(x));
    }

    private static Direction inward(int x, int z) {
        if (z == 0) {
            return Direction.SOUTH;
        }
        if (z == SIZE_Z - 1) {
            return Direction.NORTH;
        }
        if (x == 0) {
            return Direction.EAST;
        }
        if (x == SIZE_X - 1) {
            return Direction.WEST;
        }
        return null;
    }

    private static BlockState wallCell(int x, int y, int z) {
        Direction inward = inward(x, z);
        if (inward == null) {
            return diagonalCell(x, z);
        }
        boolean northSouth = inward.getAxis() == Direction.Axis.Z;
        int u = northSouth ? x : z;

        boolean doorFront = z == 0 && x >= 10 && x <= 12;
        if (doorFront && y <= 2) {
            return panel();
        }
        if (doorFront && y == 3) {
            return DWMBlocks.TOYOTA_COPPER_TRIM.defaultBlockState();
        }
        // Under a gallery the roundel band is cut by the floor at y 3: traces below, a roundel row at y 4.
        boolean underGallery = !northSouth && z >= 6 && z <= 13 && (y == 2 || y == GALLERY_Y);
        if (underGallery) {
            return trace(inward, true);
        }
        if (y == 1 || y == 9) {
            return DWMBlocks.TOYOTA_COPPER_TRIM.defaultBlockState();
        }
        if (y >= 2 && y <= 4) {
            return (u & 1) == 1
                    ? decor(DWMBlocks.TOYOTA_ROUNDEL, inward)
                    : trace(inward, true);
        }
        if (y == 5) {
            return decor(DWMBlocks.TOYOTA_LED_STRIP, inward);
        }
        if (y == 7) {
            return (u - 5) % 3 == 0
                    ? decor(DWMBlocks.TOYOTA_RING_LIGHT, inward)
                    : trace(inward, false);
        }
        return panel();
    }

    /** Sawtooth diagonal: circuit panels only, facing an open room neighbour (east/west preferred). */
    private static BlockState diagonalCell(int x, int z) {
        Direction[] preference = {Direction.EAST, Direction.WEST, Direction.SOUTH, Direction.NORTH};
        for (Direction d : preference) {
            int nx = x + d.getStepX();
            int nz = z + d.getStepZ();
            if (inside(nx, nz) && !isWall(nx, nz)) {
                return trace(d, true);
            }
        }
        for (Direction d : preference) {
            if (inside(x + d.getStepX(), z + d.getStepZ())) {
                return trace(d, true);
            }
        }
        throw new IllegalStateException("isolated wall cell at " + x + "," + z);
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
