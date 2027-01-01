package com.adamkali.dwm.render.boti;

import com.adamkali.dwm.render.portal.PortalCameraTransform;
import com.adamkali.dwm.render.portal.PortalContent;
import com.adamkali.dwm.render.portal.PortalContentContext;
import com.adamkali.dwm.render.portal.PortalFeatureFlush;
import com.adamkali.dwm.render.portal.PortalLightmap;
import com.adamkali.dwm.render.portal.PortalPerfStats;
import com.adamkali.dwm.render.portal.PortalDoorFrame;
import com.adamkali.dwm.render.portal.PortalSceneStore;
import com.adamkali.dwm.render.portal.PortalViewerCamera;
import com.adamkali.dwm.render.portal.PortalViewerState;
import com.adamkali.dwm.render.TardisInteriorDoorBlockEntityRenderer;
import com.adamkali.dwm.tardis.data.model.PortalAperture;
import com.adamkali.dwm.tardis.interior.ConsoleRoomType;
import com.adamkali.dwm.tardis.interior.TardisInteriorDoorShapes;
import com.adamkali.dwm.tardis.portal.PortalShellState;
import com.adamkali.dwm.render.soto.SotoExteriorMeshCache;
import com.adamkali.dwm.render.soto.SotoSkyFogRenderer;
import com.adamkali.dwm.render.soto.ghost.SotoGhostMeshCache;
import com.adamkali.dwm.tardis.boti.BotiInteriorSampler;
import com.adamkali.dwm.tardis.portal.PortalAtmosphere;
import com.adamkali.dwm.tardis.portal.PortalSampler;
import com.adamkali.dwm.tardis.portal.PortalStreamKind;
import com.adamkali.dwm.tardis.soto.SotoAtmosphere;
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import org.joml.Matrix4fStack;
import org.joml.Vector4f;

import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeStorage;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;

/**
 * BOTI portal content: hitch-fixed interior look-in from synced ghost terrain
 * ({@link SotoGhostMeshCache}). Ready only once real streamed meshes exist — approach preload
 * warms the stream before the door opens.
 */
public final class BotiPortalContent implements PortalContent {
    private static final int DEFAULT_CLEAR_RGB = 0x203040;

    private static final Map<ConsoleRoomType, PortalDoorFrame> INTERIOR_DOOR_FRAMES = new EnumMap<>(ConsoleRoomType.class);

    private final UUID tardisId;
    /** Parallax: exterior doorway in world space; {@code null} keeps the fixed door hitch. */
    private final PortalDoorFrame exteriorDoor;

    public BotiPortalContent(UUID tardisId) {
        this(tardisId, null);
    }

    public BotiPortalContent(UUID tardisId, PortalDoorFrame exteriorDoor) {
        this.tardisId = Objects.requireNonNull(tardisId, "tardisId");
        this.exteriorDoor = exteriorDoor;
    }

    /**
     * Room-facing aperture of {@code room}'s interior door bank in plot-local coords, built with the
     * interior door BER's own transforms so the parallax mapping lines up with the real doorway.
     */
    static PortalDoorFrame interiorDoorFrame(ConsoleRoomType room) {
        return INTERIOR_DOOR_FRAMES.computeIfAbsent(room, type -> {
            boolean series7 = type == ConsoleRoomType.TOYOTA;
            Direction intoRoom = Direction.SOUTH;
            PoseStack pose = new PoseStack();
            BlockPos origin = type.doorOrigin();
            pose.translate(origin.getX(), origin.getY(), origin.getZ());
            TardisInteriorDoorBlockEntityRenderer.applyTransforms(pose, intoRoom, series7
                    ? TardisInteriorDoorShapes.SERIES_7_MODEL_HEIGHT_BLOCKS
                    : TardisInteriorDoorShapes.MODEL_HEIGHT_BLOCKS);
            return PortalDoorFrame.fromAperture(
                    pose.last().pose(),
                    series7 ? PortalAperture.SERIES_7_INTERIOR_DOORS : PortalAperture.CLASSIC_INTERIOR_DOORS,
                    Vec3.ZERO,
                    new Vec3(intoRoom.getStepX(), 0.0, intoRoom.getStepZ())
            );
        });
    }

    /** The console room behind this door, from the synced shell meta. */
    private ConsoleRoomType consoleRoom() {
        PortalShellState shell = PortalSceneStore.getShell(PortalStreamKind.BOTI, tardisId);
        return shell == null ? ConsoleRoomType.FIRST_DOCTOR : shell.consoleRoom();
    }

    @Override
    public boolean isReady(Minecraft client) {
        if (client == null || client.level == null || client.gameRenderer == null) {
            return false;
        }
        PortalSceneStore.requestIfNeeded(PortalStreamKind.BOTI, tardisId);
        return SotoGhostMeshCache.hasMeshes(PortalStreamKind.BOTI, tardisId);
    }

    @Override
    public int clearRgb(Minecraft client) {
        PortalAtmosphere atmosphere = PortalSceneStore.getAtmosphere(PortalStreamKind.BOTI, tardisId);
        if (atmosphere != null) {
            SotoAtmosphere soto = SotoAtmosphere.fromPortal(atmosphere);
            return SotoSkyFogRenderer.portalBackdropRgb(soto);
        }
        return DEFAULT_CLEAR_RGB;
    }

    @Override
    public PortalCameraTransform.Result hitch(Minecraft client) {
        if (exteriorDoor != null) {
            PortalViewerState.Viewer viewer = PortalViewerState.current(client);
            if (viewer != null) {
                return PortalViewerCamera.map(
                        viewer.position(), viewer.yaw(), viewer.pitch(), viewer.viewRotation(),
                        exteriorDoor, interiorDoorFrame(consoleRoom()), BlockPos.ZERO);
            }
        }
        return fixedHitch(consoleRoom());
    }

    @Override
    public Vector4f clipPlaneView(PortalCameraTransform.Result camera) {
        if (exteriorDoor == null || camera == null) {
            return null;
        }
        return PortalViewerCamera.clipPlaneInView(camera.viewMatrix(), interiorDoorFrame(consoleRoom()));
    }

    /** Door hitch: the whole camera in hitch mode; the stable cull/batch camera in parallax mode. */
    static PortalCameraTransform.Result fixedHitch(ConsoleRoomType room) {
        BlockPos door = room.doorOrigin();
        // Centre of the three-wide bank, on the door plane.
        Vec3 eye = new Vec3(door.getX() + 1.5, door.getY() + room.doorHeight() / 2.0, door.getZ());
        return PortalCameraTransform.fromLookDirection(eye, Direction.SOUTH, 0.0f);
    }

    @Override
    public void renderInto(PortalContentContext context) {
        PortalAtmosphere portal = PortalSceneStore.getAtmosphere(PortalStreamKind.BOTI, tardisId);
        SotoAtmosphere atmosphere = portal != null ? SotoAtmosphere.fromPortal(portal) : SotoAtmosphere.DEFAULT;
        context.bindTarget();
        long fogStart = PortalPerfStats.begin();
        int radius = BotiInteriorSampler.clipStreamRadiusChunks(SotoSkyFogRenderer.clientStreamRadiusChunks());
        GpuBufferSlice previousFog = SotoSkyFogRenderer.applyPortalTerrainFog(
                atmosphere, PortalSampler.fogStartBlocks(radius), PortalSampler.fogEndBlocks(radius)
        );
        PortalPerfStats.end(PortalPerfStats.Stage.SKY_FOG, fogStart);
        // Light the interior as it is lit from inside (TARDIS lightmap and cardinal shading), not
        // with the viewer's overworld values. Null (no meta yet) leaves the viewer's lighting.
        try (PortalLightmap ignored = PortalLightmap.apply(Minecraft.getInstance(), portal)) {
            renderLitContent(context);
        } finally {
            SotoSkyFogRenderer.restoreFog(previousFog);
        }
    }

    private void renderLitContent(PortalContentContext context) {
        UUID id = tardisId;
        float tickDelta = context.tickDelta();
        PortalCameraTransform.Result hitch = context.hitch();
        // Batches are rebuilt whenever the cull camera changes; keep it fixed so parallax only moves the view.
        PortalCameraTransform.Result cull = fixedHitch(consoleRoom());
        PoseStack sceneMatrices = context.sceneMatrices();

        long opaqueStart = PortalPerfStats.begin();
        SotoGhostMeshCache.drawLayer(
                PortalStreamKind.BOTI,
                id,
                hitch.viewMatrix(),
                SotoGhostMeshCache.TerrainPass.OPAQUE,
                cull,
                    context.target()
            );
        PortalPerfStats.end(PortalPerfStats.Stage.TERRAIN_OPAQUE, opaqueStart);

        long cutoutStart = PortalPerfStats.begin();
        SotoGhostMeshCache.drawLayer(
                PortalStreamKind.BOTI,
                id,
                hitch.viewMatrix(),
                SotoGhostMeshCache.TerrainPass.CUTOUT,
                cull,
                    context.target()
            );
        PortalPerfStats.end(PortalPerfStats.Stage.TERRAIN_CUTOUT, cutoutStart);

        long featuresStart = PortalPerfStats.begin();
        try {
            PortalFeatureFlush featureFlush = context.featureFlush();
            if (featureFlush != null) {
                SubmitNodeStorage submitStorage = context.submitStorage();
                CameraRenderState cameraState = context.cameraState();
                Matrix4fStack featureModelView = RenderSystem.getModelViewStack();
                featureModelView.pushMatrix();
                try {
                    context.portalCamera().getViewRotationMatrix(featureModelView);
                    SotoExteriorMeshCache.renderGhostBlockEntities(
                            sceneMatrices,
                            submitStorage,
                            cameraState,
                            -1,
                            tickDelta,
                            PortalStreamKind.BOTI,
                            id,
                            context.portalCamera()
                    );
                    SotoExteriorMeshCache.renderGhostEntities(
                            sceneMatrices,
                            submitStorage,
                            cameraState,
                            tickDelta,
                            PortalStreamKind.BOTI,
                            id,
                            context.portalCamera()
                    );
                    context.bindTarget();
                    featureFlush.renderAllFeatures(submitStorage, context.target());
                    context.bindTarget();
                } finally {
                    featureModelView.popMatrix();
                }
            }
        } catch (Throwable ignored) {
        } finally {
            PortalPerfStats.end(PortalPerfStats.Stage.GHOST_FEATURES, featuresStart);
        }

        // Translucent terrain (water) writes depth; entities must be flushed first or submerged ones fail the depth test.
        long translucentStart = PortalPerfStats.begin();
        SotoGhostMeshCache.drawLayer(
                PortalStreamKind.BOTI,
                id,
                hitch.viewMatrix(),
                SotoGhostMeshCache.TerrainPass.TRANSLUCENT,
                cull,
                    context.target()
            );
        PortalPerfStats.end(PortalPerfStats.Stage.TERRAIN_TRANSLUCENT, translucentStart);
    }
}
