package com.adamkali.dwm.render.vortex;

import com.adamkali.dwm.render.portal.PortalCameraTransform;
import com.adamkali.dwm.render.portal.PortalContent;
import com.adamkali.dwm.render.portal.PortalContentContext;
import com.adamkali.dwm.render.portal.PortalDoorFrame;
import com.adamkali.dwm.render.portal.PortalFrameCache;
import com.adamkali.dwm.render.portal.PortalKey;
import com.adamkali.dwm.render.portal.PortalViewerCamera;
import com.adamkali.dwm.render.portal.PortalViewerState;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import org.joml.Vector4f;

import java.util.Objects;

/**
 * Interior door content while the exterior shell is out of the world: the time vortex. Needs no streamed
 * scene, so it is always ready.
 */
public final class VortexPortalContent implements PortalContent {
    /** Same tone as the shader's core, so a far end cut off by a short view distance leaves no visible hole. */
    static final int CORE_RGB = 0xD1DBFF;

    private final PortalKey key;
    /** Interior doorway in world space; {@code null} uses a fixed camera looking down the tunnel. */
    private final PortalDoorFrame interiorDoor;

    public VortexPortalContent(PortalKey key, PortalDoorFrame interiorDoor) {
        this.key = Objects.requireNonNull(key, "key");
        this.interiorDoor = interiorDoor;
    }

    @Override
    public boolean isReady(Minecraft client) {
        return client != null && client.level != null;
    }

    /** The portal frame is cached; the vortex moves every frame. */
    @Override
    public void onFrameRequested(Minecraft client) {
        PortalFrameCache.markDirty(key);
    }

    @Override
    public int clearRgb(Minecraft client) {
        return CORE_RGB;
    }

    @Override
    public PortalCameraTransform.Result hitch(Minecraft client) {
        PortalViewerState.Viewer viewer = interiorDoor == null ? null : PortalViewerState.current(client);
        if (viewer == null) {
            return PortalCameraTransform.exteriorDoorLookOut(
                    BlockPos.ZERO, BlockPos.ZERO, Direction.SOUTH, VortexTunnelMesh.AXIS_Y, 0.0);
        }
        return PortalViewerCamera.map(
                viewer.position(), viewer.yaw(), viewer.pitch(), viewer.viewRotation(),
                interiorDoor, VortexTunnelMesh.DOOR_FRAME, BlockPos.ZERO);
    }

    @Override
    public Vector4f clipPlaneView(PortalCameraTransform.Result camera) {
        if (interiorDoor == null || camera == null) {
            return null;
        }
        return PortalViewerCamera.clipPlaneInView(camera.viewMatrix(), VortexTunnelMesh.DOOR_FRAME);
    }

    @Override
    public void renderInto(PortalContentContext context) {
        VortexRenderer.render(context);
    }
}
