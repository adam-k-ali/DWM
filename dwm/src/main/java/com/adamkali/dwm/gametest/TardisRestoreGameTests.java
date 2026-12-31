package com.adamkali.dwm.gametest;

import com.adamkali.dwm.block.DWMBlocks;
import com.adamkali.dwm.block.entities.TardisBlockEntity;
import com.adamkali.dwm.item.DWMItems;
import com.adamkali.dwm.tardis.data.TardisDataLoader;
import com.adamkali.dwm.tardis.data.model.TardisDataModel;
import com.adamkali.dwm.tardis.data.model.TardisTravelPhase;
import com.adamkali.dwm.tardis.interior.ConsoleRoomType;
import com.adamkali.dwm.tardis.interior.FirstDoctorConsoleRoomPlacer;
import com.adamkali.dwm.tardis.interior.TardisPlotAllocator;
import com.adamkali.dwm.tardis.logic.TardisRestoreLogic;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

public class TardisRestoreGameTests {
    private static final BlockPos SHELL = new BlockPos(1, 2, 1);
    private static final BlockPos LANDING = new BlockPos(4, 2, 4);

    @GameTest(structure = "fabric-gametest-api-v1:empty")
    public void brokenShell_RestoresSameTardisAndKeepsInterior(GameTestHelper context) {
        TardisDataModel model = placeTardis(context);
        var owner = model.ownerUuid;

        context.setBlock(SHELL, Blocks.AIR);
        model.cloaked = true;
        expect(TardisRestoreLogic.Result.RESTORED, restoreAtLanding(context, model));

        TardisBlockEntity restored = shellAt(context, LANDING);
        if (!model.uuid.equals(restored.getTardisIdOrNull()) || !owner.equals(model.ownerUuid)) {
            throw new AssertionError("Restored shell must keep identity and owner");
        }
        if (model.cloaked || model.exteriorX != context.absolutePos(LANDING).getX()) {
            throw new AssertionError("Expected an uncloaked shell recorded at the new position");
        }
        // The GameTest server has no TARDIS dimension, so check what stops the interior being rebuilt.
        BlockPos entrance = TardisPlotAllocator.plotOrigin(model.uuid)
                .offset(FirstDoctorConsoleRoomPlacer.LOCAL_ENTRANCE);
        if (!restored.isInteriorGenerated() || !entrance.equals(restored.getInteriorEntrance())) {
            throw new AssertionError("Restored shell must point at the existing interior");
        }
        context.succeed();
    }

    @GameTest(structure = "fabric-gametest-api-v1:empty")
    public void brokenShell_PointsAtTheEntranceOfItsOwnConsoleRoom(GameTestHelper context) {
        TardisDataModel model = placeTardis(context);
        model.setConsoleRoom(ConsoleRoomType.TOYOTA);
        context.setBlock(SHELL, Blocks.AIR);
        expect(TardisRestoreLogic.Result.RESTORED, restoreAtLanding(context, model));

        BlockPos entrance = TardisPlotAllocator.plotOrigin(model.uuid).offset(ConsoleRoomType.TOYOTA.entrance());
        BlockPos recorded = shellAt(context, LANDING).getInteriorEntrance();
        if (!entrance.equals(recorded)) {
            throw new AssertionError("Expected the Toyota entrance " + entrance + ", got " + recorded);
        }
        context.succeed();
    }

    @GameTest(structure = "fabric-gametest-api-v1:empty")
    public void intactShell_IsNotDuplicated(GameTestHelper context) {
        TardisDataModel model = placeTardis(context);
        prepareLanding(context);

        expect(TardisRestoreLogic.Result.PRESENT, restoreAtLanding(context, model));

        context.assertBlockNotPresent(DWMBlocks.TARDIS_BLOCK, LANDING);
        context.succeed();
    }

    @GameTest(structure = "fabric-gametest-api-v1:empty")
    public void strandedFlightWithoutShell_IsRestored(GameTestHelper context) {
        TardisDataModel model = placeTardis(context);
        context.setBlock(SHELL, Blocks.AIR);
        model.setTravelPhase(TardisTravelPhase.IN_FLIGHT);

        expect(TardisRestoreLogic.Result.RESTORED, restoreAtLanding(context, model));

        expectIdle(model);
        context.assertBlockPresent(DWMBlocks.TARDIS_BLOCK, LANDING);
        context.succeed();
    }

    @GameTest(structure = "fabric-gametest-api-v1:empty")
    public void strandedDematerialiseWithShell_IsReset(GameTestHelper context) {
        TardisDataModel model = placeTardis(context);
        prepareLanding(context);
        model.setTravelPhase(TardisTravelPhase.DEMATERIALISING);

        expect(TardisRestoreLogic.Result.RESET, restoreAtLanding(context, model));

        expectIdle(model);
        context.assertBlockPresent(DWMBlocks.TARDIS_BLOCK, SHELL);
        context.assertBlockNotPresent(DWMBlocks.TARDIS_BLOCK, LANDING);
        context.succeed();
    }

    @GameTest(structure = "fabric-gametest-api-v1:empty")
    public void stattenheimRemote_RestoresBrokenShell(GameTestHelper context) {
        TardisDataModel model = placeTardis(context);
        context.setBlock(SHELL, Blocks.AIR);
        prepareLanding(context);

        Player player = context.makeMockPlayer(GameType.SURVIVAL);
        model.setOwner(player.getUUID());
        player.setShiftKeyDown(true);
        BlockPos landing = context.absolutePos(LANDING);
        player.setPos(landing.getX() + 0.5, landing.getY(), landing.getZ() + 2.5);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(DWMItems.STATTENHEIM_REMOTE));
        BlockPos ground = landing.below();
        DWMItems.STATTENHEIM_REMOTE.useOn(new UseOnContext(
                player,
                InteractionHand.MAIN_HAND,
                new BlockHitResult(Vec3.atCenterOf(ground), Direction.UP, ground, false)
        ));

        expectIdle(model);
        context.assertBlockPresent(DWMBlocks.TARDIS_BLOCK, LANDING);
        context.succeed();
    }

    @GameTest(structure = "fabric-gametest-api-v1:empty")
    public void restoreCommand_PlacesOwnShellInFrontOfPlayer(GameTestHelper context) {
        TardisDataModel model = placeTardis(context);
        context.setBlock(SHELL, Blocks.AIR);
        prepareLanding(context);

        ServerPlayer player = context.makeMockServerPlayerInLevel();
        model.setOwner(player.getUUID());
        BlockPos stand = context.absolutePos(LANDING.north(2));
        // Yaw 0 faces south, towards the landing two blocks ahead.
        player.snapTo(stand.getX() + 0.5, stand.getY(), stand.getZ() + 0.5, 0.0f, 0.0f);

        context.getLevel().getServer().getCommands()
                .performPrefixedCommand(player.createCommandSourceStack(), "tardis restore");

        context.assertBlockPresent(DWMBlocks.TARDIS_BLOCK, LANDING);
        context.getLevel().getServer().getPlayerList().remove(player);
        context.succeed();
    }

    /** An owned TARDIS standing at {@link #SHELL}. */
    private static TardisDataModel placeTardis(GameTestHelper context) {
        TardisDataLoader.tardisSaveDirectory = context.getLevel().getServer()
                .getWorldPath(LevelResource.ROOT)
                .resolve("gametest_tardis_data");
        context.setBlock(SHELL.below(), Blocks.STONE);
        context.setBlock(SHELL, DWMBlocks.TARDIS_BLOCK);
        TardisDataModel model = TardisDataLoader.get(shellAt(context, SHELL).getTardisId());
        if (model == null) {
            throw new AssertionError("Expected TARDIS data model");
        }
        BlockPos pos = context.absolutePos(SHELL);
        model.setExteriorLocation(
                context.getLevel().dimension().identifier().toString(),
                pos.getX(),
                pos.getY(),
                pos.getZ(),
                0
        );
        model.setOwner(java.util.UUID.randomUUID());
        return model;
    }

    /** Floor and clearance for a shell at {@link #LANDING} with its door facing south or north. */
    private static void prepareLanding(GameTestHelper context) {
        for (BlockPos column : new BlockPos[] {LANDING, LANDING.north(), LANDING.south()}) {
            context.setBlock(column.below(), Blocks.STONE);
            context.setBlock(column, Blocks.AIR);
            context.setBlock(column.above(), Blocks.AIR);
        }
    }

    private static TardisRestoreLogic.Result restoreAtLanding(GameTestHelper context, TardisDataModel model) {
        prepareLanding(context);
        return TardisRestoreLogic.restore(
                context.getLevel().getServer(),
                model,
                context.getLevel(),
                context.absolutePos(LANDING),
                Direction.SOUTH
        );
    }

    private static TardisBlockEntity shellAt(GameTestHelper context, BlockPos relative) {
        if (context.getLevel().getBlockEntity(context.absolutePos(relative)) instanceof TardisBlockEntity shell) {
            return shell;
        }
        throw new AssertionError("Expected a TARDIS block entity at " + relative);
    }

    private static void expect(TardisRestoreLogic.Result expected, TardisRestoreLogic.Result actual) {
        if (actual != expected) {
            throw new AssertionError("Expected " + expected + ", got " + actual);
        }
    }

    private static void expectIdle(TardisDataModel model) {
        if (model.getTravelPhase() != TardisTravelPhase.IDLE) {
            throw new AssertionError("Expected IDLE, got " + model.getTravelPhase());
        }
    }
}
