package com.adamkali.dwm.world.structure;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;

import java.util.ArrayList;
import java.util.List;

/**
 * The way in: a brick shaft with one unbroken ladder from the refuge to a small lantern-topped hut on the surface.
 * A landing with a lantern under it breaks the climb every {@link #LANDING_SPACING} blocks. The frame faces the
 * plaza; the hut door faces {@code exit}.
 */
public class RefugeShaftPiece extends FramedStructurePiece {
    public static final int SIZE = 5;
    public static final int LANDING_SPACING = 8;
    /** The lowest landing leaves at least this much room over the shaft's floor. */
    private static final int BASE_HEADROOM = 5;
    /** Height of the hut's flat roof above the surface block. */
    public static final int HUT_ROOF = 4;
    /** Blocks of level ground cleared in front of the hut door. */
    public static final int APRON = 3;

    /** World Y of the surface block the hut's floor replaces. */
    private final int surfaceY;
    private final Direction exit;

    public RefugeShaftPiece(ThalFrame frame, int floorY, int surfaceY, Direction exit) {
        super(DWMStructurePieceTypes.REFUGE_SHAFT, frame, floorY, new BoundingBox(
                frame.minX() - APRON, floorY, frame.minZ() - APRON,
                frame.maxX() + APRON, surfaceY + HUT_ROOF + 1, frame.maxZ() + APRON));
        this.surfaceY = surfaceY;
        this.exit = exit;
    }

    public RefugeShaftPiece(CompoundTag tag) {
        super(DWMStructurePieceTypes.REFUGE_SHAFT, tag);
        this.surfaceY = tag.getIntOr("SurfaceY", floorY);
        this.exit = Direction.from2DDataValue(tag.getIntOr("Exit", 0));
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
        super.addAdditionalSaveData(context, tag);
        tag.putInt("SurfaceY", surfaceY);
        tag.putInt("Exit", exit.get2DDataValue());
    }

    /** Heights of the landings below the hut, top first. */
    public static List<Integer> landings(int floorY, int surfaceY) {
        List<Integer> landings = new ArrayList<>();
        for (int y = surfaceY - LANDING_SPACING; y >= floorY + BASE_HEADROOM; y -= LANDING_SPACING) {
            landings.add(y);
        }
        return landings;
    }

    /** The wall the ladder hangs on: the first one without a doorway at either end. */
    public static Direction ladderWall(Direction plazaDoor, Direction exit) {
        return Direction.Plane.HORIZONTAL.stream()
                .filter(side -> side != plazaDoor && side != exit)
                .findFirst()
                .orElseThrow();
    }

    @Override
    public void postProcess(
            WorldGenLevel level, StructureManager structureManager, ChunkGenerator generator,
            RandomSource random, BoundingBox chunkBB, ChunkPos chunkPos, BlockPos referencePos
    ) {
        int x = frame.minX() + SIZE / 2;
        int z = frame.minZ() + SIZE / 2;
        int roofY = surfaceY + HUT_ROOF;
        Direction ladderWall = ladderWall(frame.facing(), exit);
        List<Integer> floors = new ArrayList<>(landings(floorY, surfaceY));
        floors.add(surfaceY);

        for (int y = floorY; y <= roofY; y++) {
            boolean solidFloor = y == floorY || floors.contains(y);
            for (int dx = -2; dx <= 2; dx++) {
                for (int dz = -2; dz <= 2; dz++) {
                    boolean wall = Math.abs(dx) == 2 || Math.abs(dz) == 2;
                    BlockState state = solidFloor ? MondasianRefugePalette.PLANKS : MondasianRefugePalette.AIR;
                    if (y == roofY) {
                        boolean edge = wall && Math.abs(dx) != Math.abs(dz);
                        state = edge ? MondasianRefugePalette.BRICK_SLAB : MondasianRefugePalette.BRICKS;
                    } else if (wall) {
                        state = MondasianRefugePalette.BRICKS;
                    }
                    placeBlock(level, state, x + dx, y, z + dz, chunkBB);
                }
            }
        }
        for (int y = floorY + 1; y <= surfaceY + 1; y++) {
            placeBlock(level, MondasianRefugePalette.ladder(ladderWall.getOpposite()),
                    x + ladderWall.getStepX(), y, z + ladderWall.getStepZ(), chunkBB);
        }

        for (int y : floors) {
            placeBlock(level, MondasianRefugePalette.HANGING_LANTERN, x, y - 1, z, chunkBB);
        }
        placeBlock(level, MondasianRefugePalette.HANGING_LANTERN, x, roofY - 1, z, chunkBB);
        for (int corner = 0; corner < 4; corner++) {
            int dx = (corner & 1) == 0 ? -2 : 2;
            int dz = (corner & 2) == 0 ? -2 : 2;
            placeBlock(level, MondasianRefugePalette.LANTERN, x + dx, roofY + 1, z + dz, chunkBB);
        }

        for (Direction side : Direction.Plane.HORIZONTAL) {
            if (side == ladderWall) {
                continue;
            }
            int wallX = x + side.getStepX() * 2;
            int wallZ = z + side.getStepZ() * 2;
            // Windows, so the lanterns inside also mark the shaft from the plaza and from the surface.
            placeBlock(level, MondasianRefugePalette.GLASS, wallX, floorY + 4, wallZ, chunkBB);
            placeBlock(level, MondasianRefugePalette.GLASS, wallX, floorY + 8, wallZ, chunkBB);
            if (side != exit) {
                placeBlock(level, MondasianRefugePalette.GLASS, wallX, surfaceY + 2, wallZ, chunkBB);
            }
        }

        Direction plazaDoor = frame.facing();
        for (int y = floorY + 1; y <= floorY + 2; y++) {
            placeBlock(level, MondasianRefugePalette.AIR,
                    x + plazaDoor.getStepX() * 2, y, z + plazaDoor.getStepZ() * 2, chunkBB);
        }
        int doorX = x + exit.getStepX() * 2;
        int doorZ = z + exit.getStepZ() * 2;
        placeBlock(level, MondasianRefugePalette.door(exit.getOpposite(), DoubleBlockHalf.LOWER), doorX, surfaceY + 1, doorZ, chunkBB);
        placeBlock(level, MondasianRefugePalette.door(exit.getOpposite(), DoubleBlockHalf.UPPER), doorX, surfaceY + 2, doorZ, chunkBB);
        apron(level, chunkBB, doorX, doorZ);
    }

    /** A level gravel doorstep, whatever the slope or trees there. */
    private void apron(WorldGenLevel level, BoundingBox chunkBB, int doorX, int doorZ) {
        Direction across = exit.getClockWise();
        for (int out = 1; out <= APRON; out++) {
            for (int side = -1; side <= 1; side++) {
                int x = doorX + exit.getStepX() * out + across.getStepX() * side;
                int z = doorZ + exit.getStepZ() * out + across.getStepZ() * side;
                for (int y = surfaceY + 1; y <= surfaceY + 3; y++) {
                    placeBlock(level, MondasianRefugePalette.AIR, x, y, z, chunkBB);
                }
                placeBlock(level, MondasianRefugePalette.GRAVEL, x, surfaceY, z, chunkBB);
                fillColumnDown(level, MondasianRefugePalette.SOIL, x, surfaceY - 1, z, chunkBB);
            }
        }
    }
}
