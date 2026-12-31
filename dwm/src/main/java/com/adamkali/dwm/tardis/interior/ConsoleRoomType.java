package com.adamkali.dwm.tardis.interior;

import com.adamkali.dwm.tardis.data.TardisDataLoader;
import com.adamkali.dwm.tardis.data.model.TardisDataModel;
import com.adamkali.dwm.tardis.interior.ars.ArsCell;
import com.adamkali.dwm.tardis.interior.ars.ArsConnector;
import com.adamkali.dwm.tardis.interior.ars.ArsGrid;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.core.Vec3i;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import org.jetbrains.annotations.Nullable;

/**
 * The console rooms a TARDIS interior can have: which structure template is placed, where its doors, entrance and
 * console are, and which ARS grid cells it takes up. Every position is <b>anchor-local</b> (relative to
 * {@link TardisPlotAllocator#plotOrigin}), so a room whose template does not start at the anchor needs no special
 * handling by callers. Each TARDIS saves its type by {@link #id} ({@link TardisDataModel#getConsoleRoom}).
 */
public enum ConsoleRoomType {
    FIRST_DOCTOR(
            "first_doctor",
            TardisDimensions.CONSOLE_ROOM_STRUCTURE_ID,
            BlockPos.ZERO,
            new Vec3i(FirstDoctorConsoleRoomLayout.SIZE_X, FirstDoctorConsoleRoomLayout.SIZE_Y, FirstDoctorConsoleRoomLayout.SIZE_Z),
            FirstDoctorConsoleRoomLayout.LOCAL_DOOR_ORIGIN,
            2,
            FirstDoctorConsoleRoomLayout.LOCAL_ENTRANCE,
            FirstDoctorConsoleRoomLayout.LOCAL_CONSOLE,
            ArsGrid.RESERVED_MAX_X,
            ArsGrid.ROOT_CONNECTORS
    ),
    /**
     * The Series 7 room. Its template starts three blocks north-west of the anchor, on the corner of cell (3, 3), so
     * the west doorway stays where the First Doctor room has it and only one more column of cells, x = 5, is taken.
     */
    TOYOTA(
            "toyota",
            TardisDimensions.TOYOTA_CONSOLE_ROOM_STRUCTURE_ID,
            new BlockPos(-3, 0, -3),
            new Vec3i(23, 14, 23),
            new BlockPos(7, 5, -2),
            3,
            new BlockPos(8, 5, -1),
            new BlockPos(8, 5, 8),
            5,
            List.of(new ArsConnector(new ArsCell(6, 4), Direction.WEST), ArsGrid.WEST_ROOT)
    );

    private final String id;
    private final Identifier structure;
    private final BlockPos templateOrigin;
    private final Vec3i size;
    private final BlockPos doorOrigin;
    private final int doorHeight;
    private final BlockPos entrance;
    private final BlockPos console;
    private final int reservedMaxX;
    private final List<ArsConnector> rootConnectors;

    ConsoleRoomType(
            String id,
            Identifier structure,
            BlockPos templateOrigin,
            Vec3i size,
            BlockPos doorOrigin,
            int doorHeight,
            BlockPos entrance,
            BlockPos console,
            int reservedMaxX,
            List<ArsConnector> rootConnectors
    ) {
        this.id = id;
        this.structure = structure;
        this.templateOrigin = templateOrigin;
        this.size = size;
        this.doorOrigin = doorOrigin;
        this.doorHeight = doorHeight;
        this.entrance = entrance;
        this.console = console;
        this.reservedMaxX = reservedMaxX;
        this.rootConnectors = rootConnectors;
    }

    /** The type saved for {@code tardisId}; {@link #FIRST_DOCTOR} when the TARDIS is unknown. */
    public static ConsoleRoomType of(@Nullable UUID tardisId) {
        TardisDataModel model = TardisDataLoader.get(tardisId);
        return model == null ? FIRST_DOCTOR : model.getConsoleRoom();
    }

    /** The type with this id, or {@code null}. */
    public static @Nullable ConsoleRoomType byId(@Nullable String id) {
        for (ConsoleRoomType type : values()) {
            if (type.id.equals(id)) {
                return type;
            }
        }
        return null;
    }

    /** Stable id used in saves, packets and commands. */
    public String id() {
        return id;
    }

    /** Translation key of the display name. */
    public String nameKey() {
        return "dwm.console_room." + id;
    }

    public Identifier structure() {
        return structure;
    }

    /** Min corner of the structure template. */
    public BlockPos templateOrigin() {
        return templateOrigin;
    }

    public Vec3i size() {
        return size;
    }

    /** Origin cell of the interior door bank (lowest row, slot 0). The doors face south into the room. */
    public BlockPos doorOrigin() {
        return doorOrigin;
    }

    /** Rows in the interior door bank. */
    public int doorHeight() {
        return doorHeight;
    }

    /** Where players stand after entering (feet). */
    public BlockPos entrance() {
        return entrance;
    }

    public BlockPos console() {
        return console;
    }

    /** The light block above the console, whose light shows that the room has been lit. */
    public BlockPos consoleLight() {
        return console.above(3);
    }

    /** World box of the room for the plot anchored at {@code anchor}. */
    public BoundingBox worldBox(BlockPos anchor) {
        BlockPos min = anchor.offset(templateOrigin);
        return new BoundingBox(
                min.getX(), min.getY(), min.getZ(),
                min.getX() + size.getX() - 1, min.getY() + size.getY() - 1, min.getZ() + size.getZ() - 1);
    }

    /** Inclusive chunk bounds {@code [minChunkX, maxChunkX, minChunkZ, maxChunkZ]} of {@link #worldBox}. */
    public int[] chunkBounds(BlockPos anchor) {
        BoundingBox box = worldBox(anchor);
        return new int[]{
                SectionPos.blockToSectionCoord(box.minX()),
                SectionPos.blockToSectionCoord(box.maxX()),
                SectionPos.blockToSectionCoord(box.minZ()),
                SectionPos.blockToSectionCoord(box.maxZ())
        };
    }

    /** Whether an ARS cell belongs to this room, so no piece may stand on it. */
    public boolean isReserved(int cellX, int cellZ) {
        return cellX >= ArsGrid.RESERVED_MIN_X && cellX <= reservedMaxX
                && cellZ >= ArsGrid.RESERVED_MIN_Z && cellZ <= ArsGrid.RESERVED_MAX_Z;
    }

    public Set<ArsCell> reservedCells() {
        Set<ArsCell> cells = new HashSet<>();
        for (int x = ArsGrid.RESERVED_MIN_X; x <= reservedMaxX; x++) {
            for (int z = ArsGrid.RESERVED_MIN_Z; z <= ArsGrid.RESERVED_MAX_Z; z++) {
                cells.add(new ArsCell(x, z));
            }
        }
        return cells;
    }

    /** Every face where this room joins the ARS grid (east first). A piece connector on one opens it. */
    public List<ArsConnector> rootConnectors() {
        return rootConnectors;
    }
}
