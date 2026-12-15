package com.adamkali.dwm.gametest;

import com.adamkali.dwm.block.AbstractConsoleBlock;
import com.adamkali.dwm.block.DWMBlocks;
import com.adamkali.dwm.block.FirstDoctorConsoleControls.LookTarget;
import com.adamkali.dwm.block.Series7ConsoleControls;
import com.adamkali.dwm.block.entities.Series7ConsoleBlockEntity;
import com.adamkali.dwm.block.entities.TimeRotorColumnBlockEntity;
import com.adamkali.dwm.entity.ConsoleControlInteractionEntity;
import com.adamkali.dwm.tardis.data.TardisDataLoader;
import com.adamkali.dwm.tardis.data.model.TardisDataModel;
import com.adamkali.dwm.tardis.interior.FirstDoctorConsoleRoomLayout;
import com.adamkali.dwm.tardis.interior.TardisDimensions;
import com.adamkali.dwm.tardis.interior.TardisPlotAllocator;
import com.adamkali.dwm.tardis.logic.FirstDoctorConsoleSync;
import com.adamkali.dwm.tardis.logic.RotorColour;
import java.util.List;
import java.util.UUID;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.phys.AABB;

/** The Series 7 console in a world: its controls, the shared sync finding it, and the rotor colour handoff. */
public class Series7ConsoleGameTests {

    @GameTest(structure = "fabric-gametest-api-v1:empty")
    public void series7ConsoleSpawnsOneControlEntityPerControlOnItsOwnLayout(GameTestHelper context) {
        BlockPos rel = new BlockPos(2, 2, 2);
        BlockPos abs = context.absolutePos(rel);
        context.setBlock(rel, DWMBlocks.SERIES_7_CONSOLE.defaultBlockState()
                .setValue(AbstractConsoleBlock.FACING, Direction.EAST));
        if (!(context.getLevel().getBlockEntity(abs) instanceof Series7ConsoleBlockEntity)) {
            throw new AssertionError("Expected Series7ConsoleBlockEntity");
        }

        context.runAtTickTime(1, () -> {
            List<ConsoleControlInteractionEntity> controls = context.getLevel().getEntitiesOfClass(
                    ConsoleControlInteractionEntity.class,
                    new AABB(abs).inflate(2.5),
                    entity -> entity.isBoundTo(abs));
            if (controls.size() != LookTarget.interactiveValues().length) {
                throw new AssertionError("Expected " + LookTarget.interactiveValues().length
                        + " control entities, got " + controls.size());
            }
            for (ConsoleControlInteractionEntity control : controls) {
                var pose = Series7ConsoleControls.interactionPose(control.getLookTarget(), abs, Direction.EAST);
                if (pose == null || pose.aabb().getCenter().distanceTo(control.getBoundingBox().getCenter()) > 0.01) {
                    throw new AssertionError("Control " + control.getLookTarget()
                            + " is not at its Series 7 pose: " + control.getBoundingBox());
                }
            }
            context.succeed();
        });
    }

    @GameTest(structure = "fabric-gametest-api-v1:empty")
    public void syncFromModelFindsASeries7ConsoleInTheInteriorPlot(GameTestHelper context) {
        var server = context.getLevel().getServer();
        TardisDataLoader.tardisSaveDirectory = server.getWorldPath(LevelResource.ROOT).resolve("gametest_tardis_data");
        TardisDataModel model = TardisDataLoader.create();
        UUID tardisId = model.uuid;

        ServerLevel interior = server.getLevel(TardisDimensions.TARDIS_WORLD_KEY);
        if (interior == null) {
            throw new AssertionError("Expected the TARDIS dimension");
        }
        BlockPos consolePos = TardisPlotAllocator.plotOrigin(tardisId).offset(FirstDoctorConsoleRoomLayout.LOCAL_CONSOLE);
        interior.setBlockAndUpdate(consolePos, DWMBlocks.SERIES_7_CONSOLE.defaultBlockState());
        try {
            if (!(interior.getBlockEntity(consolePos) instanceof Series7ConsoleBlockEntity console)) {
                throw new AssertionError("Expected Series7ConsoleBlockEntity at " + consolePos);
            }
            model.cloaked = true;
            FirstDoctorConsoleSync.syncFromModel(server, tardisId);
            if (!console.syncedDisplay().cloaked()) {
                throw new AssertionError("syncFromModel did not reach the Series 7 console");
            }
            context.succeed();
        } finally {
            interior.setBlockAndUpdate(consolePos, Blocks.AIR.defaultBlockState());
        }
    }

    @GameTest(structure = "fabric-gametest-api-v1:empty")
    public void consoleHandsItsRotorColourToTheColumnAboveIt(GameTestHelper context) {
        BlockPos consoleRel = new BlockPos(2, 1, 2);
        BlockPos columnRel = consoleRel.above(Series7ConsoleBlockEntity.COLUMN_OFFSET_Y);
        context.setBlock(consoleRel, DWMBlocks.SERIES_7_CONSOLE.defaultBlockState());
        context.setBlock(columnRel, DWMBlocks.TIME_ROTOR_COLUMN.defaultBlockState());
        if (!(context.getLevel().getBlockEntity(context.absolutePos(consoleRel)) instanceof Series7ConsoleBlockEntity console)) {
            throw new AssertionError("Expected Series7ConsoleBlockEntity");
        }
        if (!(context.getLevel().getBlockEntity(context.absolutePos(columnRel)) instanceof TimeRotorColumnBlockEntity column)) {
            throw new AssertionError("Expected TimeRotorColumnBlockEntity");
        }
        if (column.colour() != RotorColour.ORANGE) {
            throw new AssertionError("A new column is orange");
        }

        console.setRotorColour(RotorColour.TURQUOISE);
        if (console.rotorColour() != RotorColour.TURQUOISE) {
            throw new AssertionError("The console keeps the colour in its display");
        }
        if (column.colour() != RotorColour.TURQUOISE) {
            throw new AssertionError("The column above did not take the console's colour");
        }
        context.succeed();
    }
}
