package com.adamkali.dwm.gametest;

import com.adamkali.dwm.DWMReference;
import com.adamkali.dwm.block.DWMBlocks;
import com.adamkali.dwm.entity.CyberMondanEntity;
import com.adamkali.dwm.world.structure.GarrisonedPoolElement;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ButtonBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.PoolElementStructurePiece;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.pieces.PiecesContainer;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.AABB;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/**
 * Assembles whole conversion facilities (DWM-089) from the real pools and walks through them. They are built in the
 * air far away from the other tests, with a floor round the entrance in place of the ground.
 */
public class ConversionFacilityGameTests {
    private static final int DISTANCE = 9000;
    private static final int RADIUS = 104;
    private static final String ROOT = "mondas/conversion_facility/";
    /** Rooms of every facility and how many of each it has; versions of one room count together. */
    private static final Map<String, Integer> ROOMS = Map.of(
            "entrance", 1, "passage", 1, "hall", 1, "ward", 2, "side_room", 2, "conversion", 1, "control_room", 1);
    private static final Set<String> SIDE_ROOMS = Set.of("store", "power_room", "barracks");
    private static final int VERSIONS = 12;

    /** Every seed has to give every room; between them the seeds use every version. */
    @GameTest(structure = "fabric-gametest-api-v1:empty")
    public void everyFacilityHasEveryRoom(GameTestHelper context) {
        Set<String> versions = new HashSet<>();
        for (long seed = 1; seed <= 40; seed++) {
            Map<String, Integer> rooms = new TreeMap<>();
            for (PoolElementStructurePiece piece : assemble(context, centre(context, 0), seed)) {
                String template = template(piece);
                versions.add(template);
                rooms.merge(room(template), 1, Integer::sum);
            }
            check(rooms.equals(new TreeMap<>(ROOMS)), "seed " + seed + " gave " + rooms);
        }
        check(versions.size() == VERSIONS, "only these versions were used: " + versions);
        context.succeed();
    }

    @GameTest(structure = "fabric-gametest-api-v1:empty", maxTicks = 400)
    public void everyRoomCanBeReachedOnFootAndIsGuardedOnce(GameTestHelper context) {
        BlockPos centre = centre(context, 1);
        forceChunks(context.getLevel(), centre, true);
        // Two different facilities, to walk through more than one version of the rooms.
        context.startSequence()
                .thenIdle(20)
                .thenExecute(() -> walkThrough(context, centre, 1L))
                .thenIdle(5)
                .thenExecute(() -> walkThrough(context, centre, 2L))
                .thenExecute(() -> forceChunks(context.getLevel(), centre, false))
                .thenSucceed();
    }

    private static void walkThrough(GameTestHelper context, BlockPos centre, long seed) {
        ServerLevel level = context.getLevel();
        List<PoolElementStructurePiece> pieces = assemble(context, centre, seed);
        BoundingBox entrance = pieces.getFirst().getBoundingBox();
        int ground = entrance.minY() + 18;
        for (BlockPos pos : BlockPos.betweenClosed(
                entrance.minX() - 4, ground, entrance.minZ() - 4, entrance.maxX() + 4, ground, entrance.maxZ() + 4)) {
            level.setBlock(pos, Blocks.STONE.defaultBlockState(), 2);
        }

        PiecesContainer container = new PiecesContainer(List.copyOf(pieces));
        Structure structure = structure(level);
        StructureGameTestSupport.placePieces(level, structure, container, centre);
        BoundingBox all = container.calculateBoundingBox();

        assertGuards(level, pieces, all);
        guards(level, all).forEach(CyberMondanEntity::discard);
        assertWalkable(level, pieces, new BlockPos(entrance.minX() - 3, ground + 1, entrance.minZ() - 3));

        for (BlockPos pos : BlockPos.betweenClosed(
                all.minX() - 4, all.minY(), all.minZ() - 4, all.maxX() + 4, all.maxY(), all.maxZ() + 4)) {
            if (!level.getBlockState(pos).isAir()) {
                // No neighbour updates or block entity drops, so half-removed beds and doors leave nothing behind.
                level.setBlock(pos, Blocks.AIR.defaultBlockState(), 2 | 16 | 32 | 256);
            }
        }
    }

    /** The pieces were placed chunk by chunk, so a guard placed twice would stand at the same post as another. */
    private static void assertGuards(ServerLevel level, List<PoolElementStructurePiece> pieces, BoundingBox all) {
        List<CyberMondanEntity> guards = guards(level, all);
        int always = 0;
        int most = 0;
        for (PoolElementStructurePiece piece : pieces) {
            var garrison = ((GarrisonedPoolElement) piece.getElement()).garrison();
            always += (int) garrison.stream().filter(post -> post.chance() == 1.0F).count();
            most += garrison.size();
        }
        check(guards.size() >= always && guards.size() <= most,
                guards.size() + " guards, expected " + always + " to " + most);
        check(guards.stream().map(CyberMondanEntity::getPost).distinct().count() == guards.size(), "a post is manned twice");
        for (CyberMondanEntity guard : guards) {
            check(guard.isPersistenceRequired(), "a guard must not despawn");
            check(guard.blockPosition().equals(guard.getPost()), "a guard must start at its post");
            check(level.noCollision(guard), "a guard is stuck in a wall at " + guard.getPost());
        }
    }

    /** Follows the rooms in order, each walk starting where the last one into the parent room ended. */
    private static void assertWalkable(ServerLevel level, List<PoolElementStructurePiece> pieces, BlockPos outside) {
        // Bottom of the stairs: the grating in front of the way out.
        PoolElementStructurePiece entrance = pieces.getFirst();
        BlockPos landing = world(entrance, new BlockPos(3, 1, 9));
        walk(level, outside, landing, "the bottom of the stairs");
        walk(level, landing, outside, "the way back up");
        for (PoolElementStructurePiece piece : pieces.subList(1, pieces.size())) {
            BoundingBox box = piece.getBoundingBox();
            // A guard post is open floor by definition, so walk to the first one of each room.
            BlockPos inside = world(piece, ((GarrisonedPoolElement) piece.getElement()).garrison().getFirst().pos());
            walk(level, landing, inside, template(piece));
            for (BlockPos pos : BlockPos.betweenClosed(box.minX(), box.minY(), box.minZ(), box.maxX(), box.maxY(), box.maxZ())) {
                if (level.getBlockEntity(pos) instanceof ChestBlockEntity chest) {
                    boolean vault = chest.getLootTable().identifier().getPath().endsWith("_vault");
                    if (vault) {
                        assertVaultDoor(level, box, inside, pos.immutable());
                    } else {
                        walk(level, inside, pos.immutable(), "the chest of " + template(piece));
                    }
                }
            }
        }
    }

    private static void assertVaultDoor(ServerLevel level, BoundingBox box, BlockPos inside, BlockPos chest) {
        List<BlockPos> buttons = find(level, box, Blocks.STONE_BUTTON.defaultBlockState());
        check(buttons.size() == 2, "the vault door needs a button on either side, found " + buttons);
        check(path(level, inside, chest) == null || !path(level, inside, chest).canReach(), "the vault stands open");
        BlockPos door = find(level, box, DWMBlocks.STEEL_DOOR.defaultBlockState()).getFirst();
        for (BlockPos button : buttons) {
            BlockState released = level.getBlockState(button);
            ((ButtonBlock) released.getBlock()).press(released, level, button, null);
            check(level.getBlockState(door).getValue(DoorBlock.OPEN), "the button at " + button + " must open the vault");
            walk(level, inside, chest, "the vault");
            level.setBlockAndUpdate(button, released);
            // Tells the door that the power is gone, as the button does when it pops out.
            level.updateNeighborsAt(button.relative(released.getValue(ButtonBlock.FACING).getOpposite()), released.getBlock());
            check(!level.getBlockState(door).getValue(DoorBlock.OPEN), "the vault must close again");
        }
    }

    private static List<BlockPos> find(ServerLevel level, BoundingBox box, BlockState like) {
        return BlockPos.betweenClosedStream(box).filter(pos -> level.getBlockState(pos).is(like.getBlock()))
                .map(BlockPos::immutable).toList();
    }

    private static void walk(ServerLevel level, BlockPos from, BlockPos to, String what) {
        Path path = path(level, from, to);
        check(path != null && path.canReach(), "can't walk from " + from + " to " + to + ", " + what + "; path " + path);
    }

    /** As a mob without wings or a pickaxe would go. */
    private static Path path(ServerLevel level, BlockPos from, BlockPos to) {
        Mob walker = EntityTypes.ZOMBIE.create(level, EntitySpawnReason.COMMAND);
        walker.getAttribute(Attributes.FOLLOW_RANGE).setBaseValue(256.0);
        walker.getNavigation().updatePathfinderMaxVisitedNodes();
        walker.snapTo(from.getX() + 0.5, from.getY(), from.getZ() + 0.5, 0.0F, 0.0F);
        walker.setOnGround(true);
        Path path = walker.getNavigation().createPath(to, 1);
        walker.discard();
        return path;
    }

    /** Real pools, seeds and connectors; only the site checks and the surface height are left out. */
    private static List<PoolElementStructurePiece> assemble(GameTestHelper context, BlockPos centre, long seed) {
        return StructureGameTestSupport.assembleJigsaw(
                context.getLevel(), id(ROOT + "entrance"), centre, 4, 96, seed);
    }

    private static String template(PoolElementStructurePiece piece) {
        return ((GarrisonedPoolElement) piece.getElement()).getTemplateLocation().getPath().substring(ROOT.length());
    }

    private static String room(String template) {
        if (SIDE_ROOMS.contains(template)) {
            return "side_room";
        }
        return template.equals("control_room") ? template : template.split("_")[0];
    }

    private static BlockPos world(PoolElementStructurePiece piece, BlockPos local) {
        return StructureTemplate.transform(
                local, Mirror.NONE, piece.getRotation(), BlockPos.ZERO).offset(piece.getPosition());
    }

    private static List<CyberMondanEntity> guards(ServerLevel level, BoundingBox box) {
        return level.getEntitiesOfClass(CyberMondanEntity.class, AABB.of(box).inflate(2.0));
    }

    private static Structure structure(ServerLevel level) {
        return level.registryAccess().lookupOrThrow(Registries.STRUCTURE)
                .getValueOrThrow(ResourceKey.create(Registries.STRUCTURE, id("conversion_facility")));
    }

    private static BlockPos centre(GameTestHelper context, int index) {
        return context.absolutePos(BlockPos.ZERO).offset(index * 400, 40, DISTANCE);
    }

    private static void forceChunks(ServerLevel level, BlockPos centre, boolean forced) {
        for (int x = (centre.getX() - RADIUS) >> 4; x <= (centre.getX() + RADIUS) >> 4; x++) {
            for (int z = (centre.getZ() - RADIUS) >> 4; z <= (centre.getZ() + RADIUS) >> 4; z++) {
                level.setChunkForced(x, z, forced);
            }
        }
    }

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(DWMReference.MOD_ID, path);
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
