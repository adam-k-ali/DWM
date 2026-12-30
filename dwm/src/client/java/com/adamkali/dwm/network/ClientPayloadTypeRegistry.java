package com.adamkali.dwm.network;

import com.adamkali.dwm.ClientTardis;
import com.adamkali.dwm.network.TardisAdminListS2CPayload;
import com.adamkali.dwm.network.TardisAdminDetailS2CPayload;
import com.adamkali.dwm.gui.TardisAdminScreen;
import com.adamkali.dwm.gui.ArsMapState;
import com.adamkali.dwm.gui.ArsScreen;
import com.adamkali.dwm.render.chalkboard.ChalkTextures;
import com.adamkali.dwm.network.OpenChalkboardScreen;
import com.adamkali.dwm.gui.ChalkboardScreen;
import com.adamkali.dwm.gui.PlayerLocatorScreen;
import com.adamkali.dwm.gui.TardisChameleonGui;
import com.adamkali.dwm.gui.WaypointScreen;
import com.adamkali.dwm.render.SonicPingClientFx;
import com.adamkali.dwm.render.SonicScanHud;
import com.adamkali.dwm.render.portal.PortalPerfStats;
import com.adamkali.dwm.render.portal.PortalRenderTarget;
import com.adamkali.dwm.render.portal.PortalSceneStore;
import com.adamkali.dwm.sound.TardisTravelSoundController;
import com.adamkali.dwm.tardis.data.TardisDataLoader;
import com.mojang.logging.LogUtils;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.network.Connection;
import org.slf4j.Logger;

public class ClientPayloadTypeRegistry {
    private static final Logger LOGGER = LogUtils.getLogger();

    public static void initialize() {
        ClientPlayNetworking.registerGlobalReceiver(TardisAdminListS2CPayload.ID, ClientPayloadTypeRegistry::tardisAdminList);
        ClientPlayNetworking.registerGlobalReceiver(TardisAdminDetailS2CPayload.ID, ClientPayloadTypeRegistry::tardisAdminDetail);
        ClientPlayNetworking.registerGlobalReceiver(OpenTardisChameleonScreen.ID, ClientPayloadTypeRegistry::openTardisChameleonScreen);
        ClientPlayNetworking.registerGlobalReceiver(OpenWaypointScreen.ID, ClientPayloadTypeRegistry::openWaypointScreen);
        ClientPlayNetworking.registerGlobalReceiver(OpenPlayerLocatorScreen.ID, ClientPayloadTypeRegistry::openPlayerLocatorScreen);
        ClientPlayNetworking.registerGlobalReceiver(OpenArsScreen.ID, ClientPayloadTypeRegistry::openArsScreen);
        ClientPlayNetworking.registerGlobalReceiver(OpenChalkboardScreen.ID, ClientPayloadTypeRegistry::openChalkboardScreen);
        ClientPlayNetworking.registerGlobalReceiver(SyncPortalMetaS2CPayload.ID, ClientPayloadTypeRegistry::syncPortalMeta);
        ClientPlayNetworking.registerGlobalReceiver(SyncPortalChunkS2CPayload.ID, ClientPayloadTypeRegistry::syncPortalChunk);
        ClientPlayNetworking.registerGlobalReceiver(UnloadPortalChunkS2CPayload.ID, ClientPayloadTypeRegistry::unloadPortalChunk);
        ClientPlayNetworking.registerGlobalReceiver(SyncPortalEntitySpawnS2CPayload.ID, ClientPayloadTypeRegistry::spawnPortalEntity);
        ClientPlayNetworking.registerGlobalReceiver(SyncPortalEntityUpdateS2CPayload.ID, ClientPayloadTypeRegistry::updatePortalEntity);
        ClientPlayNetworking.registerGlobalReceiver(SyncPortalEntityRemoveS2CPayload.ID, ClientPayloadTypeRegistry::removePortalEntity);
        ClientPlayNetworking.registerGlobalReceiver(SyncPortalPerfS2CPayload.ID, ClientPayloadTypeRegistry::syncPortalPerf);
        ClientPlayNetworking.registerGlobalReceiver(TravelAudioS2CPayload.ID, ClientPayloadTypeRegistry::travelAudio);
        ClientPlayNetworking.registerGlobalReceiver(SonicPingRevealS2CPayload.ID, ClientPayloadTypeRegistry::sonicPingReveal);
        ClientPlayNetworking.registerGlobalReceiver(SonicScanS2CPayload.ID, ClientPayloadTypeRegistry::sonicScan);
        ClientSessionCleanup<Connection> sessions = new ClientSessionCleanup<>(ClientPayloadTypeRegistry::clearSessionState);
        ClientPlayConnectionEvents.INIT.register((handler, client) -> sessions.started(handler.getConnection()));
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> sessions.ended(handler.getConnection()));
        ClientTickEvents.END_CLIENT_TICK.register(client -> sessions.drain());
    }

    /** Drops everything the last world left on the client. Frees GPU objects, so client thread only. */
    private static void clearSessionState() {
        PortalSceneStore.invalidateAll();
        ChalkTextures.clear();
        PortalRenderTarget.closeGlobal();
        TardisTravelSoundController.stopAll();
        TardisDataLoader.clearCache();
        SonicPingClientFx.clear();
        SonicScanHud.clear();
    }

    private static void openTardisChameleonScreen(OpenTardisChameleonScreen payload, ClientPlayNetworking.Context context) {
        context.client().execute(() -> {
            if (context.client().level == null) {
                LOGGER.warn("Received OpenTardisChameleonScreen payload but client or world is null");
                return;
            }
            ClientTardis clientTardis = new ClientTardis(payload.tardisId());
            context.client().setScreenAndShow(new TardisChameleonGui(clientTardis));
        });
    }

    private static void tardisAdminList(TardisAdminListS2CPayload payload, ClientPlayNetworking.Context context) {
        context.client().execute(() -> {
            if (context.client().gui.screen() instanceof TardisAdminScreen screen) {
                screen.updateEntries(payload.entries());
            } else if (payload.open() && context.client().level != null) {
                context.client().setScreenAndShow(new TardisAdminScreen(payload.entries()));
            }
        });
    }

    private static void tardisAdminDetail(TardisAdminDetailS2CPayload payload, ClientPlayNetworking.Context context) {
        context.client().execute(() -> {
            if (context.client().gui.screen() instanceof TardisAdminScreen screen) {
                screen.updateDetail(payload);
            }
        });
    }

    private static void openWaypointScreen(OpenWaypointScreen payload, ClientPlayNetworking.Context context) {
        context.client().execute(() -> {
            if (context.client().level == null) {
                LOGGER.warn("Received OpenWaypointScreen payload but client or world is null");
                return;
            }
            ClientTardis clientTardis = new ClientTardis(payload.tardisId());
            context.client().setScreenAndShow(new WaypointScreen(
                    clientTardis,
                    payload.waypoints(),
                    payload.canSave(),
                    payload.destinationWaypointId(),
                    payload.locationWaypointId(),
                    payload.exteriorLocation()
            ));
        });
    }

    private static void openPlayerLocatorScreen(OpenPlayerLocatorScreen payload, ClientPlayNetworking.Context context) {
        context.client().execute(() -> {
            if (context.client().level == null) {
                LOGGER.warn("Received OpenPlayerLocatorScreen payload but client or world is null");
                return;
            }
            ClientTardis clientTardis = new ClientTardis(payload.tardisId());
            context.client().setScreenAndShow(new PlayerLocatorScreen(
                    clientTardis,
                    payload.players(),
                    payload.selectedPlayerUuid()
            ));
        });
    }

    /**
     * Opens the ARS screen, or refreshes it in place when it is already open for this TARDIS. A refresh (the
     * reply to a grow or jettison) never opens the screen.
     */
    private static void openChalkboardScreen(OpenChalkboardScreen payload, ClientPlayNetworking.Context context) {
        context.client().execute(() -> {
            if (context.client().level == null) {
                LOGGER.warn("Received OpenChalkboardScreen payload but world is null");
                return;
            }
            context.client().setScreenAndShow(new ChalkboardScreen(payload));
        });
    }

    private static void openArsScreen(OpenArsScreen payload, ClientPlayNetworking.Context context) {
        context.client().execute(() -> {
            if (context.client().level == null) {
                LOGGER.warn("Received OpenArsScreen payload but client or world is null");
                return;
            }
            ArsScreen open = context.client().gui.screen() instanceof ArsScreen ars ? ars : null;
            switch (ArsMapState.receive(open == null ? null : open.tardisId(), payload.tardisId(), payload.refresh())) {
                case UPDATE -> open.update(payload);
                case OPEN -> context.client().setScreenAndShow(new ArsScreen(new ClientTardis(payload.tardisId()), payload));
                case IGNORE -> {
                }
            }
        });
    }

    private static void syncPortalMeta(SyncPortalMetaS2CPayload payload, ClientPlayNetworking.Context context) {
        context.client().execute(() -> {
            PortalSceneStore.applyMeta(payload);
            // Remote clients have no save directory; seed the shared cache so exterior
            // tick/render can animate doors without hitting disk.
            TardisDataLoader.applyClientShell(
                    payload.tardisId(),
                    payload.variant(),
                    payload.doorSwing(),
                    payload.isOpen(),
                    payload.rightDoorSwing(),
                    payload.rightOpen()
            );
        });
    }

    private static void syncPortalChunk(SyncPortalChunkS2CPayload payload, ClientPlayNetworking.Context context) {
        context.client().execute(() -> PortalSceneStore.applyChunk(payload));
    }

    private static void unloadPortalChunk(UnloadPortalChunkS2CPayload payload, ClientPlayNetworking.Context context) {
        context.client().execute(() -> PortalSceneStore.unloadChunk(payload));
    }

    private static void spawnPortalEntity(SyncPortalEntitySpawnS2CPayload payload, ClientPlayNetworking.Context context) {
        context.client().execute(() -> PortalSceneStore.applyEntitySpawn(payload));
    }

    private static void updatePortalEntity(SyncPortalEntityUpdateS2CPayload payload, ClientPlayNetworking.Context context) {
        context.client().execute(() -> PortalSceneStore.applyEntityUpdate(payload));
    }

    private static void removePortalEntity(SyncPortalEntityRemoveS2CPayload payload, ClientPlayNetworking.Context context) {
        context.client().execute(() -> PortalSceneStore.removeEntity(payload));
    }

    private static void syncPortalPerf(SyncPortalPerfS2CPayload payload, ClientPlayNetworking.Context context) {
        context.client().execute(() -> PortalPerfStats.applyServerDiag(payload));
    }

    private static void travelAudio(TravelAudioS2CPayload payload, ClientPlayNetworking.Context context) {
        TardisTravelSoundController.handle(payload);
    }

    private static void sonicPingReveal(SonicPingRevealS2CPayload payload, ClientPlayNetworking.Context context) {
        context.client().execute(() -> {
            var client = context.client();
            if (client.level == null) {
                return;
            }
            SonicPingClientFx.begin(
                    payload.tardisId(), payload.pos(), client.level.getGameTime());
            SonicPingClientFx.playCue(client.level, payload.pos());
        });
    }

    private static void sonicScan(SonicScanS2CPayload payload, ClientPlayNetworking.Context context) {
        context.client().execute(() -> SonicScanHud.show(payload.snapshot()));
    }
}
