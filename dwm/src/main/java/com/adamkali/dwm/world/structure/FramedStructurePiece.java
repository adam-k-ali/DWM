package com.adamkali.dwm.world.structure;

import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;

/**
 * Shared base of code-built buildings that are authored in a {@link ThalFrame}. Pieces keep their orientation
 * {@code null} so the inherited {@code getWorldPos} / {@code placeBlock} work on absolute world coordinates;
 * rotation is handled by the frame instead. Local coordinates are {@code (u, y, v)}: {@code y = 0} is the floor
 * layer, {@code v = 0} the door wall.
 */
abstract class FramedStructurePiece extends StructurePiece {
    protected final ThalFrame frame;
    /** World Y of the floor layer (the block row that replaces the ground). */
    protected final int floorY;

    protected FramedStructurePiece(StructurePieceType type, ThalFrame frame, int floorY, BoundingBox box) {
        super(type, 0, box);
        this.frame = frame;
        this.floorY = floorY;
        // Absolute coordinates: no piece orientation (this also initialises rotation/mirror to NONE).
        setOrientation(null);
    }

    protected FramedStructurePiece(StructurePieceType type, CompoundTag tag) {
        super(type, tag);
        this.frame = new ThalFrame(
                tag.getIntOr("MinX", 0),
                tag.getIntOr("MinZ", 0),
                tag.getIntOr("Width", 1),
                tag.getIntOr("Depth", 1),
                Direction.from2DDataValue(tag.getIntOr("Facing", 0)));
        this.floorY = tag.getIntOr("FloorY", 0);
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
        tag.putInt("MinX", frame.minX());
        tag.putInt("MinZ", frame.minZ());
        tag.putInt("Width", frame.width());
        tag.putInt("Depth", frame.depth());
        tag.putInt("Facing", frame.facing().get2DDataValue());
        tag.putInt("FloorY", floorY);
    }

    protected final void put(WorldGenLevel level, BoundingBox chunkBB, BlockState state, int u, int y, int v) {
        placeBlock(level, state, frame.worldX(u, v), floorY + y, frame.worldZ(u, v), chunkBB);
    }

    protected final void fill(
            WorldGenLevel level, BoundingBox chunkBB, BlockState state,
            int u0, int y0, int v0, int u1, int y1, int v1
    ) {
        for (int u = u0; u <= u1; u++) {
            for (int v = v0; v <= v1; v++) {
                for (int y = y0; y <= y1; y++) {
                    put(level, chunkBB, state, u, y, v);
                }
            }
        }
    }

    protected final void clear(
            WorldGenLevel level, BoundingBox chunkBB, int u0, int y0, int v0, int u1, int y1, int v1
    ) {
        fill(level, chunkBB, Blocks.AIR.defaultBlockState(), u0, y0, v0, u1, y1, v1);
    }

    protected final boolean isPerimeter(int u, int v) {
        return u == 0 || v == 0 || u == frame.width() - 1 || v == frame.depth() - 1;
    }

    protected final boolean isCorner(int u, int v) {
        return (u == 0 || u == frame.width() - 1) && (v == 0 || v == frame.depth() - 1);
    }
}
