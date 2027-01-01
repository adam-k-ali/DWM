package com.adamkali.dwm.gametest;

import com.adamkali.dwm.DWMReference;
import com.adamkali.dwm.entity.CyberMondanEntity;
import com.adamkali.dwm.entity.DWMEntityTypes;
import com.mojang.datafixers.util.Pair;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.ProblemReporter;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.pig.Pig;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElement;
import net.minecraft.world.level.levelgen.structure.templatesystem.LiquidSettings;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Placement and guard behaviour of Mondas homesteads and Cyberman posts (DWM-087). Everything is built on floors
 * far away from the other tests, because the structures are larger than a test plot and the guards would hunt
 * other tests' mobs.
 */
public class MondasSurfaceLandmarkGameTests {
    private static final int FLOOR_DISTANCE = 5000;
    private static final int FLOOR_SPACING = 200;
    private static final int FLOOR_RADIUS = 28;

    @GameTest(structure = "fabric-gametest-api-v1:empty")
    public void homesteadsAreUnguardedAndTheirChestCanBeReached(GameTestHelper context) {
        BlockPos centre = floor(context, 0);
        onceLoaded(context, () -> {
            for (StructurePoolElement element : elements(context, "mondas/mondas_homestead", 2)) {
                for (Rotation rotation : Rotation.values()) {
                    BoundingBox box = place(context, element, centre, rotation);
                    assertReachableChest(context, element, box, "chests/mondas/homestead");
                    check(guards(context, box).isEmpty(), element + " has guards");
                    clear(context, box);
                }
            }
            release(context, centre);
        });
    }

    @GameTest(structure = "fabric-gametest-api-v1:empty")
    public void postsAreMannedAndTheirChestCanBeReached(GameTestHelper context) {
        BlockPos centre = floor(context, 1);
        onceLoaded(context, () -> {
            for (StructurePoolElement element : elements(context, "mondas/cyberman_post", 2)) {
                Set<Integer> sizes = new HashSet<>();
                for (int shift = 0; shift < 3; shift++) {
                    for (Rotation rotation : Rotation.values()) {
                        BoundingBox box = place(context, element, centre.east(shift), rotation);
                        List<CyberMondanEntity> guards = guards(context, box);
                        sizes.add(guards.size());
                        check(guards.size() >= 3 && guards.size() <= 6, element + " has " + guards.size() + " guards");
                        check(guards.stream().map(CyberMondanEntity::getSquad).distinct().count() == 1
                                && guards.getFirst().getSquad() != null, "guards of one post must alert each other");
                        for (CyberMondanEntity guard : guards) {
                            check(guard.isPersistenceRequired(), "a guard must not despawn");
                            check(guard.blockPosition().equals(guard.getPost()), "a guard must start at its post");
                            check(context.getLevel().noCollision(guard), "a guard is stuck in a wall at " + guard.getPost());
                            check(!context.getLevel().getBlockState(guard.getPost().below()).isAir(), "a guard has no floor");
                        }
                        guards.forEach(CyberMondanEntity::discard);
                        assertReachableChest(context, element, box, "chests/mondas/cyberman_post");
                        clear(context, box);
                    }
                }
                // Rolls are seeded by position and test positions are random, so keep sampling until two differ.
                for (int extra = 0; extra < 32 && sizes.size() == 1; extra++) {
                    BlockPos shifted = centre.offset(extra % 8 - 4, 0, extra / 8 + 1);
                    BoundingBox box = place(context, element, shifted, Rotation.NONE);
                    sizes.add(guards(context, box).size());
                    clear(context, box);
                }
                check(sizes.size() > 1, element + " always has the same number of guards");
            }
            release(context, centre);
        });
    }

    /** A post on a chunk border is placed once per chunk; its guards must appear once and still be one squad. */
    @GameTest(structure = "fabric-gametest-api-v1:empty")
    public void guardsSpawnOnceAcrossChunkBoxes(GameTestHelper context) {
        BlockPos centre = floor(context, 2);
        onceLoaded(context, () -> {
            for (StructurePoolElement element : elements(context, "mondas/cyberman_post", 2)) {
                BoundingBox box = place(context, element, centre, Rotation.NONE);
                Set<BlockPos> whole = posts(guards(context, box));
                clear(context, box);

                int middle = box.getCenter().getX();
                place(context, element, centre, Rotation.NONE,
                        new BoundingBox(box.minX(), box.minY(), box.minZ(), middle, box.maxY(), box.maxZ()));
                place(context, element, centre, Rotation.NONE,
                        new BoundingBox(middle + 1, box.minY(), box.minZ(), box.maxX(), box.maxY(), box.maxZ()));
                List<CyberMondanEntity> halves = guards(context, box);
                check(halves.size() == whole.size() && posts(halves).equals(whole),
                        "placed in halves: " + posts(halves) + ", in one go: " + whole);
                check(halves.stream().map(CyberMondanEntity::getSquad).distinct().count() == 1, "the halves are two squads");
                clear(context, box);
            }
            release(context, centre);
        });
    }

    /** A pig stands in for the player, because the mock player is always creative. */
    @GameTest(structure = "fabric-gametest-api-v1:empty", maxTicks = 1200)
    public void guardsAnswerOneSightingAndGoBackToTheirPosts(GameTestHelper context) {
        BlockPos centre = floor(context, 3);
        UUID garrison = UUID.randomUUID();
        List<CyberMondanEntity> guards = List.of(
                guard(context, centre.west(3), garrison, 0), guard(context, centre.east(3), garrison, 1),
                guard(context, centre.north(3), garrison, 2));
        Pig pig = EntityTypes.PIG.create(context.getLevel(), EntitySpawnReason.COMMAND);
        pig.setNoAi(true);
        pig.getAttribute(Attributes.MAX_HEALTH).setBaseValue(1000.0);
        pig.setHealth(1000.0F);
        pig.snapTo(centre.getX() + 0.5, centre.getY(), centre.getZ() + 14.5, 0.0F, 0.0F);

        context.startSequence()
                .thenIdle(100)
                .thenExecute(() -> failingTest(context, () -> {
                    guards.forEach(guard -> check(isAtPost(guard), "an idle guard must stay at its post"));
                    context.getLevel().addFreshEntity(pig);
                    guards.getFirst().setTarget(pig);
                }))
                .thenWaitUntil(() -> guards.forEach(guard -> context.assertTrue(
                        guard.getTarget() == pig && guard.distanceTo(pig) < 5.0, "Every guard should attack")))
                .thenExecute(pig::discard)
                .thenWaitUntil(() -> guards.forEach(guard -> context.assertTrue(
                        isAtPost(guard), "Every guard should go back to its own post")))
                .thenIdle(60)
                .thenExecute(() -> failingTest(context, () -> {
                    guards.forEach(guard -> check(isAtPost(guard), "a guard left its post again"));
                    guards.forEach(CyberMondanEntity::discard);
                    release(context, centre);
                }))
                .thenSucceed();
    }

    @GameTest(structure = "fabric-gametest-api-v1:empty")
    public void guardSurvivesSaveAndLoad(GameTestHelper context) {
        CyberMondanEntity original = EntityDefinitionGameTestSupport.spawnOnGrass(context, DWMEntityTypes.CYBERMONDAN);
        BlockPos post = original.blockPosition();
        original.joinSquad(UUID.randomUUID(), 0, true);
        original.guard(post, 90.0F);
        check(!original.isSquadLeader(), "a guard must not lead a march");
        TagValueOutput output = TagValueOutput.createWithContext(
                ProblemReporter.DISCARDING, context.getLevel().registryAccess());
        original.saveWithoutId(output);
        CyberMondanEntity reloaded = DWMEntityTypes.CYBERMONDAN.create(context.getLevel(), EntitySpawnReason.LOAD);
        reloaded.load(TagValueInput.create(
                ProblemReporter.DISCARDING, context.getLevel().registryAccess(), output.buildResult()));
        check(post.equals(reloaded.getPost()) && !reloaded.isSquadLeader(), "post lost on reload");
        original.discard();
        context.succeed();
    }

    /** Mobs in a chunk that has only just been loaded can't be looked up yet. */
    private static void onceLoaded(GameTestHelper context, Runnable test) {
        context.startSequence().thenIdle(20).thenExecute(() -> failingTest(context, test)).thenSucceed();
    }

    /** An {@link AssertionError} thrown inside a sequence crashes the whole run; report it as a test failure. */
    private static void failingTest(GameTestHelper context, Runnable test) {
        try {
            test.run();
        } catch (AssertionError e) {
            throw context.assertionException(Component.literal(String.valueOf(e.getMessage())));
        }
    }

    private static boolean isAtPost(CyberMondanEntity guard) {
        return guard.position().distanceTo(Vec3.atBottomCenterOf(guard.getPost())) < 1.0;
    }

    private static CyberMondanEntity guard(GameTestHelper context, BlockPos post, UUID garrison, int slot) {
        CyberMondanEntity guard = DWMEntityTypes.CYBERMONDAN.create(context.getLevel(), EntitySpawnReason.STRUCTURE);
        guard.snapTo(post.getX() + 0.5, post.getY(), post.getZ() + 0.5, 0.0F, 0.0F);
        guard.joinSquad(garrison, slot, false);
        guard.guard(post, 0.0F);
        guard.setPersistenceRequired();
        context.getLevel().addFreshEntity(guard);
        return guard;
    }

    private static List<StructurePoolElement> elements(GameTestHelper context, String pool, int expected) {
        List<StructurePoolElement> elements = context.getLevel().registryAccess().lookupOrThrow(Registries.TEMPLATE_POOL)
                .getValueOrThrow(ResourceKey.create(Registries.TEMPLATE_POOL, id(pool)))
                .getTemplates().stream().map(Pair::getFirst).toList();
        check(elements.size() == expected, pool + " has " + elements.size() + " templates");
        return elements;
    }

    private static BoundingBox place(GameTestHelper context, StructurePoolElement element, BlockPos centre, Rotation rotation) {
        BoundingBox box = element.getBoundingBox(context.getLevel().getStructureTemplateManager(), position(centre), rotation);
        place(context, element, centre, rotation, box);
        return box;
    }

    /** Template layer 0 replaces the top of the ground, as it does in world generation. */
    private static BlockPos position(BlockPos centre) {
        return centre.below();
    }

    private static void place(
            GameTestHelper context, StructurePoolElement element, BlockPos centre, Rotation rotation, BoundingBox box
    ) {
        ServerLevel level = context.getLevel();
        BlockPos position = position(centre);
        element.place(level.getStructureTemplateManager(), level, level.structureManager(), level.getChunkSource().getGenerator(),
                position, position, rotation, box, RandomSource.create(7L), LiquidSettings.APPLY_WATERLOGGING, false);
    }

    /** Walks from outside each corner of the building to the chest, as a mob without wings or a pickaxe would. */
    private static void assertReachableChest(
            GameTestHelper context, StructurePoolElement element, BoundingBox box, String lootTable
    ) {
        ServerLevel level = context.getLevel();
        List<ChestBlockEntity> chests = cells(box).stream()
                .map(level::getBlockEntity).filter(ChestBlockEntity.class::isInstance).map(ChestBlockEntity.class::cast).toList();
        check(chests.size() == 1, element + " has " + chests.size() + " chests");
        ChestBlockEntity chest = chests.getFirst();
        check(ResourceKey.create(Registries.LOOT_TABLE, id(lootTable)).equals(chest.getLootTable()),
                element + " has loot " + chest.getLootTable());

        Mob walker = EntityTypes.ZOMBIE.create(level, EntitySpawnReason.COMMAND);
        walker.getAttribute(Attributes.FOLLOW_RANGE).setBaseValue(64.0);
        walker.getNavigation().updatePathfinderMaxVisitedNodes();
        walker.snapTo(box.minX() - 2.5, box.minY() + 1.0, box.minZ() - 2.5, 0.0F, 0.0F);
        walker.setOnGround(true);
        Path path = walker.getNavigation().createPath(chest.getBlockPos(), 1);
        check(path != null && path.canReach(), "no way to the chest of " + element + ", path " + path);
        walker.discard();
    }

    private static List<CyberMondanEntity> guards(GameTestHelper context, BoundingBox box) {
        return context.getLevel().getEntitiesOfClass(CyberMondanEntity.class, AABB.of(box).inflate(2.0));
    }

    private static Set<BlockPos> posts(List<CyberMondanEntity> guards) {
        Set<BlockPos> posts = new HashSet<>();
        guards.forEach(guard -> posts.add(guard.getPost()));
        return posts;
    }

    private static List<BlockPos> cells(BoundingBox box) {
        return BlockPos.betweenClosedStream(box).map(BlockPos::immutable).toList();
    }

    /** Removes the building and its guards and closes the ground again. */
    private static void clear(GameTestHelper context, BoundingBox box) {
        ServerLevel level = context.getLevel();
        guards(context, box).forEach(CyberMondanEntity::discard);
        for (BlockPos pos : cells(box)) {
            BlockState state = (pos.getY() == box.minY() ? Blocks.STONE : Blocks.AIR).defaultBlockState();
            // No neighbour updates or block entity drops, so half-removed beds and doors leave nothing behind.
            level.setBlock(pos, state, 2 | 16 | 32 | 256);
        }
    }

    private static BlockPos floor(GameTestHelper context, int index) {
        ServerLevel level = context.getLevel();
        BlockPos centre = context.absolutePos(new BlockPos(4, 2, 4))
                .offset(index * FLOOR_SPACING, 0, FLOOR_DISTANCE);
        forceChunks(level, centre, true);
        for (BlockPos pos : BlockPos.betweenClosed(
                centre.offset(-FLOOR_RADIUS, -1, -FLOOR_RADIUS), centre.offset(FLOOR_RADIUS, -1, FLOOR_RADIUS))) {
            level.setBlock(pos, Blocks.STONE.defaultBlockState(), 2);
        }
        return centre;
    }

    private static void release(GameTestHelper context, BlockPos centre) {
        forceChunks(context.getLevel(), centre, false);
    }

    private static void forceChunks(ServerLevel level, BlockPos centre, boolean forced) {
        for (int x = (centre.getX() - FLOOR_RADIUS) >> 4; x <= (centre.getX() + FLOOR_RADIUS) >> 4; x++) {
            for (int z = (centre.getZ() - FLOOR_RADIUS) >> 4; z <= (centre.getZ() + FLOOR_RADIUS) >> 4; z++) {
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
