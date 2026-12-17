package com.adamkali.dwm.render;

import com.adamkali.dwm.block.AbstractConsoleBlock;
import com.adamkali.dwm.block.ConsoleControlSpec;
import com.adamkali.dwm.block.Series7ConsoleControls;
import com.adamkali.dwm.block.entities.Series7ConsoleBlockEntity;
import com.adamkali.dwm.model.json.EntityModelEmissive;
import com.adamkali.dwm.model.tileentity.FirstDoctorConsoleModel;
import com.adamkali.dwm.model.tileentity.Series7ConsoleGlassModel;
import com.adamkali.dwm.model.tileentity.Series7ConsoleModel;
import com.adamkali.dwm.render.state.Series7ConsoleRenderState;
import com.adamkali.dwm.render.state.TardisRenderState;
import com.adamkali.dwm.tardis.data.model.TardisTravelPhase;
import com.adamkali.dwm.tardis.logic.ConsoleDisplayState;
import com.adamkali.dwm.tardis.logic.RotorColour;
import com.adamkali.dwm.tardis.logic.TardisLogic;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.List;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Draws the Series 7 console: the body (cutout), the six rotor beams again at full brightness, the shared
 * control widgets on the desks, then the glass last (translucent). The {@link RotorColour} in the synced display
 * picks the texture set. Unlike the First Doctor console it is not squashed in Y.
 */
public class Series7ConsoleBlockEntityRenderer
        implements BlockEntityRenderer<Series7ConsoleBlockEntity, Series7ConsoleRenderState> {
    private static final float PX = 1.0f / 16.0f;

    private final Series7ConsoleModel body;
    private final Series7ConsoleModel beams;
    private final Series7ConsoleGlassModel glass;
    private final List<ConsoleWidgets.Mounted> widgets;

    public Series7ConsoleBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
        body = new Series7ConsoleModel(context.bakeLayer(Series7ConsoleModel.LAYER_LOCATION));
        beams = new Series7ConsoleModel(
                context.bakeLayer(EntityModelEmissive.emissiveLayer(Series7ConsoleModel.LAYER_LOCATION)));
        glass = new Series7ConsoleGlassModel(context.bakeLayer(Series7ConsoleGlassModel.LAYER_LOCATION));
        widgets = ConsoleWidgets.create(context);
    }

    @Override
    public Series7ConsoleRenderState createRenderState() {
        return new Series7ConsoleRenderState();
    }

    @Override
    public void extractRenderState(
            Series7ConsoleBlockEntity entity,
            Series7ConsoleRenderState state,
            float partialTicks,
            Vec3 cameraPosition,
            ModelFeatureRenderer.CrumblingOverlay breakProgress
    ) {
        BlockEntityRenderer.super.extractRenderState(entity, state, partialTicks, cameraPosition, breakProgress);
        state.facing = entity.getBlockState().getValueOrElse(AbstractConsoleBlock.FACING, Direction.NORTH);
        state.display = entity.syncedDisplay();

        TardisTravelPhase phase = TardisLogic.getTravelPhase(entity.getTardisId());
        Level world = entity.getLevel();
        float timeTicks = world == null ? partialTicks : world.getGameTime() + partialTicks;
        boolean stabilised = state.display.stabilisersEnabled();
        state.rotorBobOffset = FirstDoctorConsoleModel.rotorBobOffset(timeTicks, phase.isTraveling(), stabilised);
        state.rotorSpinRadians = FirstDoctorConsoleModel.rotorSpinRadians(timeTicks, phase.isTraveling(), stabilised);
    }

    @Override
    public void submit(
            Series7ConsoleRenderState state,
            PoseStack poseStack,
            SubmitNodeCollector collector,
            CameraRenderState camera
    ) {
        // Submission is deferred, so the animation state must not be shared between consoles.
        TardisRenderState anim = new TardisRenderState();
        anim.setRotorBobOffset(state.rotorBobOffset);
        anim.setRotorSpinRadians(state.rotorSpinRadians);
        ConsoleWidgets.applyDisplay(anim, state.display);
        RotorColour colour = state.display == null ? RotorColour.DEFAULT : state.display.rotorColour();

        poseStack.pushPose();
        applyTransforms(poseStack, state.facing);

        collector.submitModel(
                body, anim, poseStack,
                RenderTypes.entityCutout(Series7ConsoleModel.texture(colour)),
                state.lightCoords, OverlayTexture.NO_OVERLAY, 0, state.breakProgress);

        for (ConsoleWidgets.Mounted widget : widgets) {
            submitMounted(poseStack, collector, state, anim, widget);
        }

        collector.order(1).submitModel(
                beams, anim, poseStack,
                RenderTypes.eyes(Series7ConsoleModel.texture(colour)),
                state.lightCoords, OverlayTexture.NO_OVERLAY, 0, null);
        collector.order(2).submitModel(
                glass, new TardisRenderState(), poseStack,
                RenderTypes.entityTranslucent(Series7ConsoleGlassModel.texture(colour)),
                state.lightCoords, OverlayTexture.NO_OVERLAY, 0, null);
        poseStack.popPose();
    }

    private void submitMounted(
            PoseStack poseStack,
            SubmitNodeCollector collector,
            Series7ConsoleRenderState state,
            TardisRenderState anim,
            ConsoleWidgets.Mounted widget
    ) {
        ConsoleControlSpec spec = Series7ConsoleControls.spec(widget.target());
        if (spec == null) {
            return;
        }
        if (widget.needle() != null) {
            anim.setNeedle((float) widget.needle().applyAsDouble(state.display));
        }
        poseStack.pushPose();
        applyDeckTransforms(poseStack, spec);
        collector.submitModel(
                widget.model(), anim, poseStack,
                RenderTypes.entityCutout(widget.texture()),
                state.lightCoords, OverlayTexture.NO_OVERLAY, 0, state.breakProgress);
        poseStack.popPose();
    }

    /** Centre on the block and yaw for facing. The model is Y-up and drawn at full height. */
    static void applyTransforms(PoseStack matrices, Direction facing) {
        matrices.translate(0.5, 0.0, 0.5);
        matrices.mulPose(Axis.YP.rotationDegrees(-Direction.getYRot(facing)));
    }

    /** Panel pivot and yaw, then the deck bone's pivot and pitch, then the control mount and scale. */
    static void applyDeckTransforms(PoseStack matrices, ConsoleControlSpec spec) {
        matrices.translate(0.0, Series7ConsoleControls.PANEL_PIVOT_Y_PX * PX, 0.0);
        matrices.mulPose(Axis.YP.rotation(spec.panelYaw()));
        matrices.translate(
                0.0,
                Series7ConsoleControls.DECK_PIVOT_Y_PX * PX,
                Series7ConsoleControls.DECK_PIVOT_Z_PX * PX);
        matrices.mulPose(Axis.XP.rotation(Series7ConsoleControls.DECK_PITCH_RAD));
        matrices.translate(spec.mountX() * PX, spec.mountY() * PX, spec.mountZ() * PX);
        matrices.scale(spec.scale(), spec.scale(), spec.scale());
    }

    /**
     * The tube reaches four blocks above its controller, so it must not vanish when the controller's chunk
     * section is out of view but the tube is (like a beacon's beam). Distance culling still applies.
     */
    @Override
    public boolean shouldRenderOffScreen() {
        return true;
    }

    @Override
    public int getViewDistance() {
        return 64;
    }
}
