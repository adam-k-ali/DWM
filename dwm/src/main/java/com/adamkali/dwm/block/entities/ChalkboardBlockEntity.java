package com.adamkali.dwm.block.entities;

import com.adamkali.dwm.block.chalkboard.ChalkCanvas;
import com.adamkali.dwm.block.chalkboard.ChalkboardSaveRules;
import com.mojang.serialization.Codec;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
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
import org.jetbrains.annotations.Nullable;

/**
 * Holds one chalkboard's drawing (a packed {@link ChalkCanvas}), a revision the client uses to know when to
 * rebuild its texture, and the transient one-writer-at-a-time lock. The lock and per-player save timestamps are
 * never saved or synced.
 */
public class ChalkboardBlockEntity extends BlockEntity {
    private static final Codec<List<Integer>> INTS = Codec.INT.listOf();

    private byte[] canvas = new byte[ChalkCanvas.PACKED_BYTES];
    private int revision;
    private ChalkboardSaveRules.@Nullable Lock lock;
    private final Map<UUID, Long> lastSave = new HashMap<>();

    public ChalkboardBlockEntity(BlockPos pos, BlockState state) {
        super(DWMBlockEntities.CHALKBOARD_BLOCK_ENTITY, pos, state);
    }

    public byte[] canvas() {
        return canvas.clone();
    }

    public int revision() {
        return revision;
    }

    /** Replaces the drawing with an already validated packed canvas and bumps the revision. */
    public void setCanvas(byte[] packed) {
        if (!ChalkCanvas.isValidPacked(packed)) {
            throw new IllegalArgumentException("invalid chalk canvas");
        }
        this.canvas = packed.clone();
        this.revision++;
        setChanged();
        if (level != null) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
        }
    }

    public ChalkboardSaveRules.@Nullable Lock lock() {
        return lock;
    }

    public void setLock(ChalkboardSaveRules.@Nullable Lock lock) {
        this.lock = lock;
    }

    /** Takes the lock for {@code player} at {@code gameTime}. */
    public void acquireLock(UUID player, long gameTime) {
        this.lock = new ChalkboardSaveRules.Lock(player, gameTime);
    }

    public void releaseLock(UUID player) {
        if (lock != null && lock.owner().equals(player)) {
            lock = null;
        }
    }

    public long lastSaveTick(UUID player) {
        return lastSave.getOrDefault(player, Long.MIN_VALUE / 2);
    }

    public void recordSave(UUID player, long gameTime) {
        lastSave.put(player, gameTime);
    }

    static List<Integer> toInts(byte[] packed) {
        List<Integer> ints = new ArrayList<>(packed.length / 4);
        for (int i = 0; i < packed.length; i += 4) {
            ints.add((packed[i] & 0xFF) | (packed[i + 1] & 0xFF) << 8 | (packed[i + 2] & 0xFF) << 16 | (packed[i + 3] & 0xFF) << 24);
        }
        return ints;
    }

    static byte @Nullable [] fromInts(List<Integer> ints) {
        if (ints.size() != ChalkCanvas.PACKED_BYTES / 4) {
            return null;
        }
        byte[] packed = new byte[ChalkCanvas.PACKED_BYTES];
        for (int i = 0; i < ints.size(); i++) {
            int v = ints.get(i);
            packed[i * 4] = (byte) v;
            packed[i * 4 + 1] = (byte) (v >> 8);
            packed[i * 4 + 2] = (byte) (v >> 16);
            packed[i * 4 + 3] = (byte) (v >> 24);
        }
        return packed;
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.store("canvas", INTS, toInts(canvas));
        output.putInt("revision", revision);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        byte[] loaded = input.read("canvas", INTS).map(ChalkboardBlockEntity::fromInts).orElse(null);
        // Drawings from a damaged file or a future format are dropped rather than rendered.
        canvas = loaded != null && ChalkCanvas.isValidPacked(loaded) ? loaded : new byte[ChalkCanvas.PACKED_BYTES];
        revision = input.getIntOr("revision", 0);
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
