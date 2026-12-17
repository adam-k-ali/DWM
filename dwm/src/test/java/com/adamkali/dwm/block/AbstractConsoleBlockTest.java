package com.adamkali.dwm.block;

import com.adamkali.dwm.MinecraftTestBootstrap;
import com.adamkali.dwm.block.FirstDoctorConsoleControls.LookTarget;
import com.adamkali.dwm.block.entities.AbstractConsoleBlockEntity;
import com.adamkali.dwm.block.entities.DWMBlockEntities;
import com.adamkali.dwm.block.entities.FirstDoctorConsoleBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** The seams between the shared console code and the First Doctor console. */
class AbstractConsoleBlockTest {
    @BeforeAll
    static void bootstrap() {
        MinecraftTestBootstrap.ensure();
    }

    @Test
    void firstDoctorConsoleIsAConsoleBlockWithAConsoleBlockEntity() {
        assertInstanceOf(AbstractConsoleBlock.class, DWMBlocks.FIRST_DOCTOR_CONSOLE);
        BlockPos pos = BlockPos.ZERO;
        var entity = DWMBlockEntities.FIRST_DOCTOR_CONSOLE_BLOCK_ENTITY
                .create(pos, DWMBlocks.FIRST_DOCTOR_CONSOLE.defaultBlockState());
        assertInstanceOf(FirstDoctorConsoleBlockEntity.class, entity);
        assertInstanceOf(AbstractConsoleBlockEntity.class, entity);
    }

    @Test
    void facingIsSharedAndDefaultsToNorth() {
        assertSame(AbstractConsoleBlock.FACING, FirstDoctorConsoleBlock.FACING);
        assertEquals(Direction.NORTH, DWMBlocks.FIRST_DOCTOR_CONSOLE.defaultBlockState().getValue(AbstractConsoleBlock.FACING));
    }

    @Test
    void layoutDelegatesToTheFirstDoctorControls() {
        AbstractConsoleBlock block = (AbstractConsoleBlock) DWMBlocks.FIRST_DOCTOR_CONSOLE;
        BlockPos pos = new BlockPos(3, 70, -5);
        for (Direction facing : Direction.Plane.HORIZONTAL) {
            for (LookTarget target : LookTarget.interactiveValues()) {
                assertEquals(FirstDoctorConsoleControls.interactionPose(target, pos, facing),
                        block.controls().interactionPose(target, pos, facing), target + " " + facing);
                assertEquals(FirstDoctorConsoleControls.worldBoxForTarget(target, pos, facing),
                        block.controls().worldBoxForTarget(target, pos, facing), target + " " + facing);
            }
        }
        assertNull(block.controls().interactionPose(LookTarget.NONE, pos, Direction.NORTH));
    }

    @Test
    void anyConsoleBlockIsProtectedFromPlayers() {
        assertTrue(AbstractConsoleBlock.isPlayerBreakDenied(DWMBlocks.FIRST_DOCTOR_CONSOLE.defaultBlockState()));
        assertTrue(AbstractConsoleBlock.isPlayerBreakDenied(DWMBlocks.SERIES_7_CONSOLE.defaultBlockState()));
        assertFalse(AbstractConsoleBlock.isPlayerBreakDenied(DWMBlocks.TIME_ROTOR_COLUMN.defaultBlockState()));
    }
}
