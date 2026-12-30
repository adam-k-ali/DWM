package com.adamkali.dwm.gametest;

import com.adamkali.dwm.block.DWMBlocks;
import com.adamkali.dwm.block.TardisInteriorDoorBlock;
import com.adamkali.dwm.block.entities.AbstractConsoleBlockEntity;
import com.adamkali.dwm.block.entities.TardisInteriorDoorBlockEntity;
import com.adamkali.dwm.tardis.data.TardisDataLoader;
import com.adamkali.dwm.tardis.data.model.TardisDataModel;
import com.adamkali.dwm.tardis.data.model.TardisTravelPhase;
import com.adamkali.dwm.tardis.interior.ConsoleRoomChangeService;
import com.adamkali.dwm.tardis.interior.ConsoleRoomType;
import com.adamkali.dwm.tardis.interior.FirstDoctorConsoleRoomPlacer;
import com.adamkali.dwm.tardis.interior.TardisInteriorService;
import com.adamkali.dwm.tardis.interior.TardisPlotAllocator;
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

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
