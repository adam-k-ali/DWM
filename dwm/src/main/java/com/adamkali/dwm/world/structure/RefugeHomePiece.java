package com.adamkali.dwm.world.structure;

import com.adamkali.dwm.entity.DWMEntityTypes;
import com.adamkali.dwm.entity.MondasianEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;

/** A one-room brick home with a Frostwood door and floor. Its two residents are spawned once. */
public class RefugeHomePiece extends FramedStructurePiece {
    public static final int WIDTH = 7;
    public static final int DEPTH = 6;
    private static final int WALL_HEIGHT = 3;
    private static final int TOP = WALL_HEIGHT + 2;
    private static final BlockState[] WORKTOPS = {
            Blocks.CRAFTING_TABLE.defaultBlockState(),
            Blocks.LOOM.defaultBlockState(),
            Blocks.SMITHING_TABLE.defaultBlockState()
    };

    private final BlockPos refugeCentre;
    private boolean spawnedResidents;

    /** {@code refugeCentre} is the plaza at foot level; residents keep within the cavern around it. */
    public RefugeHomePiece(ThalFrame frame, int floorY, BlockPos refugeCentre) {
        super(DWMStructurePieceTypes.REFUGE_HOME, frame, floorY, new BoundingBox(
                frame.minX(), floorY, frame.minZ(), frame.maxX(), floorY + TOP, frame.maxZ()));
        this.refugeCentre = refugeCentre;
    }

    public RefugeHomePiece(CompoundTag tag) {
        super(DWMStructurePieceTypes.REFUGE_HOME, tag);
        this.refugeCentre = new BlockPos(
                tag.getIntOr("CentreX", frame.minX()), floorY + 1, tag.getIntOr("CentreZ", frame.minZ()));
        this.spawnedResidents = tag.getBooleanOr("SpawnedResidents", false);
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
        super.addAdditionalSaveData(context, tag);
        tag.putInt("CentreX", refugeCentre.getX());
        tag.putInt("CentreZ", refugeCentre.getZ());
        tag.putBoolean("SpawnedResidents", spawnedResidents);
    }

    @Override
    public void postProcess(
            WorldGenLevel level, StructureManager structureManager, ChunkGenerator generator,
            RandomSource random, BoundingBox chunkBB, ChunkPos chunkPos, BlockPos referencePos
    ) {
        int right = WIDTH - 1;
        int back = DEPTH - 1;
        int doorU = frame.doorU();
        // Fixed by position: a home is built once per chunk it touches, and every pass must agree.
        RandomSource style = RandomSource.create(BlockPos.asLong(frame.minX(), floorY, frame.minZ()));

        clear(level, chunkBB, 0, 1, 0, right, TOP, back);
        fill(level, chunkBB, MondasianRefugePalette.PLANKS, 0, 0, 0, right, 0, back);
        for (int u = 0; u <= right; u++) {
            for (int v = 0; v <= back; v++) {
                if (isPerimeter(u, v)) {
                    fill(level, chunkBB, isCorner(u, v) ? MondasianRefugePalette.POST : MondasianRefugePalette.BRICKS,
                            u, 0, v, u, WALL_HEIGHT, v);
                }
            }
        }
        for (int v : new int[]{2, 3}) {
            put(level, chunkBB, MondasianRefugePalette.GLASS, 0, 2, v);
            put(level, chunkBB, MondasianRefugePalette.GLASS, right, 2, v);
        }
        for (int u : new int[]{1, right - 1}) {
            put(level, chunkBB, MondasianRefugePalette.GLASS, u, 2, 0);
        }
        put(level, chunkBB, MondasianRefugePalette.door(frame.inward(), DoubleBlockHalf.LOWER), doorU, 1, 0);
        put(level, chunkBB, MondasianRefugePalette.door(frame.inward(), DoubleBlockHalf.UPPER), doorU, 2, 0);

        for (int u : new int[]{1, right - 1}) {
            put(level, chunkBB, MondasianRefugePalette.bed(frame.inward(), BedPart.FOOT), u, 1, back - 2);
            put(level, chunkBB, MondasianRefugePalette.bed(frame.inward(), BedPart.HEAD), u, 1, back - 1);
        }
        put(level, chunkBB, WORKTOPS[style.nextInt(WORKTOPS.length)], doorU - 1, 1, back - 1);
        put(level, chunkBB, Blocks.BARREL.defaultBlockState(), doorU, 1, back - 1);
        put(level, chunkBB, MondasianRefugePalette.HANGING_LANTERN, doorU, WALL_HEIGHT, back - 2);

        roof(level, chunkBB);

        if (!spawnedResidents && spawnResidents(level, chunkBB)) {
            spawnedResidents = true;
        }
    }

    /** Brick stairs round the eaves and a slab cap, so the roof reads as low and heavy. */
    private void roof(WorldGenLevel level, BoundingBox chunkBB) {
        int right = WIDTH - 1;
        int back = DEPTH - 1;
        int eaves = WALL_HEIGHT + 1;
        for (int u = 0; u <= right; u++) {
            for (int v = 0; v <= back; v++) {
                put(level, chunkBB, roofBlock(u, v, right, back), u, eaves, v);
            }
        }
        fill(level, chunkBB, MondasianRefugePalette.BRICK_SLAB, 1, TOP, 1, right - 1, TOP, back - 1);
    }

    private BlockState roofBlock(int u, int v, int right, int back) {
        if (isCorner(u, v)) {
            return MondasianRefugePalette.BRICK_SLAB;
        }
        Direction ascending;
        if (v == 0) {
            ascending = frame.inward();
        } else if (v == back) {
            ascending = frame.facing();
        } else if (u == 0) {
            ascending = frame.uDirection();
        } else if (u == right) {
            ascending = frame.uDirection().getOpposite();
        } else {
            return MondasianRefugePalette.BRICKS;
        }
        return MondasianRefugePalette.brickStairs(ascending);
    }

    /** Returns whether they were spawned, which happens in the one chunk pass that holds the middle of the room. */
    private boolean spawnResidents(WorldGenLevel level, BoundingBox chunkBB) {
        BlockPos pos = new BlockPos(frame.worldX(frame.doorU(), 2), floorY + 1, frame.worldZ(frame.doorU(), 2));
        if (!chunkBB.isInside(pos)) {
            return false;
        }
        for (int i = 0; i < MondasianRefugeLayout.RESIDENTS_PER_HOME; i++) {
            MondasianEntity resident = DWMEntityTypes.MONDASIAN.create(level.getLevel(), EntitySpawnReason.STRUCTURE);
            if (resident == null) {
                continue;
            }
            resident.setPersistenceRequired();
            resident.setHomeTo(refugeCentre, MondasianRefugeLayout.BUILDING_BOUND + 4);
            resident.snapTo(pos.getX() + 0.3 + i * 0.4, pos.getY(), pos.getZ() + 0.5, 0.0F, 0.0F);
            resident.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), EntitySpawnReason.STRUCTURE, null);
            level.addFreshEntityWithPassengers(resident);
        }
        return true;
    }
}
