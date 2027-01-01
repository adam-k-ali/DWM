package com.adamkali.dwm.block.entities;

import com.adamkali.dwm.tardis.logic.ConsoleDisplayState;
import com.adamkali.dwm.tardis.logic.RotorColour;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Block entity of the Series 7 console. Behaviour is {@link AbstractConsoleBlockEntity}; on top of it the
 * console drives the block standing on its rotor: a time rotor column takes its {@link RotorColour}, so the
 * console's glass tube and the column change colour together, and a time rotor crown turns its rings while the
 * TARDIS travels.
 */
public class Series7ConsoleBlockEntity extends AbstractConsoleBlockEntity {
    /**
     * The controller block of the column or crown stands this many blocks above the console's: the console tube is 64 model
     * pixels tall, and the column or crown starts where it ends.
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
        // Runs even when the snapshot is unchanged, so a column or crown placed later catches up on the next refresh.
        updateRotorAbove();
    }

    /** The console is broken or replaced: nothing is left to stop the crown, so bring its rings to rest. */
    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        super.preRemoveSideEffects(pos, state);
        if (level != null && !level.isClientSide()
                && level.getBlockEntity(pos.above(COLUMN_OFFSET_Y)) instanceof TimeRotorCrownBlockEntity crown) {
            crown.setFlight(false, true);
        }
    }

    private void updateRotorAbove() {
        Level world = level;
        if (world == null || world.isClientSide()) {
            return;
        }
        BlockEntity above = world.getBlockEntity(worldPosition.above(COLUMN_OFFSET_Y));
        if (above instanceof TimeRotorColumnBlockEntity column) {
            column.setColour(rotorColour());
        } else if (above instanceof TimeRotorCrownBlockEntity crown) {
            crown.setFlight(syncedDisplay().travelling(), syncedDisplay().stabilisersEnabled());
        }
    }
}
