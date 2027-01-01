package com.adamkali.dwm.gametest.client;

import com.adamkali.dwm.render.portal.PortalKey;
import com.adamkali.dwm.render.portal.PortalSceneStore;
import com.adamkali.dwm.render.portal.PortalScheduler;
import com.adamkali.dwm.render.soto.ghost.SotoGhostExterior;
import com.adamkali.dwm.tardis.data.TardisDataLoader;
import com.adamkali.dwm.tardis.data.model.DestinationMode;
import com.adamkali.dwm.tardis.data.model.TardisDataModel;
import com.adamkali.dwm.tardis.data.model.TardisTravelPhase;
import com.adamkali.dwm.tardis.interior.TardisPlotAllocator;
import com.adamkali.dwm.tardis.logic.TardisTravelService;
import com.adamkali.dwm.tardis.portal.PortalShellState;
import com.adamkali.dwm.tardis.portal.PortalStreamKind;
import com.adamkali.dwm.tardis.soto.SotoExteriorSampler;
import com.mojang.blaze3d.platform.NativeImage;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.UUID;
import java.util.function.Predicate;

/**
 * Interior doors open in flight: once the shell has dematerialised the doorway must show the moving time vortex
 * instead of the departed site, and return to the exterior look-out after landing. The doorway must never fall
 * back to the loading placeholder on the way. Saves {@code portal_vortex*.png}.
 */
@ClientGameTestCategory(GameTestCategory.PORTAL)
public class TardisVortexPortalClientGameTest implements FabricClientGameTest {
    private static final int LANDING_WAIT_TICKS = 400;
    /** Sampled square: centred horizontally, and low enough to stay clear of the lintel. */
    private static final int SAMPLE_HALF = 40;
    private static final int SAMPLE_DOWN = 25;
    /** Colours in the palette of {@code core/time_vortex.fsh}. */
    private static final int VORTEX_COLOURS = 10;

    @Override
    public void runTest(ClientGameTestContext context) {
        try (TestSingleplayerContext world = context.worldBuilder().create()) {
            BlockPos start = new BlockPos(0, ClientGameTestSupport.PAD_Y, 4);
            BlockPos landing = start.offset(3, 0, 0);

            ClientGameTestSupport.stage(world.getServer(), "spectator", true);
            TardisSotoPortalClientGameTest.placeLandmarks(world);
            UUID id = ClientGameTestSupport.placeTardisWithOpenDoor(world.getServer(), start);
            // The vortex is sampled across the whole doorway, so both leaves must be open.
            ClientGameTestSupport.setRightDoorOpen(world.getServer(), id, true);
            ClientGameTestSupport.waitForInteriorReady(world.getServer(), start, id);
            view(world, id, 5.5, 5.5, 180);
            ClientGameTestSupport.toggleHud(context);
            ClientGameTestSupport.waitForPortalRendered(context, PortalStreamKind.SOTO, id);
            context.waitTicks(40);
            int[] parked = doorway(ClientGameTestSupport.screenshot(context, "portal_vortex_0_parked"));

            startTravel(world, id);
            int beforeVortex = tickUntil(context, id, "the vortex after dematerialising",
                    TardisTravelService.DEMATERIALISING_DURATION_TICKS, client -> inVortex(id));
            if (beforeVortex < TardisTravelService.DEMATERIALISING_SHELL_REMOVE_AT_TICK - 10) {
                throw new AssertionError("Vortex appeared after " + beforeVortex + " ticks, before the shell was gone");
            }
            if (phase(id) != TardisTravelPhase.DEMATERIALISING) {
                throw new AssertionError("Vortex should start as soon as the shell is gone, not in " + phase(id));
            }
            tickUntil(context, id, "the departed site to be dropped", 40, client -> chunkCount(id) == 0);

            context.waitTicks(5);
            int[] first = doorway(ClientGameTestSupport.screenshot(context, "portal_vortex_1"));
            context.waitTicks(10);
            int[] second = doorway(ClientGameTestSupport.screenshot(context, "portal_vortex_2"));
            assertVortex(first);
            assertVortex(second);
            assertDiffers("parked view and vortex", parked, first);
            assertDiffers("two vortex frames (it must move)", first, second);

            // Close up at an angle: the tunnel wall, not a gap, must fill the doorway away from its axis.
            view(world, id, 5.5, 2.4, 155);
            context.waitTicks(20);
            assertVortex(doorway(ClientGameTestSupport.screenshot(context, "portal_vortex_3_close")));
            view(world, id, 5.5, 5.5, 180);
            tickUntil(context, id, "full flight", TardisTravelService.DEMATERIALISING_DURATION_TICKS,
                    client -> phase(id) == TardisTravelPhase.IN_FLIGHT);
            assertVortex(doorway(ClientGameTestSupport.screenshot(context, "portal_vortex_4_in_flight")));

            land(world, id, landing);
            BlockPos origin = SotoExteriorSampler.footprintOrigin(landing);
            tickUntil(context, id, "the new exterior", LANDING_WAIT_TICKS, client -> {
                SotoGhostExterior ghost = SotoGhostExterior.get(PortalStreamKind.SOTO, id);
                return !inVortex(id) && ghost != null && ghost.chunkCount() > 0 && origin.equals(ghost.footprintOrigin());
            });
            context.waitTicks(40);
            int[] landed = doorway(ClientGameTestSupport.screenshot(context, "portal_vortex_5_landed"));
            assertDiffers("vortex and landed view", second, landed);
            ClientGameTestSupport.assertPortalsStillAvailable(context);
            ClientGameTestSupport.toggleHud(context);
        }
    }

    private static void view(TestSingleplayerContext world, UUID id, double localX, double localZ, int yaw) {
        BlockPos plot = TardisPlotAllocator.plotOrigin(id);
        world.getServer().runCommand(String.format("execute in dwm:tardis run tp @a %.1f %.1f %.1f %d 0",
                plot.getX() + localX, plot.getY() + 1.0, plot.getZ() + localZ, yaw));
    }

    private static void startTravel(TestSingleplayerContext world, UUID id) {
        world.getServer().runOnServer(server -> {
            TardisDataModel model = TardisDataLoader.get(id);
            model.setDestinationMode(DestinationMode.BIOME);
            model.selectedBiome = "minecraft:plains";
            InteractionResult result = TardisTravelService.startTravel(id, server, true);
            if (result != InteractionResult.SUCCESS) {
                throw new AssertionError("Travel did not start: " + result + " "
                        + TardisTravelService.peekLastTravelFailureReason());
            }
        });
    }

    private static void land(TestSingleplayerContext world, UUID id, BlockPos landing) {
        world.getServer().runOnServer(server -> {
            InteractionResult result = TardisTravelService.materialiseAt(id, server, server.overworld(), landing, 0);
            if (result != InteractionResult.SUCCESS) {
                throw new AssertionError("Expected to land at " + landing + ", got " + result);
            }
        });
    }

    private static TardisTravelPhase phase(UUID id) {
        TardisDataModel model = TardisDataLoader.get(id);
        return model == null ? TardisTravelPhase.IDLE : model.getTravelPhase();
    }

    private static boolean inVortex(UUID id) {
        PortalShellState shell = PortalSceneStore.getShell(PortalStreamKind.SOTO, id);
        return shell != null && shell.inVortex();
    }

    private static int chunkCount(UUID id) {
        SotoGhostExterior ghost = SotoGhostExterior.get(PortalStreamKind.SOTO, id);
        return ghost == null ? 0 : ghost.chunkCount();
    }

    /** Ticks until {@code done}, failing if the doorway ever has no rendered portal (placeholder flash). */
    private static int tickUntil(
            ClientGameTestContext context, UUID id, String what, int maxTicks, Predicate<Minecraft> done) {
        for (int tick = 0; tick < maxTicks; tick++) {
            if (!context.computeOnClient(client -> PortalScheduler.peekCompositeTexture(PortalKey.soto(id)).available())) {
                throw new AssertionError("Doorway fell back to the placeholder while waiting for " + what);
            }
            if (context.computeOnClient(done::test)) {
                return tick;
            }
            context.waitTicks(1);
        }
        throw new AssertionError("Timed out waiting for " + what);
    }

    private static int[] doorway(Path screenshot) {
        try (InputStream input = Files.newInputStream(screenshot); NativeImage image = NativeImage.read(input)) {
            int[] pixels = new int[4 * SAMPLE_HALF * SAMPLE_HALF];
            int at = 0;
            for (int y = image.getHeight() / 2 + SAMPLE_DOWN - SAMPLE_HALF;
                 y < image.getHeight() / 2 + SAMPLE_DOWN + SAMPLE_HALF; y++) {
                for (int x = image.getWidth() / 2 - SAMPLE_HALF; x < image.getWidth() / 2 + SAMPLE_HALF; x++) {
                    pixels[at++] = image.getPixel(x, y) & 0xFFFFFF;
                }
            }
            return pixels;
        } catch (IOException e) {
            throw new AssertionError("Could not read " + screenshot, e);
        }
    }

    /**
     * Blue is the strongest channel everywhere, and the area is textured rather than one flat colour, using only
     * the flat palette colours (pixel art, no gradients).
     */
    private static void assertVortex(int[] pixels) {
        int blue = 0;
        int min = 255 * 3;
        int max = 0;
        for (int rgb : pixels) {
            int r = rgb >> 16 & 0xFF;
            int g = rgb >> 8 & 0xFF;
            int b = rgb & 0xFF;
            if (b > r && b > g) {
                blue++;
            }
            min = Math.min(min, r + g + b);
            max = Math.max(max, r + g + b);
        }
        if (blue < pixels.length * 0.95 || max - min < 90) {
            throw new AssertionError("Doorway does not show the vortex: " + blue + " of " + pixels.length
                    + " pixels are blue, brightness range " + min + ".." + max);
        }
        long colours = Arrays.stream(pixels).distinct().count();
        if (colours > VORTEX_COLOURS) {
            throw new AssertionError("Vortex must use at most " + VORTEX_COLOURS + " flat colours, found " + colours);
        }
    }

    private static void assertDiffers(String what, int[] a, int[] b) {
        int changed = 0;
        for (int i = 0; i < a.length; i++) {
            int delta = Math.abs((a[i] >> 16 & 0xFF) - (b[i] >> 16 & 0xFF))
                    + Math.abs((a[i] >> 8 & 0xFF) - (b[i] >> 8 & 0xFF))
                    + Math.abs((a[i] & 0xFF) - (b[i] & 0xFF));
            if (delta > 12) {
                changed++;
            }
        }
        if (changed < a.length / 4) {
            throw new AssertionError("Expected a visible change between " + what + "; only " + changed
                    + " of " + a.length + " pixels changed");
        }
    }
}
