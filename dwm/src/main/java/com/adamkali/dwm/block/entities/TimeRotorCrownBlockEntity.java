package com.adamkali.dwm.block.entities;

import com.adamkali.dwm.tardis.logic.CrownSpin;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/**
 * Controller of the time rotor crown. Holds the {@link CrownSpin} of its rings, saved and synced to clients; the
 * Series 7 console below starts and stops it.
 */
public class TimeRotorCrownBlockEntity extends BlockEntity {
    private CrownSpin spin = CrownSpin.AT_REST;

    public TimeRotorCrownBlockEntity(BlockPos pos, BlockState state) {
        super(DWMBlockEntities.TIME_ROTOR_CROWN_BLOCK_ENTITY, pos, state);
    }

    public CrownSpin spin() {
        return spin;
    }

    /** Eases the rings to the speed for this flight state and syncs it; does nothing when already heading there. */
    public void setFlight(boolean travelling, boolean stabilisersEnabled) {
        if (level == null) {
            return;
        }
        CrownSpin next = spin.headingFor(CrownSpin.targetSpeed(travelling, stabilisersEnabled), level.getGameTime());
        if (next == spin) {
            return;
        }
        spin = next;
        setChanged();
        level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        spin.write(output);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        spin = CrownSpin.read(input);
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
