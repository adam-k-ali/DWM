package com.adamkali.dwm.gametest;

import com.adamkali.dwm.block.DWMBlocks;
import com.adamkali.dwm.block.entities.Series7ConsoleBlockEntity;
import com.adamkali.dwm.block.entities.TimeRotorCrownBlockEntity;
import com.adamkali.dwm.tardis.data.TardisDataLoader;
import com.adamkali.dwm.tardis.data.model.TardisDataModel;
import com.adamkali.dwm.tardis.data.model.TardisTravelPhase;
import com.adamkali.dwm.tardis.logic.CrownSpin;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.Blocks;

/** The time rotor crown's rings follow the flight state of the Series 7 console below. */
public class RotorCrownGameTests {
    @GameTest(structure = "fabric-gametest-api-v1:empty", maxTicks = 160)
    public void consoleTurnsTheCrownAboveItOnlyInFlight(GameTestHelper context) {
        BlockPos consoleRel = new BlockPos(2, 1, 2);
        BlockPos crownRel = consoleRel.above(Series7ConsoleBlockEntity.COLUMN_OFFSET_Y);
        context.setBlock(consoleRel, DWMBlocks.SERIES_7_CONSOLE.defaultBlockState());
        context.setBlock(crownRel, DWMBlocks.TIME_ROTOR_CROWN.defaultBlockState());
        if (!(context.getLevel().getBlockEntity(context.absolutePos(consoleRel)) instanceof Series7ConsoleBlockEntity console)) {
            throw new AssertionError("Expected Series7ConsoleBlockEntity");
        }
        TardisDataModel model = TardisDataLoader.create();
        console.setTardisId(model.uuid);

        // The console refreshes its display, and so the crown, once a second.
        context.runAtTickTime(25, () -> {
            assertCrownSpeed(context, crownRel, 0.0, "landed");
            model.setTravelPhase(TardisTravelPhase.IN_FLIGHT);
        });
        context.runAtTickTime(50, () -> {
            assertCrownSpeed(context, crownRel, CrownSpin.SPEED, "in flight");
            model.stabilisersEnabled = Boolean.FALSE;
        });
        context.runAtTickTime(75, () -> {
            assertCrownSpeed(context, crownRel, CrownSpin.SPEED * CrownSpin.UNSTABILISED_FACTOR, "stabilisers off");
            model.setTravelPhase(TardisTravelPhase.IDLE);
        });
        context.runAtTickTime(100, () -> {
            assertCrownSpeed(context, crownRel, 0.0, "landed again");
            model.setTravelPhase(TardisTravelPhase.IN_FLIGHT);
        });
        context.runAtTickTime(125, () -> {
            assertCrownSpeed(context, crownRel, CrownSpin.SPEED * CrownSpin.UNSTABILISED_FACTOR, "second flight");
            context.setBlock(consoleRel, Blocks.AIR.defaultBlockState());
            assertCrownSpeed(context, crownRel, 0.0, "console removed in flight");
            model.setTravelPhase(TardisTravelPhase.IDLE);
            context.succeed();
        });
    }

    private static void assertCrownSpeed(GameTestHelper context, BlockPos crownRel, double speed, String when) {
        if (!(context.getLevel().getBlockEntity(context.absolutePos(crownRel)) instanceof TimeRotorCrownBlockEntity crown)) {
            throw new AssertionError("Expected TimeRotorCrownBlockEntity");
        }
        if (Math.abs(crown.spin().toSpeed() - speed) > 1.0e-6) {
            throw new AssertionError(when + ": expected speed " + speed + ", got " + crown.spin());
        }
    }
}
