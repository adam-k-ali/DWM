package com.adamkali.dwm.block.entities;

import com.adamkali.dwm.tardis.logic.ConsoleDisplayState;
import com.adamkali.dwm.tardis.logic.RotorColour;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Block entity of the Series 7 console. Behaviour is {@link AbstractConsoleBlockEntity}; on top of it the
 * console keeps the {@link RotorColour} in its synced display and hands it to the time rotor column standing
 * on it, so the console's glass tube and the column above change colour together.
 */
public class Series7ConsoleBlockEntity extends AbstractConsoleBlockEntity {
    /**
     * The column's controller block stands this many blocks above the console's: the console tube is 64 model
     * pixels tall, and the column starts where it ends.
     */
    public static final int COLUMN_OFFSET_Y = 4;

    public Series7ConsoleBlockEntity(BlockPos pos, BlockState state) {
        super(DWMBlockEntities.SERIES_7_CONSOLE_BLOCK_ENTITY, pos, state);
    }

    public RotorColour rotorColour() {
        return syncedDisplay().rotorColour();
    }

    /**
     * Sets the rotor colour and syncs it (to clients, and to the column above). The colour is plain data that
     * display refreshes keep; no game rule calls this yet, it is the hook for one.
     */
    public void setRotorColour(RotorColour colour) {
        setSyncedDisplay(syncedDisplay().withRotorColour(colour));
    }

    @Override
    public void setSyncedDisplay(ConsoleDisplayState next) {
        super.setSyncedDisplay(next);
        // Runs even when the snapshot is unchanged, so a column placed later catches up on the next refresh.
        pushColourToColumn();
    }

    private void pushColourToColumn() {
        Level world = level;
        if (world == null || world.isClientSide()) {
            return;
        }
        if (world.getBlockEntity(worldPosition.above(COLUMN_OFFSET_Y)) instanceof TimeRotorColumnBlockEntity column) {
            column.setColour(rotorColour());
        }
    }
}
