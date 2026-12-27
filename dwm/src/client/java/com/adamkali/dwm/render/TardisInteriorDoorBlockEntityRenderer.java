package com.adamkali.dwm.render;

import com.adamkali.dwm.model.json.EntityModelEmissive;
import com.adamkali.dwm.model.json.EntityModelTextures;
import com.adamkali.dwm.block.Series7InteriorDoorBlock;
import com.adamkali.dwm.block.TardisInteriorDoorBlock;
import com.adamkali.dwm.model.tileentity.Series7InteriorDoorModel;
import com.adamkali.dwm.block.entities.TardisInteriorDoorBlockEntity;
import com.adamkali.dwm.model.tileentity.TardisClassicInteriorDoorModel;
import com.adamkali.dwm.render.portal.PortalDoorFrame;
import com.adamkali.dwm.tardis.data.model.PortalAperture;
import com.adamkali.dwm.render.portal.PortalDoorRenderer;
import com.adamkali.dwm.render.portal.PortalVisibility;
import com.adamkali.dwm.render.soto.TardisSotoRenderer;
import com.adamkali.dwm.render.state.TardisInteriorDoorBlockEntityRenderState;
import com.adamkali.dwm.render.state.TardisRenderState;
import com.adamkali.dwm.tardis.interior.TardisInteriorDoorShapes;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.function.Predicate;

public class TardisInteriorDoorBlockEntityRenderer
        implements BlockEntityRenderer<TardisInteriorDoorBlockEntity, TardisInteriorDoorBlockEntityRenderState> {
    private final TardisClassicInteriorDoorModel classicModel;
    private final TardisClassicInteriorDoorModel series7Model;
    /** Only the Series 7 emissive cubes (the lit POLICE BOX sign), drawn full bright over the base pass. */
    private final TardisClassicInteriorDoorModel series7Glow;
    private final Identifier classicTexture;
    private final Identifier series7Texture;
    private final TardisSotoRenderer sotoRenderer;

    public TardisInteriorDoorBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
        this.classicModel = new TardisClassicInteriorDoorModel(
                context.bakeLayer(TardisClassicInteriorDoorModel.LAYER_LOCATION));
        this.series7Model = new Series7InteriorDoorModel(
                context.bakeLayer(Series7InteriorDoorModel.LAYER_LOCATION));
        this.series7Glow = new Series7InteriorDoorModel(
                context.bakeLayer(EntityModelEmissive.emissiveLayer(Series7InteriorDoorModel.LAYER_LOCATION)));
        this.sotoRenderer = new TardisSotoRenderer();
        this.classicTexture = EntityModelTextures.get(TardisClassicInteriorDoorModel.LAYER_LOCATION);
        this.series7Texture = EntityModelTextures.get(Series7InteriorDoorModel.LAYER_LOCATION);
    }

    @Override
    public TardisInteriorDoorBlockEntityRenderState createRenderState() {
        return new TardisInteriorDoorBlockEntityRenderState();
    }

    @Override
    public void extractRenderState(
            TardisInteriorDoorBlockEntity entity,
            TardisInteriorDoorBlockEntityRenderState state,
            float partialTicks,
            Vec3 cameraPosition,
            ModelFeatureRenderer.CrumblingOverlay breakProgress
    ) {
        BlockEntityRenderer.super.extractRenderState(entity, state, partialTicks, cameraPosition, breakProgress);

        BlockState blockState = entity.getBlockState();
        state.facing = blockState.getValueOrElse(TardisInteriorDoorBlock.FACING, Direction.NORTH);
        state.doorSwing = entity.getDoorSwing();
        state.rightDoorSwing = entity.getRightDoorSwing();
        state.partialTicks = partialTicks;
        state.tardisId = entity.getTardisId();
        state.shouldRenderSoto = TardisSotoRenderer.shouldRender(state.doorSwing);
        state.series7 = blockState.getBlock() instanceof Series7InteriorDoorBlock;
    }

    @Override
    public void submit(
            TardisInteriorDoorBlockEntityRenderState state,
            PoseStack poseStack,
            SubmitNodeCollector submitNodeCollector,
            CameraRenderState camera
    ) {
        TardisRenderState animState = new TardisRenderState();
        animState.setDoorSwingProgress(state.doorSwing);
        animState.setRightDoorSwingProgress(state.rightDoorSwing);

        poseStack.pushPose();
        applyTransforms(poseStack, state.facing,
                state.series7 ? TardisInteriorDoorShapes.SERIES_7_MODEL_HEIGHT_BLOCKS : TardisInteriorDoorShapes.MODEL_HEIGHT_BLOCKS);

        if (state.shouldRenderSoto) {
            // Shell → SOTO → doors so frames establish depth before the aperture clear,
            // and swung leaves still composite over the exterior preview.
            submitShell(animState, poseStack, submitNodeCollector, state);

            // Skip the off-screen portal render when the doorway can't be seen (BS-09).
            Predicate<AABB> frustumVisible = camera.cullFrustum != null ? camera.cullFrustum::isVisible : null;
            boolean schedulePortal = PortalVisibility.shouldSchedule(
                    camera.pos,
                    TardisSotoRenderer.doorCenter(state.blockPos, state.facing),
                    state.facing,
                    frustumVisible);
            // facing points into the room, so stepping through the doorway heads the opposite way.
            PortalDoorFrame interiorDoor = PortalDoorFrame.fromAperture(
                    poseStack.last().pose(),
                    state.series7 ? PortalAperture.SERIES_7_INTERIOR_DOORS : PortalAperture.CLASSIC_INTERIOR_DOORS,
                    camera.pos,
                    state.facing.getUnitVec3().scale(-1.0));
            sotoRenderer.render(
                    poseStack,
                    submitNodeCollector,
                    state.partialTicks,
                    state.tardisId,
                    state.blockPos,
                    state.facing,
                    schedulePortal,
                    interiorDoor,
                    state.series7 ? PortalAperture.SERIES_7_INTERIOR_DOORS : PortalAperture.CLASSIC_INTERIOR_DOORS
            );

            submitDoors(animState, poseStack, submitNodeCollector, state);
        } else {
            submitFull(animState, poseStack, submitNodeCollector, state);
        }
        if (state.series7) {
            // The sign is part of the fixed shell, so one glow pass serves both the closed and the SOTO path.
            submitNodeCollector.order(1).submitModel(
                    series7Glow, animState, poseStack, RenderTypes.eyes(series7Texture),
                    state.lightCoords, OverlayTexture.NO_OVERLAY, 0, null);
        }

        poseStack.popPose();
    }

    @Override
    public int getViewDistance() {
        // Exterior preview extends several blocks beyond the door aperture.
        return 128;
    }

    private void submitFull(
            TardisRenderState animState,
            PoseStack poseStack,
            SubmitNodeCollector submitNodeCollector,
            TardisInteriorDoorBlockEntityRenderState state
    ) {
        submitNodeCollector.submitModel(
                state.series7 ? series7Model : classicModel,
                animState,
                poseStack,
                state.series7
                        ? RenderTypes.entityTranslucent(series7Texture)  // see-through panes
                        : RenderTypes.entityCutout(classicTexture),
                state.lightCoords,
                OverlayTexture.NO_OVERLAY,
                0,
                state.breakProgress);
    }

    /**
     * Shell without door leaves. Uses {@link SubmitNodeCollector#submitCustomGeometry} so door
     * visibility can be toggled at flush time (deferred {@code submitModel} would see restored parts).
     */
    private void submitShell(
            TardisRenderState animState,
            PoseStack poseStack,
            SubmitNodeCollector submitNodeCollector,
            TardisInteriorDoorBlockEntityRenderState state
    ) {
        int light = state.lightCoords;
        submitNodeCollector.submitCustomGeometry(
                poseStack,
                RenderTypes.entityCutout(state.series7 ? series7Texture : classicTexture),
                (pose, consumer) -> {
                    PoseStack local = new PoseStack();
                    local.last().set(pose);
                    TardisClassicInteriorDoorModel model = state.series7 ? series7Model : classicModel;
                    model.setupAnim(animState);
                    model.renderShell(local, consumer, light, OverlayTexture.NO_OVERLAY);
                });
    }

    /**
     * Door leaves only, drawn after SOTO so open doors sit over the exterior preview.
     */
    private void submitDoors(
            TardisRenderState animState,
            PoseStack poseStack,
            SubmitNodeCollector submitNodeCollector,
            TardisInteriorDoorBlockEntityRenderState state
    ) {
        int light = state.lightCoords;
        submitNodeCollector.order(PortalDoorRenderer.DOOR_OVERLAY_ORDER).submitCustomGeometry(
                poseStack,
                PortalDoorRenderer.doorOverlayRenderType(state.series7 ? series7Texture : classicTexture),
                (pose, consumer) -> {
                    PoseStack local = new PoseStack();
                    local.last().set(pose);
                    TardisClassicInteriorDoorModel model = state.series7 ? series7Model : classicModel;
                    model.setupAnim(animState);
                    model.renderDoors(local, consumer, light, OverlayTexture.NO_OVERLAY);
                });
    }

    /**
     * Standard Blockbench tile-entity placement: pivot at top of door volume, X-180 flip,
     * then yaw for {@code facing}. Model pixel units render as 1/16 block.
     */
    public static void applyTransforms(PoseStack matrices, Direction facing) {
        applyTransforms(matrices, facing, TardisInteriorDoorShapes.MODEL_HEIGHT_BLOCKS);
    }

    /** {@code heightBlocks}: 2 for the classic bank, 3 for the taller Series 7 bank. */
    public static void applyTransforms(PoseStack matrices, Direction facing, float heightBlocks) {
        matrices.translate(0.5, heightBlocks, 0.5);
        matrices.mulPose(Axis.YP.rotationDegrees(-Direction.getYRot(facing)));
        // Center the ~3-block-wide mesh on the 3-wide bank (origin is bank start cell).
        matrices.translate(TardisInteriorDoorShapes.BANK_CENTER_OFFSET_BLOCKS, 0.0, 0.0);
        matrices.mulPose(Axis.XP.rotationDegrees(180.0f));
        matrices.translate(-TardisInteriorDoorShapes.MODEL_CENTER_X_PX / 16.0F, 0.0F, 0.0F);
    }
}
