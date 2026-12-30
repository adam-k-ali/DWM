package com.adamkali.dwm.block;

import com.adamkali.dwm.MinecraftTestBootstrap;
import com.adamkali.dwm.block.entities.AbstractConsoleBlockEntity;
import com.adamkali.dwm.block.entities.DWMBlockEntities;
import com.adamkali.dwm.block.entities.Series7ConsoleBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class Series7ConsoleBlockTest {
    /** Set after the bootstrap: a static initialiser would load the blocks first when this class runs first. */
    private static BlockState state;

    @BeforeAll
    static void bootstrap() {
        MinecraftTestBootstrap.ensure();
        state = DWMBlocks.SERIES_7_CONSOLE.defaultBlockState();
    }

    @Test
    void isAConsoleBlockThatSharesFacingWithTheFirstDoctorConsole() {
        assertInstanceOf(AbstractConsoleBlock.class, DWMBlocks.SERIES_7_CONSOLE);
        assertSame(AbstractConsoleBlock.FACING, Series7ConsoleBlock.FACING);
        assertEquals(Direction.NORTH, state.getValue(AbstractConsoleBlock.FACING));
        assertTrue(state.hasProperty(AbstractConsoleBlock.FACING));
    }

    @Test
    void isInvisibleAndEmitsFullLight() {
        assertEquals(RenderShape.INVISIBLE, state.getRenderShape());
        assertEquals(15, state.getLightEmission());
        assertEquals(Series7ConsoleBlock.LIGHT_LEVEL, state.getLightEmission());
    }

    @Test
    void isUnbreakableAndProtectedFromPlayers() {
        assertEquals(-1.0F, state.getDestroySpeed(EmptyBlockGetter.INSTANCE, BlockPos.ZERO));
        assertTrue(AbstractConsoleBlock.isPlayerBreakDenied(state));
    }

    @Test
    void usesItsOwnLayoutAndBlockEntityType() {
        AbstractConsoleBlock block = (AbstractConsoleBlock) DWMBlocks.SERIES_7_CONSOLE;
        assertSame(Series7ConsoleControls.LAYOUT, block.controls());
        assertNotSame(FirstDoctorConsoleControls.LAYOUT, block.controls());
        var entity = DWMBlockEntities.SERIES_7_CONSOLE_BLOCK_ENTITY.create(BlockPos.ZERO, state);
        assertInstanceOf(Series7ConsoleBlockEntity.class, entity);
        assertInstanceOf(AbstractConsoleBlockEntity.class, entity);
        assertInstanceOf(Series7ConsoleBlockEntity.class, block.newBlockEntity(BlockPos.ZERO, state));
    }

    @Test
    void collisionIsTheDeskAndTheOutlineOnlyTheStandUnderIt() {
        var desk = Series7ConsoleBlock.COLLISION_SHAPE.bounds();
        assertEquals(2.5, desk.getXsize(), 1e-9);
        assertEquals(2.5, desk.getZsize(), 1e-9);
        assertEquals(1.25, desk.getYsize(), 1e-9);

        var outline = Series7ConsoleBlock.OUTLINE_SHAPE.bounds();
        assertTrue(outline.getXsize() < 1.2 && outline.getZsize() < 1.2,
                "the outline stays inside the nearest control, or it hides the controls from pickers");
        assertTrue(desk.contains(outline.getCenter()));
    }
}
