package com.adamkali.dwm.gametest;

import com.adamkali.dwm.entity.DWMEntityTypes;
import com.adamkali.dwm.entity.WeepingAngelEntity;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

public class WeepingAngelGameTests {
    private static void floor(GameTestHelper context) {
        for (int x = 0; x <= 7; x++) {
            for (int z = 0; z <= 7; z++) {
                context.setBlock(new BlockPos(x, 0, z), Blocks.STONE.defaultBlockState());
            }
        }
    }

    private static WeepingAngelEntity angel(GameTestHelper context, double x, double z, float yaw) {
        WeepingAngelEntity angel = context.spawn(DWMEntityTypes.WEEPING_ANGEL, new Vec3(x, 1, z));
        angel.setYRot(yaw);
        angel.setYHeadRot(yaw);
        angel.setXRot(0);
        return angel;
    }

    @SuppressWarnings("removal")
    private static ServerPlayer playerAt(GameTestHelper context, double x, double z, float yaw) {
        ServerPlayer player = context.makeMockServerPlayerInLevel();
        place(context, player, x, z, yaw);
        return player;
    }

    private static void place(GameTestHelper context, ServerPlayer player, double x, double z, float yaw) {
        Vec3 pos = context.absoluteVec(new Vec3(x, 1, z));
        player.setPos(pos.x, pos.y, pos.z);
        player.setYRot(yaw);
        player.setYHeadRot(yaw);
        player.setXRot(0);
    }

    @GameTest(structure = "fabric-gametest-api-v1:empty", maxTicks = 100)
    public void freezesWhileAPlayerLooksAndThawsWhenTheyLookAway(GameTestHelper context) {
        floor(context);
        WeepingAngelEntity angel = angel(context, 4.5, 6.5, 0);
        // Yaw 0 faces +Z, towards the angel; yaw 180 faces away.
        ServerPlayer player = playerAt(context, 4.5, 2.5, 0);
        context.runAfterDelay(5, () -> {
            context.assertTrue(angel.isFrozen(), "angel must freeze while watched");
            place(context, player, 4.5, 2.5, 180);
        });
        context.runAfterDelay(10, () -> {
            context.assertTrue(!angel.isFrozen(), "angel must thaw once nobody is looking");
            context.succeed();
        });
    }

    @GameTest(structure = "fabric-gametest-api-v1:empty", maxTicks = 60)
    public void angelsWithUncoveredEyesFreezeEachOther(GameTestHelper context) {
        floor(context);
        WeepingAngelEntity a = angel(context, 4.5, 1.5, 0);
        WeepingAngelEntity b = angel(context, 4.5, 6.5, 180);
        a.setReach(1.0F);
        b.setReach(1.0F);
        context.runAfterDelay(5, () -> {
            context.assertTrue(a.isFrozen() && b.isFrozen(), "mutually watching angels must both freeze");
            context.succeed();
        });
    }

    @GameTest(structure = "fabric-gametest-api-v1:empty", maxTicks = 60)
    public void angelHidingItsEyesDoesNotObserve(GameTestHelper context) {
        floor(context);
        WeepingAngelEntity hidden = angel(context, 4.5, 1.5, 0);
        WeepingAngelEntity other = angel(context, 4.5, 6.5, 180);
        hidden.setReach(0.0F);
        other.setReach(0.0F);
        context.runAfterDelay(5, () -> {
            context.assertTrue(!hidden.isFrozen() && !other.isFrozen(),
                    "angels hiding their eyes must not freeze each other");
            context.succeed();
        });
    }
}
