package com.adamkali.dwm.block.entities;

import com.adamkali.dwm.tardis.logic.RotorColour;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/**
 * Controller of the time rotor column. Only holds the rotor's {@link RotorColour}, saved as {@code rotor_colour}
 * and synced to clients; the renderer draws the whole tube from this one block.
 */
public class TimeRotorColumnBlockEntity extends BlockEntity {
    static final String COLOUR_KEY = "rotor_colour";

    private RotorColour colour = RotorColour.DEFAULT;

    public TimeRotorColumnBlockEntity(BlockPos pos, BlockState state) {
        super(DWMBlockEntities.TIME_ROTOR_COLUMN_BLOCK_ENTITY, pos, state);
    }

    public RotorColour colour() {
        return colour;
    }

    /** Sets the rotor colour and syncs it. No game rule calls this yet; it is the hook for one. */
    public void setColour(RotorColour colour) {
        if (this.colour == colour) {
            return;
        }
        this.colour = colour;
        setChanged();
        if (level != null) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
        }
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putString(COLOUR_KEY, colour.getSerializedName());
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        colour = RotorColour.fromName(input.getStringOr(COLOUR_KEY, RotorColour.DEFAULT.getSerializedName()));
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
