package com.adamkali.dwm.gametest.client;

import com.adamkali.dwm.block.entities.TardisBlockEntity;
import com.adamkali.dwm.tardis.data.TardisDataLoader;
import com.adamkali.dwm.tardis.interior.TardisDimensions;
import com.adamkali.dwm.tardis.interior.TardisInteriorService;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.core.BlockPos;

import java.util.UUID;

/**
 * Owning a TARDIS in one singleplayer world must not stop the player claiming one in the next world opened in the same
 * session, and the first world must still remember its owner when it is reopened. No screenshots.
 */
@ClientGameTestCategory(GameTestCategory.ITEMS_UI)
public class TardisClaimAcrossWorldsClientGameTest implements FabricClientGameTest {
    private static final BlockPos TARDIS_POS = new BlockPos(0, ClientGameTestSupport.CAMERA_Y, 8);

    @Override
    public void runTest(ClientGameTestContext context) {
        TestWorldSave firstSave;
        UUID firstTardis;
        try (TestSingleplayerContext first = context.worldBuilder().create()) {
            firstSave = first.getWorldSave();
            firstTardis = enterNewTardis(context, first.getServer());
            assertOwned(first.getServer(), firstTardis, "the first world's TARDIS");
        }

        try (TestSingleplayerContext second = context.worldBuilder().create()) {
            UUID secondTardis = enterNewTardis(context, second.getServer());
            assertOwned(second.getServer(), secondTardis, "a TARDIS in a second world");
            if (second.getServer().computeOnServer(minecraft -> TardisDataLoader.get(firstTardis)) != null) {
                throw new AssertionError("The second world can see the first world's TARDIS");
            }
        }

        try (TestSingleplayerContext reopened = firstSave.open()) {
            assertOwned(reopened.getServer(), firstTardis, "the first world's TARDIS after reopening it");
        }
    }

    private static UUID enterNewTardis(ClientGameTestContext context, TestServerContext server) {
        ClientGameTestSupport.stage(server, "creative");
        UUID id = ClientGameTestSupport.placeTardisWithOpenDoor(server, TARDIS_POS);
        server.runOnServer(minecraft -> {
            var level = minecraft.overworld();
            var player = minecraft.getPlayerList().getPlayers().getFirst();
            if (!(level.getBlockEntity(TARDIS_POS) instanceof TardisBlockEntity shell)
                    || !TardisInteriorService.tryEnterFromExterior(player, level, shell)) {
                throw new AssertionError("Expected the player to enter TARDIS " + id);
            }
        });
        context.waitFor(client -> client.level != null && TardisDimensions.isTardisWorld(client.level.dimension()));
        return id;
    }

    private static void assertOwned(TestServerContext server, UUID tardisId, String what) {
        server.runOnServer(minecraft -> {
            UUID player = minecraft.getPlayerList().getPlayers().getFirst().getUUID();
            var model = TardisDataLoader.get(tardisId);
            if (model == null || !player.equals(model.ownerUuid)) {
                throw new AssertionError("Expected the player to own " + what + ", owner is "
                        + (model == null ? "missing (no TARDIS data)" : model.ownerUuid));
            }
        });
    }
}
