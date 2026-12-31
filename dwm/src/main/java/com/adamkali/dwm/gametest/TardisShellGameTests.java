package com.adamkali.dwm.gametest;

import com.adamkali.dwm.block.DWMBlocks;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.level.block.state.properties.RotationSegment;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.util.Mth;
import com.adamkali.dwm.block.TardisShellPartBlock;
import com.adamkali.dwm.block.TardisBlock;
import com.adamkali.dwm.block.entities.TardisBlockEntity;
import com.adamkali.dwm.item.DWMDataComponents;
import com.adamkali.dwm.item.DWMItems;
import com.adamkali.dwm.item.SonicTardisLogic;
import com.adamkali.dwm.tardis.data.TardisDataLoader;
import com.adamkali.dwm.tardis.data.model.TardisChameleonVariant;
import com.adamkali.dwm.tardis.data.model.TardisDataModel;
import com.adamkali.dwm.tardis.interior.TardisInteriorService;
import com.adamkali.dwm.tardis.logic.TardisLogic;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.UUID;

/** The exterior shell beyond its base block. A placed shell has rotation 0, so its doors face north. */
public class TardisShellGameTests {
    private static final BlockPos SHELL = new BlockPos(3, 2, 3);
    /** Front face, one cell up and one to the side of the base block. */
    private static final BlockPos UPPER_SIDE = SHELL.offset(1, 2, -1);

    @GameTest(structure = "fabric-gametest-api-v1:empty")
    public void shellFillsFreeCellsAndLeavesBlocksAlone(GameTestHelper context) {
        BlockPos wall = SHELL.east();
        context.setBlock(wall, Blocks.STONE);
        place(context);

        context.assertBlockPresent(Blocks.STONE, wall);
        context.assertBlockPresent(DWMBlocks.TARDIS_SHELL_PART, SHELL.above(3));
        context.assertBlockPresent(DWMBlocks.TARDIS_SHELL_PART, UPPER_SIDE);
        // The models have no particle texture, so any terrain particle would be the missing one.
        context.assertTrue(!context.getBlockState(SHELL).shouldSpawnTerrainParticles()
                && !context.getBlockState(UPPER_SIDE).shouldSpawnTerrainParticles(), "No terrain particles");

        context.setBlock(SHELL, Blocks.AIR);
        context.assertBlockPresent(Blocks.STONE, wall);
        for (BlockPos pos : BlockPos.betweenClosed(SHELL.offset(-1, 0, -1), SHELL.offset(1, 3, 1))) {
            context.assertBlockNotPresent(DWMBlocks.TARDIS_SHELL_PART, pos);
        }
        context.succeed();
    }

    @GameTest(structure = "fabric-gametest-api-v1:empty")
    public void clickingAnyPartWorksTheTardis(GameTestHelper context) {
        UUID tardisId = place(context);
        TardisDataModel model = TardisDataLoader.get(tardisId);
        BlockPos part = context.absolutePos(UPPER_SIDE);
        Player player = context.makeMockPlayer(GameType.SURVIVAL);
        Vec3 face = new Vec3(part.getX() + 0.2, part.getY() + 0.5, part.getZ() + 1.0 - 0.375);
        player.setPos(face.x, face.y - player.getEyeHeight(), face.z - 2.0);

        click(context, part, face, player);
        context.assertTrue(model.doorState.isOpen, "Clicking an upper side part opens a door");

        context.assertTrue(SonicTardisLogic.isTardisTarget(context.getBlockState(UPPER_SIDE).getBlock()),
                "The sonic recognises a part");

        ItemStack key = new ItemStack(DWMItems.TARDIS_KEY);
        model.ownerUuid = player.getUUID();
        player.setItemInHand(InteractionHand.MAIN_HAND, key);
        DWMItems.TARDIS_KEY.useOn(new UseOnContext(player, InteractionHand.MAIN_HAND,
                new BlockHitResult(face, net.minecraft.core.Direction.NORTH, part, false)));
        context.assertTrue(tardisId.equals(player.getMainHandItem().get(DWMDataComponents.BOUND_TARDIS_ID)),
                "A key binds through a part");
        context.succeed();
    }

    @GameTest(structure = "fabric-gametest-api-v1:empty")
    public void onlyTheDoorwayOpens(GameTestHelper context) {
        UUID tardisId = place(context);
        Vec3 centre = Vec3.atBottomCenterOf(context.absolutePos(SHELL));
        AABB front = player(centre.add(0.0, 0.0, -0.8));
        AABB side = player(centre.add(1.0, 0.0, 0.0));
        context.assertTrue(!context.getLevel().noCollision(front), "A shut door is solid");

        TardisLogic.toggleDoor(tardisId);
        for (int i = 0; i < 25; i++) {
            TardisLogic.updateDoorState(tardisId);
        }
        context.assertTrue(context.getLevel().noCollision(front), "An open door can be walked through");
        context.assertTrue(!context.getLevel().noCollision(side), "The walls stay solid");
        context.succeed();
    }

    @GameTest(structure = "fabric-gametest-api-v1:empty")
    public void leavingPutsThePlayerClearOfTheShell(GameTestHelper context) {
        place(context);
        Player player = context.makeMockPlayer(GameType.SURVIVAL);
        BlockPos base = context.absolutePos(SHELL);
        Vec3 exit = TardisInteriorService.exitPosition(player, context.getLevel(), base, 0);
        context.assertTrue(exit.z < base.getZ(), "Exit is in front of the north-facing doors");
        context.assertTrue(context.getLevel().noCollision(player(exit)), "Exit does not overlap the shut shell");
        context.succeed();
    }

    @GameTest(structure = "fabric-gametest-api-v1:empty")
    public void breakingAPartTakesTheWholeShell(GameTestHelper context) {
        place(context);
        BlockPos part = context.absolutePos(UPPER_SIDE);
        context.getLevel().getBlockState(part).getBlock().playerWillDestroy(
                context.getLevel(), part, context.getLevel().getBlockState(part),
                context.makeMockPlayer(GameType.CREATIVE));
        context.assertBlockNotPresent(DWMBlocks.TARDIS_BLOCK, SHELL);
        context.assertBlockNotPresent(DWMBlocks.TARDIS_SHELL_PART, SHELL.above());
        context.succeed();
    }

    /** A part told its base is gone must not turn to air there and then: that plays the block breaking. */
    @GameTest(structure = "fabric-gametest-api-v1:empty")
    public void orphanedPartsAreClearedWithoutBreaking(GameTestHelper context) {
        place(context);
        BlockPos part = context.absolutePos(UPPER_SIDE);
        // Flags that skip the base block's clean-up, which leaves every part behind.
        context.getLevel().setBlock(context.absolutePos(SHELL), Blocks.AIR.defaultBlockState(),
                Block.UPDATE_CLIENTS | Block.UPDATE_SKIP_BLOCK_ENTITY_SIDEEFFECTS | Block.UPDATE_KNOWN_SHAPE);
        context.assertBlockPresent(DWMBlocks.TARDIS_SHELL_PART, UPPER_SIDE);

        BlockState state = context.getLevel().getBlockState(part);
        BlockState updated = state.updateShape(context.getLevel(), context.getLevel(), part, Direction.DOWN,
                part.below(), context.getLevel().getBlockState(part.below()), context.getLevel().getRandom());
        context.assertTrue(updated == state, "A neighbour update must leave the part to be removed quietly");
        context.succeedWhen(() -> context.assertBlockNotPresent(DWMBlocks.TARDIS_SHELL_PART, UPPER_SIDE));
    }

    /** Real ray casts from three blocks out, checked against the server's limit on where a click may land. */
    @GameTest(structure = "fabric-gametest-api-v1:empty")
    public void theWholeShellCanBeAimedAt(GameTestHelper context) {
        place(context);
        BlockPos base = context.absolutePos(SHELL);
        Player player = context.makeMockPlayer(GameType.SURVIVAL);
        for (int rotation : new int[]{0, 2}) {
            context.setBlock(SHELL, DWMBlocks.TARDIS_BLOCK.defaultBlockState()
                    .setValue(TardisBlock.FACING_ROTATION, rotation));
            // {lateral, height, forward} of the target, then of the eye, relative to the shell and its doors.
            double[][][] rays = {
                    {{0.0, 2.5, 0.5}, {0.0, 2.5, 3.5}},
                    {{-0.6, 1.5, 0.5}, {-0.6, 1.5, 3.5}},
                    {{0.6, 1.5, 0.5}, {0.6, 1.5, 3.5}},
                    {{0.5, 3.2, 0.0}, {3.5, 3.2, 0.0}},
                    {{0.0, 1.0, -0.5}, {0.0, 1.0, -3.5}},
                    {{0.0, 3.6, 0.0}, {0.0, 3.6, 3.0}},
            };
            for (double[][] ray : rays) {
                Vec3 eye = shellPoint(base, rotation, ray[1]);
                BlockHitResult hit = context.getLevel().clip(new ClipContext(eye, shellPoint(base, rotation, ray[0]),
                        ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, player));
                String name = "Rotation " + rotation + " aiming at " + java.util.Arrays.toString(ray[0]);
                context.assertTrue(hit.getType() == HitResult.Type.BLOCK, name + " misses");
                BlockState state = context.getLevel().getBlockState(hit.getBlockPos());
                context.assertTrue(TardisShellPartBlock.basePos(hit.getBlockPos(), state).equals(base), name + " hits elsewhere");
                Vec3 offset = hit.getLocation().subtract(Vec3.atCenterOf(hit.getBlockPos()));
                context.assertTrue(Math.abs(offset.x) <= 1.0 && Math.abs(offset.y) <= 1.0 && Math.abs(offset.z) <= 1.0,
                        name + " is too far from its block for the server");
            }
        }
        context.succeed();
    }

    @GameTest(structure = "fabric-gametest-api-v1:empty")
    public void aShellLandingOnSomeoneMovesThemOut(GameTestHelper context) {
        place(context);
        BlockPos base = context.absolutePos(SHELL);
        Zombie zombie = context.spawnWithNoFreeWill(EntityTypes.ZOMBIE, SHELL.south());
        context.assertTrue(!context.getLevel().noCollision(zombie), "Starts inside the shell");

        TardisInteriorService.moveOutOfShell(context.getLevel(), base, 0);
        context.assertTrue(context.getLevel().noCollision(zombie), "Ends up outside it");
        context.succeed();
    }

    private static Vec3 shellPoint(BlockPos base, int rotation, double[] point) {
        double yaw = RotationSegment.convertToDegrees(rotation) * Mth.DEG_TO_RAD;
        return new Vec3(
                base.getX() + 0.5 + Math.sin(yaw) * point[2] + Math.cos(yaw) * point[0],
                base.getY() + point[1],
                base.getZ() + 0.5 - Math.cos(yaw) * point[2] + Math.sin(yaw) * point[0]);
    }

    /** A police box standing on a floor. */
    private static UUID place(GameTestHelper context) {
        TardisDataLoader.tardisSaveDirectory = context.getLevel().getServer().getWorldPath(LevelResource.ROOT).resolve("gametest_tardis_data");
        for (BlockPos pos : BlockPos.betweenClosed(SHELL.offset(-2, -1, -3), SHELL.offset(2, -1, 2))) {
            context.setBlock(pos, Blocks.STONE);
        }
        context.setBlock(SHELL, DWMBlocks.TARDIS_BLOCK);
        if (!(context.getLevel().getBlockEntity(context.absolutePos(SHELL)) instanceof TardisBlockEntity tardis)) {
            throw new AssertionError("Expected placed TARDIS block entity");
        }
        UUID tardisId = tardis.getTardisId();
        TardisLogic.setVariant(tardisId, TardisChameleonVariant.FIRST_DOCTOR_BOX);
        return tardisId;
    }

    private static void click(GameTestHelper context, BlockPos pos, Vec3 hit, Player player) {
        context.getLevel().getBlockState(pos).useWithoutItem(context.getLevel(), player,
                new BlockHitResult(hit, net.minecraft.core.Direction.NORTH, pos, false));
    }

    private static AABB player(Vec3 feet) {
        return new AABB(feet.x - 0.3, feet.y + 0.13, feet.z - 0.3, feet.x + 0.3, feet.y + 1.93, feet.z + 0.3);
    }
}
