package com.adamkali.dwm.render;

import com.adamkali.dwm.block.AbstractConsoleBlock;
import com.adamkali.dwm.block.ConsoleControlSpec;
import com.adamkali.dwm.block.FirstDoctorConsoleControls;
import com.adamkali.dwm.block.FirstDoctorConsoleControls.LookTarget;
import com.adamkali.dwm.block.Series7ConsoleControls;
import com.adamkali.dwm.block.entities.Series7ConsoleBlockEntity;
import com.adamkali.dwm.model.json.EntityModelEmissive;
import com.adamkali.dwm.model.json.EntityModelTextures;
import com.adamkali.dwm.model.tileentity.FirstDoctorConsoleModel;
import com.adamkali.dwm.model.tileentity.Series7ConsoleGlassModel;
import com.adamkali.dwm.model.tileentity.Series7ConsoleModel;
import com.adamkali.dwm.model.tileentity.Series7ControlModel;
import com.adamkali.dwm.render.state.Series7ConsoleRenderState;
import com.adamkali.dwm.render.state.TardisRenderState;
import com.adamkali.dwm.tardis.data.model.TardisTravelPhase;
import com.adamkali.dwm.tardis.logic.ArtronLogic;
import com.adamkali.dwm.tardis.logic.ConsoleDisplayState;
import com.adamkali.dwm.tardis.logic.ExteriorEnvironmentReadout;
import com.adamkali.dwm.tardis.logic.RotorColour;
import com.adamkali.dwm.tardis.logic.TardisLogic;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.ToDoubleFunction;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.Nullable;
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
    private final List<Piece> pieces;
    /** Eased channel state per console; client thread only. */
    private final Map<Series7ConsoleBlockEntity, Series7ControlAnimator> animators = new WeakHashMap<>();

    public Series7ConsoleBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
        body = new Series7ConsoleModel(context.bakeLayer(Series7ConsoleModel.LAYER_LOCATION));
        beams = new Series7ConsoleModel(
                context.bakeLayer(EntityModelEmissive.emissiveLayer(Series7ConsoleModel.LAYER_LOCATION)));
        glass = new Series7ConsoleGlassModel(context.bakeLayer(Series7ConsoleGlassModel.LAYER_LOCATION));
        pieces = createPieces(context);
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
        state.travelPhase = phase;
        state.timeTicks = timeTicks;
        state.animator = animators.computeIfAbsent(entity, e -> new Series7ControlAnimator());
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
        RotorColour colour = state.display == null ? RotorColour.DEFAULT : state.display.rotorColour();

        poseStack.pushPose();
        applyTransforms(poseStack, state.facing);

        collector.submitModel(
                body, anim, poseStack,
                RenderTypes.entityCutout(Series7ConsoleModel.texture(colour)),
                state.lightCoords, OverlayTexture.NO_OVERLAY, 0, state.breakProgress);

        for (Piece piece : pieces) {
            submitPiece(poseStack, collector, state, piece, colour);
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

    private void submitPiece(
            PoseStack poseStack,
            SubmitNodeCollector collector,
            Series7ConsoleRenderState state,
            Piece piece,
            RotorColour colour
    ) {
        // Submission is deferred: every piece gets its own animation state.
        TardisRenderState anim = new TardisRenderState();
        piece.animate(state, anim);
        poseStack.pushPose();
        if (piece.monitor()) {
            poseStack.translate(0.0, MONITOR_RAIL_Y_PX * PX, 0.0);
            poseStack.mulPose(Axis.YP.rotation(FirstDoctorConsoleControls.PANEL2_YAW_RAD));
        } else {
            applyDeckTransforms(poseStack, piece.panelYaw(), piece.mountX(), piece.mountZ());
        }
        collector.submitModel(
                piece.model(), anim, poseStack,
                RenderTypes.entityCutout(piece.texture()),
                state.lightCoords, OverlayTexture.NO_OVERLAY, 0, state.breakProgress);
        if (piece.emissive() != null) {
            collector.order(1).submitModel(
                    piece.emissive(), anim, poseStack,
                    RenderTypes.eyes(piece.texture()),
                    state.lightCoords, OverlayTexture.NO_OVERLAY, 0, null);
        }
        poseStack.popPose();
    }

    /** Centre on the block and yaw for facing. The model is Y-up and drawn at full height. */
    static void applyTransforms(PoseStack matrices, Direction facing) {
        matrices.translate(0.5, 0.0, 0.5);
        matrices.mulPose(Axis.YP.rotationDegrees(-Direction.getYRot(facing)));
    }

    /** Panel pivot and yaw, then the deck bone's pivot and pitch, then the mount (px on the deck top). */
    static void applyDeckTransforms(PoseStack matrices, float panelYaw, float mountXPx, float mountZPx) {
        matrices.translate(0.0, Series7ConsoleControls.PANEL_PIVOT_Y_PX * PX, 0.0);
        matrices.mulPose(Axis.YP.rotation(panelYaw));
        matrices.translate(
                0.0,
                Series7ConsoleControls.DECK_PIVOT_Y_PX * PX,
                Series7ConsoleControls.DECK_PIVOT_Z_PX * PX);
        matrices.mulPose(Axis.XP.rotation(Series7ConsoleControls.DECK_PITCH_RAD));
        matrices.translate(mountXPx * PX, Series7ConsoleControls.MOUNT_Y_PX * PX, mountZPx * PX);
    }

    static void applyDeckTransforms(PoseStack matrices, ConsoleControlSpec spec) {
        applyDeckTransforms(matrices, spec.panelYaw(), spec.mountX(), spec.mountZ());
    }

    /** Height of the chrome rail on the rotor collar's top edge, where the monitor hangs. */
    private static final float MONITOR_RAIL_Y_PX = 24.0F;

    /** One drawn mesh of the controls: where it sits and how its channels follow the console's state. */
    private record Piece(
            Model<? super TardisRenderState> model,
            @Nullable Model<? super TardisRenderState> emissive,
            Identifier texture,
            float panelYaw,
            float mountX,
            float mountZ,
            boolean monitor,
            Animate animate
    ) {
        void animate(Series7ConsoleRenderState state, TardisRenderState anim) {
            animate.apply(state, anim);
        }
    }

    @FunctionalInterface
    private interface Animate {
        void apply(Series7ConsoleRenderState state, TardisRenderState anim);
    }

    private static final Animate STATIC = (state, anim) -> { };

    private static List<Piece> createPieces(BlockEntityRendererProvider.Context context) {
        List<Piece> list = new java.util.ArrayList<>();
        float p1 = FirstDoctorConsoleControls.PANEL1_YAW_RAD;
        // Interactive controls: mount and panel from the hit-box catalog.
        control(context, list, "fader_oxygen", LookTarget.OXYGEN_READER, reader("oxygen", ExteriorEnvironmentReadout.Reading::oxygen));
        control(context, list, "fader_pressure", LookTarget.PRESSURE_READER, reader("pressure", ExteriorEnvironmentReadout.Reading::pressure));
        control(context, list, "fader_temperature", LookTarget.TEMPERATURE_READER, reader("temperature", ExteriorEnvironmentReadout.Reading::temperature));
        control(context, list, "fader_radiation", LookTarget.RADIATION_READER, reader("radiation", ExteriorEnvironmentReadout.Reading::radiation));
        control(context, list, "panes", LookTarget.TELEPATHIC_CIRCUIT, STATIC);
        control(context, list, "navdish", LookTarget.BIOME_SELECTOR, STATIC);
        control(context, list, "tap_x", LookTarget.COORDINATE_LOCK_X,
                lock(Series7ControlModel.LOCK_X, ConsoleDisplayState::lockX));
        control(context, list, "tap_y", LookTarget.COORDINATE_LOCK_Y,
                lock(Series7ControlModel.LOCK_Y, ConsoleDisplayState::lockY));
        control(context, list, "tap_z", LookTarget.COORDINATE_LOCK_Z,
                lock(Series7ControlModel.LOCK_Z, ConsoleDisplayState::lockZ));
        control(context, list, "grip", LookTarget.CLOAK, (state, anim) -> anim.setChannel(Series7ControlModel.TWIST,
                state.animator.value("twist", state.display.cloaked() ? 1.0F : 0.0F, state.timeTicks,
                        Series7ControlAnimator.Curve.BACK_OUT)));
        control(context, list, "dome", LookTarget.DOOR_LOCK, (state, anim) -> anim.setChannel(Series7ControlModel.LIT,
                state.animator.value("lit", state.display.doorsLocked() ? 1.0F : 0.0F, state.timeTicks,
                        Series7ControlAnimator.Curve.EASE_IN_OUT_CUBIC)));
        control(context, list, "gauge", LookTarget.REFUELER, (state, anim) -> anim.setNeedle(
                state.animator.value("gauge", ArtronLogic.needleFrom(
                                state.display.artron(), state.display.artronCapacity()), state.timeTicks,
                        Series7ControlAnimator.Curve.DAMPED_SPRING)));
        control(context, list, "redlever", LookTarget.ARS, STATIC);
        control(context, list, "dial", LookTarget.CHAMELEON_CIRCUIT, (state, anim) -> anim.setChannel(
                Series7ControlModel.DIAL,
                state.animator.value("dial", state.display.variant().ordinal() % 6, state.timeTicks,
                        Series7ControlAnimator.Curve.BACK_OUT)));
        control(context, list, "heavy", LookTarget.MATERIALISATION_LEVER, (state, anim) -> anim.setChannel(
                Series7ControlModel.MATERIALISE,
                state.animator.value("mat",
                        state.travelPhase == TardisTravelPhase.DEMATERIALISING
                                || state.travelPhase == TardisTravelPhase.IN_FLIGHT ? 1.0F : 0.0F,
                        state.timeTicks, Series7ControlAnimator.Curve.EASE_IN_OUT_CUBIC)));
        control(context, list, "switch", LookTarget.FAST_RETURN, STATIC);
        control(context, list, "gate", LookTarget.STABILISERS, (state, anim) -> anim.setChannel(
                Series7ControlModel.STAB_OFF,
                state.animator.value("stab", state.display.stabilisersEnabled() ? 0.0F : 1.0F, state.timeTicks,
                        Series7ControlAnimator.Curve.EASE_IN_OUT_CUBIC)));
        // Decor: one mesh per panel, in deck coordinates.
        float[] yaws = {p1, FirstDoctorConsoleControls.PANEL2_YAW_RAD, FirstDoctorConsoleControls.PANEL3_YAW_RAD,
                FirstDoctorConsoleControls.PANEL4_YAW_RAD, FirstDoctorConsoleControls.PANEL5_YAW_RAD,
                FirstDoctorConsoleControls.PANEL6_YAW_RAD};
        for (int panel : new int[] {1, 3, 4, 5, 6}) {
            list.add(piece(context, "decor_" + panel, yaws[panel - 1], 0.0F, 0.0F, false, STATIC));
        }
        list.add(piece(context, "monitor", 0.0F, 0.0F, 0.0F, true, STATIC));
        return List.copyOf(list);
    }

    private static void control(
            BlockEntityRendererProvider.Context context, List<Piece> list, String name, LookTarget target, Animate animate) {
        ConsoleControlSpec spec = Series7ConsoleControls.spec(target);
        list.add(piece(context, name, spec.panelYaw(), spec.mountX(), spec.mountZ(), false, animate));
    }

    private static Piece piece(
            BlockEntityRendererProvider.Context context, String name, float yaw, float x, float z, boolean monitor,
            Animate animate) {
        ModelLayerLocation layer = Series7ControlModel.layer(name);
        Model<? super TardisRenderState> model = new Series7ControlModel(context.bakeLayer(layer), layer);
        Model<? super TardisRenderState> emissive = EntityModelEmissive.has(layer)
                ? new Series7ControlModel(context.bakeLayer(EntityModelEmissive.emissiveLayer(layer)), layer)
                : null;
        return new Piece(model, emissive, EntityModelTextures.get(layer), yaw, x, z, monitor, animate);
    }

    private static Animate reader(String key, ToDoubleFunction<ExteriorEnvironmentReadout.Reading> value) {
        return (state, anim) -> {
            ExteriorEnvironmentReadout.Reading reading = state.display.reading();
            float target = reading.needle((float) value.applyAsDouble(reading));
            anim.setNeedle(state.animator.value("needle_" + key, target, state.timeTicks,
                    Series7ControlAnimator.Curve.EASE_OUT_CUBIC));
        };
    }

    private static Animate lock(String channel, java.util.function.Predicate<ConsoleDisplayState> locked) {
        return (state, anim) -> anim.setChannel(channel, state.animator.value(
                channel, locked.test(state.display) ? 1.0F : 0.0F, state.timeTicks,
                Series7ControlAnimator.Curve.EASE_OUT_CUBIC));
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
