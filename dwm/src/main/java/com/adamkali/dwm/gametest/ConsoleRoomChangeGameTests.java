package com.adamkali.dwm.gametest;

import com.adamkali.dwm.block.DWMBlocks;
import com.adamkali.dwm.block.TardisInteriorDoorBlock;
import com.adamkali.dwm.block.entities.AbstractConsoleBlockEntity;
import com.adamkali.dwm.block.entities.TardisInteriorDoorBlockEntity;
import com.adamkali.dwm.tardis.data.TardisDataLoader;
import com.adamkali.dwm.tardis.data.model.ArsPlacedPiece;
import com.adamkali.dwm.tardis.data.model.TardisDataModel;
import com.adamkali.dwm.tardis.data.model.TardisTravelPhase;
import com.adamkali.dwm.tardis.interior.ConsoleRoomChangeService;
import com.adamkali.dwm.tardis.interior.ConsoleRoomType;
import com.adamkali.dwm.tardis.interior.FirstDoctorConsoleRoomPlacer;
import com.adamkali.dwm.tardis.interior.TardisInteriorService;
import com.adamkali.dwm.tardis.interior.TardisPlotAllocator;
import com.adamkali.dwm.tardis.interior.ars.ArsCell;
import com.adamkali.dwm.tardis.interior.ars.ArsGeometry;
import com.adamkali.dwm.tardis.interior.ars.ArsGrid;
import com.adamkali.dwm.tardis.interior.ars.ArsService;
import com.adamkali.dwm.tardis.logic.ArsLayoutLogic;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.AABB;

/** Server GameTests for changing a TARDIS's console room, at the TARDIS's plot anchor in the GameTest level. */
public class ConsoleRoomChangeGameTests {
    private static final String STRUCTURE = "fabric-gametest-api-v1:empty";

    private record Plot(ServerLevel level, BlockPos anchor, TardisDataModel model) {
        BlockState local(BlockPos pos) {
            return level.getBlockState(anchor.offset(pos));
        }

        ConsoleRoomChangeService.Result change(ConsoleRoomType to) {
            return ConsoleRoomChangeService.change(level, anchor, model.uuid, to);
        }

        void grow(String piece, int x, int z, int rotation) {
            ArsService.Result result = ArsService.grow(level, anchor, model.uuid,
                    Identifier.fromNamespaceAndPath("dwm", piece), x, z, rotation, true);
            check(result.success(), "grow " + piece + " refused: " + result.translationKey());
        }
    }

    @GameTest(structure = STRUCTURE)
    public void change_ToToyotaPlacesALinkedRoomAndWipesTheOldOne(GameTestHelper context) {
        Plot plot = plot(context);
        BlockPos chest = plot.anchor().offset(2, 1, 12);
        plot.level().setBlock(chest, Blocks.CHEST.defaultBlockState(), 3);
        ((ChestBlockEntity) plot.level().getBlockEntity(chest)).setItem(0, new ItemStack(Items.DIAMOND, 3));
        LivingEntity cow = EntityTypes.COW.create(plot.level(), EntitySpawnReason.COMMAND);
        BlockPos stand = plot.anchor().offset(3, 1, 12);
        cow.snapTo(stand.getX() + 0.5, stand.getY(), stand.getZ() + 0.5);
        plot.level().addFreshEntity(cow);
        ArmorStand armorStand = EntityTypes.ARMOR_STAND.create(plot.level(), EntitySpawnReason.COMMAND);
        armorStand.snapTo(stand.getX() + 0.5, stand.getY(), stand.getZ() + 0.5);
        plot.level().addFreshEntity(armorStand);

        ConsoleRoomChangeService.Result result = plot.change(ConsoleRoomType.TOYOTA);

        check(result.success(), "refused: " + result.translationKey());
        check(plot.model().getConsoleRoom() == ConsoleRoomType.TOYOTA, "type not set");
        String saved = readSave(plot.model());
        check(saved.contains("\"" + ConsoleRoomType.TOYOTA.id() + "\""), "type not saved to disk: " + saved);
        ConsoleRoomType toyota = ConsoleRoomType.TOYOTA;
        check(plot.local(toyota.console()).is(DWMBlocks.SERIES_7_CONSOLE), "console: " + plot.local(toyota.console()));
        check(plot.level().getBlockEntity(plot.anchor().offset(toyota.console())) instanceof AbstractConsoleBlockEntity console
                && plot.model().uuid.equals(console.getTardisId()), "console not linked");
        check(plot.level().getBlockEntity(plot.anchor().offset(toyota.doorOrigin())) instanceof TardisInteriorDoorBlockEntity door
                && plot.model().uuid.equals(door.getTardisId()), "doors not linked");
        check(plot.local(toyota.entrance()).isAir() && plot.local(toyota.entrance().above()).isAir(), "entrance blocked");
        check(!plot.local(toyota.entrance().below()).isAir(), "no floor at the entrance");
        // The First Doctor console stood inside the new room's space.
        check(!plot.local(ConsoleRoomType.FIRST_DOCTOR.console()).is(DWMBlocks.FIRST_DOCTOR_CONSOLE), "old console left");
        check(!plot.level().getBlockState(chest).is(Blocks.CHEST), "chest left");
        List<ItemEntity> items = plot.level().getEntitiesOfClass(ItemEntity.class,
                AABB.of(toyota.worldBox(plot.anchor())).inflate(4));
        check(items.isEmpty(), "dropped items: " + items);
        check(cow.isAlive() && cow.blockPosition().equals(plot.anchor().offset(toyota.entrance())),
                "cow at " + cow.blockPosition());
        check(armorStand.isRemoved(), "armour stand kept at " + armorStand.blockPosition());
        cow.discard();
        check(ConsoleRoomChangeService.ALREADY_KEY.equals(plot.change(ConsoleRoomType.TOYOTA).translationKey()),
                "a second change should be refused");
        context.succeed();
    }

    @GameTest(structure = STRUCTURE)
    public void change_KeepsWestRoomsJoinedAndGoesBackExactly(GameTestHelper context) {
        Plot plot = plot(context);
        plot.grow("corridor_straight", 2, 4, 1);
        Map<BlockPos, BlockState> before = snapshot(plot);

        check(plot.change(ConsoleRoomType.TOYOTA).success(), "change to Toyota refused");
        assertOpen(plot, ConsoleRoomType.TOYOTA, 1);
        // Two clear blocks just inside the doorway, on the lower floor.
        for (int y = 1; y <= 2; y++) {
            check(at(plot, 25, y, 35).isAir(), "blocked inside the west doorway: " + at(plot, 25, y, 35));
        }
        check(!at(plot, 25, 0, 35).isAir(), "no floor inside the west doorway");

        check(plot.change(ConsoleRoomType.FIRST_DOCTOR).success(), "change back refused");
        assertOpen(plot, ConsoleRoomType.FIRST_DOCTOR, 1);
        assertSame(before, snapshot(plot));
        context.succeed();
    }

    @GameTest(structure = STRUCTURE)
    public void change_RefusalsLeaveEverythingAsItWas(GameTestHelper context) {
        Plot plot = plot(context);
        plot.grow("corridor_straight", 5, 4, 1);
        Map<BlockPos, BlockState> before = snapshot(plot);
        assertRefused(plot, ConsoleRoomType.TOYOTA, ArsLayoutLogic.PIECE_IN_THE_WAY_KEY);
        plot.model().setTravelPhase(TardisTravelPhase.IN_FLIGHT);
        assertRefused(plot, ConsoleRoomType.TOYOTA, ArsService.IN_FLIGHT_KEY);
        plot.model().setTravelPhase(TardisTravelPhase.IDLE);
        check(plot.model().getConsoleRoom() == ConsoleRoomType.FIRST_DOCTOR, "type changed while refused");
        check(before.equals(snapshot(plot)), "blocks changed while refused");
        context.succeed();
    }

    @GameTest(structure = STRUCTURE)
    public void toyota_EastRootGrowsJettisonsAndBlocksGoingBack(GameTestHelper context) {
        Plot plot = plot(context);
        check(plot.change(ConsoleRoomType.TOYOTA).success(), "change refused");
        BoundingBox doorway = ArsGeometry.rootEntrances(ConsoleRoomType.TOYOTA).getFirst().consoleDoorwayBox();
        Map<BlockPos, BlockState> wall = new HashMap<>();
        BlockPos.betweenClosedStream(doorway).forEach(p -> wall.put(p.immutable(), at(plot, p.getX(), p.getY(), p.getZ())));

        plot.grow("corridor_straight", 6, 4, 1);
        assertOpen(plot, ConsoleRoomType.TOYOTA, 0);
        for (int z : new int[]{33, 38}) {
            check(!at(plot, 47, 2, z).isAir(), "lobby side wall missing at z " + z);
        }
        check(!at(plot, 47, 0, 35).isAir() && !at(plot, 47, 5, 35).isAir(), "lobby floor or ceiling missing");
        assertRefused(plot, ConsoleRoomType.FIRST_DOCTOR, ArsLayoutLogic.ROOM_WOULD_DISCONNECT_KEY);

        // A rebuild keeps the room type and the way out.
        check(TardisInteriorService.regenerateInterior(plot.level(), plot.anchor(), plot.model().uuid) != null, "rebuild failed");
        check(plot.local(ConsoleRoomType.TOYOTA.console()).is(DWMBlocks.SERIES_7_CONSOLE), "rebuild changed the room");
        assertOpen(plot, ConsoleRoomType.TOYOTA, 0);

        check(ArsService.jettison(plot.level(), plot.anchor(), plot.model().uuid, 6, 4).success(), "jettison refused");
        wall.forEach((p, state) -> check(state == at(plot, p.getX(), p.getY(), p.getZ()), "east wall not restored at " + p));
        check(at(plot, 47, 2, 33).isAir(), "lobby left behind");
        check(plot.change(ConsoleRoomType.FIRST_DOCTOR).success(), "change back refused");
        context.succeed();
    }

    /**
     * A cross on every cell touching the Toyota room, then all of them jettisoned. Crosses face the room on every
     * side, so anything placed or carved by the First Doctor room's geometry would change a block here.
     */
    @GameTest(structure = STRUCTURE)
    public void toyota_PiecesAllAroundOpenOnlyTheTwoDoorways(GameTestHelper context) {
        Plot plot = plot(context);
        check(plot.change(ConsoleRoomType.TOYOTA).success(), "change refused");
        BoundingBox all = new BoundingBox(16, 0, 16, 55, 15, 55);
        Map<BlockPos, BlockState> before = blocks(plot, all);
        for (int z = 3; z <= 5; z++) {
            for (int x = 3; x <= 5; x++) {
                ArsService.Result inside = ArsService.grow(plot.level(), plot.anchor(), plot.model().uuid,
                        Identifier.fromNamespaceAndPath("dwm", "corridor_cross"), x, z, 0, true);
                check(ArsLayoutLogic.RESERVED_KEY.equals(inside.translationKey()), "(" + x + ", " + z + "): " + inside);
            }
        }
        // East doorway first, then round the room to the west doorway's cell.
        int[][] ring = {{6, 4}, {6, 3}, {6, 2}, {5, 2}, {4, 2}, {3, 2}, {2, 2}, {2, 3}, {2, 4},
                {2, 5}, {2, 6}, {3, 6}, {4, 6}, {5, 6}, {6, 6}, {6, 5}};
        for (int[] cell : ring) {
            plot.grow("corridor_cross", cell[0], cell[1], 0);
        }
        assertOpen(plot, ConsoleRoomType.TOYOTA, 0);
        assertOpen(plot, ConsoleRoomType.TOYOTA, 1);
        List<BoundingBox> doorways = ArsGeometry.rootEntrances(ConsoleRoomType.TOYOTA).stream()
                .map(ArsGeometry.RootEntrance::consoleDoorwayBox).toList();
        blocks(plot, new BoundingBox(24, 0, 24, 46, 13, 46)).forEach((pos, state) -> {
            if (doorways.stream().noneMatch(box -> box.isInside(pos))) {
                check(state == before.get(pos), "room block " + pos + " was " + before.get(pos) + ", now " + state);
            }
        });
        // Faces of the room that are not doorways stay sealed.
        for (int[] cell : ring) {
            for (Direction side : Direction.Plane.HORIZONTAL) {
                ArsCell across = new ArsCell(cell[0], cell[1]).relative(side);
                if (ConsoleRoomType.TOYOTA.isReserved(across.x(), across.z()) && cell[1] != 4) {
                    BlockPos.betweenClosedStream(ArsGeometry.apertureBox(new ArsCell(cell[0], cell[1]), side))
                            .forEach(p -> check(!at(plot, p.getX(), p.getY(), p.getZ()).isAir(), "open onto the wall at " + p));
                }
            }
        }

        for (int i = ring.length - 1; i >= 0; i--) {
            ArsService.Result gone = ArsService.jettison(plot.level(), plot.anchor(), plot.model().uuid, ring[i][0], ring[i][1]);
            check(gone.success(), "jettison " + ring[i][0] + ", " + ring[i][1] + ": " + gone.translationKey());
        }
        blocks(plot, all).forEach((pos, state) -> check(state == before.get(pos),
                "after jettisoning, " + pos + " was " + before.get(pos) + ", now " + state));
        context.succeed();
    }

    /** Every rotation of every shipped piece, wherever it can join the east doorway, opens it onto a clear way through. */
    @GameTest(structure = STRUCTURE)
    public void toyota_EveryPieceThatFitsTheEastDoorwayJoinsIt(GameTestHelper context) {
        Plot plot = plot(context);
        check(plot.change(ConsoleRoomType.TOYOTA).success(), "change refused");
        var definitions = ArsService.definitions(plot.level());
        for (String name : List.of("corridor_dead_end", "corridor_straight", "corridor_corner", "corridor_t",
                "corridor_cross", "bedroom", "library", "ars_chamber")) {
            Identifier id = Identifier.fromNamespaceAndPath("dwm", name);
            int joined = 0;
            for (int rotation = 0; rotation < ArsGrid.ROTATION_COUNT; rotation++) {
                for (int z = 2; z <= 4; z++) {
                    ArsPlacedPiece piece = new ArsPlacedPiece(id.toString(), 6, z, rotation);
                    boolean fits = ArsLayoutLogic.canPlace(ConsoleRoomType.TOYOTA, List.of(), definitions, piece, 0, true)
                            == ArsLayoutLogic.PlaceResult.OK;
                    ArsService.Result grown = ArsService.grow(plot.level(), plot.anchor(), plot.model().uuid, id, 6, z, rotation, true);
                    check(grown.success() == fits, piece + ": " + grown.translationKey());
                    if (fits) {
                        joined++;
                        assertOpen(plot, ConsoleRoomType.TOYOTA, 0);
                        check(ArsService.jettison(plot.level(), plot.anchor(), plot.model().uuid, 6, z).success(), "jettison " + piece);
                    }
                }
            }
            check(joined > 0, name + " never joins the east doorway");
        }
        context.succeed();
    }

    @GameTest(structure = STRUCTURE)
    public void toyota_PiecesUseSeries7HallwaysAndKeepThemAfterAChange(GameTestHelper context) {
        Plot plot = plot(context);
        plot.grow("corridor_cross", 2, 4, 0);
        check(plot.change(ConsoleRoomType.TOYOTA).success(), "change to Toyota refused");
        plot.grow("corridor_cross", 1, 4, 0);
        plot.grow("corridor_straight", 1, 3, 0);
        check(plot.model().getArsPieces().stream().map(piece -> String.valueOf(piece.style)).toList()
                .equals(List.of("null", "toyota", "toyota")), "styles: " + plot.model().getArsPieces());
        // Jambs either side of the doorway between the old white corridor and the new one.
        check(!at(plot, 16, 2, 33).is(DWMBlocks.TOYOTA_HALL_DOOR_FRAME), "the old corridor changed: " + at(plot, 16, 2, 33));
        check(at(plot, 15, 2, 33).is(DWMBlocks.TOYOTA_HALL_DOOR_FRAME), "no frame: " + at(plot, 15, 2, 33));

        // Back in the First Doctor room, each piece is re-sealed in the style it was built with.
        check(plot.change(ConsoleRoomType.FIRST_DOCTOR).success(), "change back refused");
        check(ArsService.jettison(plot.level(), plot.anchor(), plot.model().uuid, 1, 3).success(), "jettison refused");
        BlockPos.betweenClosedStream(ArsGeometry.apertureBox(new ArsCell(1, 4), Direction.NORTH))
                .forEach(p -> check(at(plot, p.getX(), p.getY(), p.getZ()).is(DWMBlocks.TOYOTA_HALL_BULKHEAD), "not re-sealed at " + p));
        plot.grow("corridor_straight", 1, 3, 0);
        check(plot.model().getArsPieces().getLast().style == null && !at(plot, 9, 2, 31).is(DWMBlocks.TOYOTA_HALL_DOOR_FRAME),
                "First Doctor corridor: " + at(plot, 9, 2, 31));
        context.succeed();
    }

    /** A crash can keep the new room's blocks with the old room type, or the reverse: a rebuild must repair both. */
    @GameTest(structure = STRUCTURE)
    public void rebuild_ReplacesARoomThatDoesNotMatchTheSavedType(GameTestHelper context) {
        Plot plot = plot(context);
        plot.grow("corridor_straight", 2, 4, 1);
        Map<BlockPos, BlockState> firstDoctor = snapshot(plot);
        check(plot.change(ConsoleRoomType.TOYOTA).success(), "change refused");
        Map<BlockPos, BlockState> toyota = snapshot(plot);

        plot.model().setConsoleRoom(ConsoleRoomType.FIRST_DOCTOR);
        check(TardisInteriorService.regenerateInterior(plot.level(), plot.anchor(), plot.model().uuid) != null,
                "rebuild to First Doctor refused");
        assertSame(firstDoctor, snapshot(plot));

        plot.model().setConsoleRoom(ConsoleRoomType.TOYOTA);
        check(TardisInteriorService.regenerateInterior(plot.level(), plot.anchor(), plot.model().uuid) != null,
                "rebuild to Toyota refused");
        assertSame(toyota, snapshot(plot));
        context.succeed();
    }

    private static String readSave(TardisDataModel model) {
        try {
            return Files.readString(TardisDataLoader.tardisSaveDirectory.resolve(model.uuid + ".json"));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static void assertSame(Map<BlockPos, BlockState> expected, Map<BlockPos, BlockState> actual) {
        expected.forEach((pos, state) -> check(state == actual.get(pos),
                "grid-local " + pos + " was " + state + ", now " + actual.get(pos)));
    }

    private static Plot plot(GameTestHelper context) {
        TardisArsGameTests.redirectSaves(context);
        TardisDataModel model = TardisDataLoader.create();
        BlockPos anchor = TardisPlotAllocator.plotOrigin(model.uuid);
        FirstDoctorConsoleRoomPlacer.place(context.getLevel(), anchor, model.uuid);
        return new Plot(context.getLevel(), anchor, model);
    }

    private static BlockState at(Plot plot, int x, int y, int z) {
        return plot.level().getBlockState(ArsGrid.gridOrigin(plot.anchor()).offset(x, y, z));
    }

    /** The console doorway and the piece's own doorway of a root link are clear. */
    private static void assertOpen(Plot plot, ConsoleRoomType room, int root) {
        ArsGeometry.RootEntrance entrance = ArsGeometry.rootEntrances(room).get(root);
        for (BoundingBox box : List.of(entrance.consoleDoorwayBox(), ArsGeometry.doorwayBox(entrance.link()))) {
            BlockPos.betweenClosedStream(box).forEach(p -> check(at(plot, p.getX(), p.getY(), p.getZ()).isAir(),
                    room + " doorway blocked at grid-local " + p.immutable()));
        }
    }

    private static void assertRefused(Plot plot, ConsoleRoomType to, String key) {
        ConsoleRoomChangeService.Result result = plot.change(to);
        check(!result.success() && key.equals(result.translationKey()), "expected " + key + ", got " + result);
    }

    /** Every block of the console room cells and the root cells beside them. The doors' open state may differ. */
    private static Map<BlockPos, BlockState> snapshot(Plot plot) {
        Map<BlockPos, BlockState> states = new HashMap<>();
        BlockPos.betweenClosedStream(new BoundingBox(16, 0, 24, 55, 15, 47)).forEach(p -> {
            BlockState state = at(plot, p.getX(), p.getY(), p.getZ());
            states.put(p.immutable(), TardisInteriorDoorBlock.isDoor(state)
                    ? state.setValue(TardisInteriorDoorBlock.OPEN, false) : state);
        });
        return states;
    }

    private static Map<BlockPos, BlockState> blocks(Plot plot, BoundingBox box) {
        Map<BlockPos, BlockState> states = new HashMap<>();
        BlockPos.betweenClosedStream(box).forEach(p -> states.put(p.immutable(), at(plot, p.getX(), p.getY(), p.getZ())));
        return states;
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
