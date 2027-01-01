package com.adamkali.dwm.render;

import com.adamkali.dwm.model.json.EntityModelTextures;
import com.adamkali.dwm.block.ConsoleControlSpec;
import com.adamkali.dwm.block.FirstDoctorConsoleBlock;
import com.adamkali.dwm.block.FirstDoctorConsoleControls;
import com.adamkali.dwm.block.FirstDoctorConsoleControls.LookTarget;
import com.adamkali.dwm.block.entities.FirstDoctorConsoleBlockEntity;
import com.adamkali.dwm.model.tileentity.FirstDoctorConsoleModel;
import com.adamkali.dwm.model.tileentity.TardisModels;
import com.adamkali.dwm.model.tileentity.TardisModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import com.adamkali.dwm.render.state.FirstDoctorConsoleBlockEntityRenderState;
import com.adamkali.dwm.render.state.TardisRenderState;
import com.adamkali.dwm.tardis.data.model.TardisChameleonVariant;
import com.adamkali.dwm.tardis.data.model.TardisTravelPhase;
import com.adamkali.dwm.tardis.logic.ConsoleDisplayState;
import com.adamkali.dwm.tardis.logic.TardisLogic;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.HashMap;
import java.util.List;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public class FirstDoctorConsoleBlockEntityRenderer
        implements BlockEntityRenderer<FirstDoctorConsoleBlockEntity, FirstDoctorConsoleBlockEntityRenderState> {
    private static final float PX = 1.0f / 16.0f;
    /** Uniform scale for the translucent shell hologram above the chameleon dial. */
    private static final float HOLOGRAM_SCALE = 0.125F;
    /** Deck-local Y lift (model pixels) so the hologram sits above the dial. */
    private static final float HOLOGRAM_Y_OFFSET_PX = 5.0F;
    private static final int HOLOGRAM_COLOR = ARGB.color(0x88, 0xAA, 0xEE, 0xFF);
    /** ~8s per full revolution (360° / 160 ticks). */
    static final float HOLOGRAM_DEGREES_PER_TICK = 360.0F / 160.0F;
    /** Bob angular speed (~1.25s period at 20 TPS). */
    static final float HOLOGRAM_BOB_SPEED = 0.08F;
    /** Peak vertical bob displacement in blocks (deck-local Y). */
    static final float HOLOGRAM_BOB_AMPLITUDE = 0.03F;

    private final FirstDoctorConsoleModel model;
    private final List<ConsoleWidgets.Mounted> widgets;
    private final HashMap<TardisChameleonVariant, TardisModel> shellModelCache = new HashMap<>();
    private final HashMap<TardisChameleonVariant, Identifier> shellTextureCache = new HashMap<>();

    public FirstDoctorConsoleBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
        this.model = new FirstDoctorConsoleModel(
                context.bakeLayer(FirstDoctorConsoleModel.LAYER_LOCATION));
        this.widgets = ConsoleWidgets.create(context);

        for (TardisChameleonVariant variant : TardisChameleonVariant.values()) {
            ModelLayerLocation layer = TardisModels.layer(variant);
            cacheShell(variant, new TardisModel(context.bakeLayer(layer), layer), EntityModelTextures.get(layer));
        }
    }

    private void cacheShell(TardisChameleonVariant variant, TardisModel shellModel, Identifier texture) {
        shellModelCache.put(variant, shellModel);
        shellTextureCache.put(variant, texture);
    }

    @Override
    public FirstDoctorConsoleBlockEntityRenderState createRenderState() {
        return new FirstDoctorConsoleBlockEntityRenderState();
    }

    @Override
    public void extractRenderState(
            FirstDoctorConsoleBlockEntity entity,
            FirstDoctorConsoleBlockEntityRenderState state,
            float partialTicks,
            Vec3 cameraPosition,
            ModelFeatureRenderer.CrumblingOverlay breakProgress
    ) {
        BlockEntityRenderer.super.extractRenderState(entity, state, partialTicks, cameraPosition, breakProgress);

        BlockState blockState = entity.getBlockState();
        state.facing = blockState.getValueOrElse(FirstDoctorConsoleBlock.FACING, Direction.NORTH);

        TardisTravelPhase phase = TardisLogic.getTravelPhase(entity.getTardisId());
        Level world = entity.getLevel();
        float timeTicks = world == null ? partialTicks : world.getGameTime() + partialTicks;
        ConsoleDisplayState display = entity.syncedDisplay();
        state.display = display;
        state.traveling = phase.isTraveling();
        state.rotorBobOffset = FirstDoctorConsoleModel.rotorBobOffset(
                timeTicks, phase.isTraveling(), display.stabilisersEnabled());
        state.rotorSpinRadians = FirstDoctorConsoleModel.rotorSpinRadians(
                timeTicks, phase.isTraveling(), display.stabilisersEnabled());
        state.hologramYawDegrees = hologramYawDegrees(timeTicks);
        state.hologramBobOffset = hologramBobOffset(timeTicks);

        if (world != null && world.isClientSide() && state.traveling && !display.stabilisersEnabled()) {
            spawnUnstabilisedRotorSmoke(world, entity.getBlockPos());
        }
    }

    /** Light smoke around the time rotor while traveling with stabilisers off. */
    private static void spawnUnstabilisedRotorSmoke(Level world, net.minecraft.core.BlockPos pos) {
        var random = world.getRandom();
        if (random.nextFloat() > 0.35F) {
            return;
        }
        double x = pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 0.35;
        double y = pos.getY() + 1.35 + random.nextDouble() * 0.45;
        double z = pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 0.35;
        world.addParticle(
                random.nextBoolean() ? ParticleTypes.SMOKE : ParticleTypes.LARGE_SMOKE,
                x,
                y,
                z,
                0.0,
                0.02,
                0.0
        );
    }

    /** Continuous turntable yaw in degrees from game time. */
    static float hologramYawDegrees(float timeTicks) {
        return timeTicks * HOLOGRAM_DEGREES_PER_TICK;
    }

    /** Slight vertical hover offset from game time. */
    static float hologramBobOffset(float timeTicks) {
        return (float) Math.sin(timeTicks * HOLOGRAM_BOB_SPEED) * HOLOGRAM_BOB_AMPLITUDE;
    }

    @Override
    public void submit(
            FirstDoctorConsoleBlockEntityRenderState state,
            PoseStack poseStack,
            SubmitNodeCollector submitNodeCollector,
            CameraRenderState camera
    ) {
        TardisRenderState animState = new TardisRenderState();
        animState.setRotorBobOffset(state.rotorBobOffset);
        animState.setRotorSpinRadians(state.rotorSpinRadians);
        ConsoleWidgets.applyDisplay(animState, state.display);

        poseStack.pushPose();
        applyTransforms(poseStack, state.facing);

        submitNodeCollector.submitModel(
                model,
                animState,
                poseStack,
                RenderTypes.entityTranslucent(EntityModelTextures.get(FirstDoctorConsoleModel.LAYER_LOCATION)),
                state.lightCoords,
                OverlayTexture.NO_OVERLAY,
                0,
                state.breakProgress);

        for (ConsoleWidgets.Mounted widget : widgets) {
            submitMounted(poseStack, submitNodeCollector, state, animState, widget);
            if (widget.target() == LookTarget.CHAMELEON_CIRCUIT) {
                submitChameleonHologram(poseStack, submitNodeCollector, state);
            }
        }

        poseStack.popPose();
    }

    private void submitMounted(
            PoseStack poseStack,
            SubmitNodeCollector submitNodeCollector,
            FirstDoctorConsoleBlockEntityRenderState state,
            TardisRenderState animState,
            ConsoleWidgets.Mounted widget
    ) {
        ConsoleControlSpec layout = FirstDoctorConsoleControls.spec(widget.target());
        if (layout == null) {
            return;
        }
        if (widget.needle() != null) {
            animState.setNeedle((float) widget.needle().applyAsDouble(state.display));
        }
        poseStack.pushPose();
        applyPanelControlTransforms(poseStack, layout);
        submitNodeCollector.submitModel(
                widget.model(),
                animState,
                poseStack,
                RenderTypes.entityCutout(widget.texture()),
                state.lightCoords,
                OverlayTexture.NO_OVERLAY,
                0,
                state.breakProgress);
        poseStack.popPose();
    }

    private void submitChameleonHologram(
            PoseStack poseStack,
            SubmitNodeCollector submitNodeCollector,
            FirstDoctorConsoleBlockEntityRenderState state
    ) {
        TardisChameleonVariant variant = state.display == null
                ? TardisChameleonVariant.TT_CAPSULE
                : state.display.variant();
        TardisModel shellModel = shellModelCache.get(variant);
        Identifier texture = shellTextureCache.get(variant);
        if (shellModel == null || texture == null) {
            return;
        }

        TardisRenderState hologramAnim = new TardisRenderState();
        hologramAnim.setDoorSwingProgress(0.0F);

        poseStack.pushPose();
        applyPanel6ChameleonHologramTransforms(poseStack, state.hologramYawDegrees, state.hologramBobOffset);
        int light = state.lightCoords;
        submitNodeCollector.submitCustomGeometry(
                poseStack,
                RenderTypes.entityTranslucent(texture),
                (pose, consumer) -> {
                    PoseStack local = new PoseStack();
                    local.last().set(pose);
                    shellModel.setupAnim(hologramAnim);
                    shellModel.renderToBuffer(local, consumer, light, OverlayTexture.NO_OVERLAY, HOLOGRAM_COLOR);
                });
        poseStack.popPose();
    }

    /**
     * Console model keeps Blockbench Y-up cuboids (unlike Java-entity door exports),
     * so no X-180 flip — only center on the block, scale, and yaw for facing.
     */
    static void applyTransforms(PoseStack matrices, Direction facing) {
        matrices.translate(0.5, 0.0, 0.5);
        matrices.scale(1.0f, 0.8f, 1.0f);
        matrices.mulPose(Axis.YP.rotationDegrees(-Direction.getYRot(facing)));
    }

    /**
     * Mount at the chameleon control, lift above the dial (with bob), undo deck
     * pitch so the shell stands upright for the player, then scale, Java-entity
     * orientation, and turntable yaw.
     */
    static void applyPanel6ChameleonHologramTransforms(
            PoseStack matrices,
            float yawDegrees,
            float bobOffset
    ) {
        ConsoleControlSpec chameleon = FirstDoctorConsoleControls.spec(LookTarget.CHAMELEON_CIRCUIT);
        if (chameleon == null) {
            return;
        }
        applyPanelControlTransforms(
                matrices,
                chameleon.panelYaw(),
                1.0F,
                chameleon.mountX(),
                chameleon.mountY(),
                chameleon.mountZ()
        );
        matrices.translate(0.0, HOLOGRAM_Y_OFFSET_PX * PX + bobOffset, 0.0);
        matrices.mulPose(Axis.XP.rotation(-FirstDoctorConsoleControls.DECK_PITCH_RAD));
        matrices.scale(HOLOGRAM_SCALE, HOLOGRAM_SCALE, HOLOGRAM_SCALE);
        matrices.mulPose(Axis.XP.rotationDegrees(180.0f));
        matrices.translate(0.0, -1.5, 0.0);
        matrices.mulPose(Axis.YP.rotationDegrees(yawDegrees));
    }

    private static void applyPanelControlTransforms(PoseStack matrices, ConsoleControlSpec layout) {
        applyPanelControlTransforms(
                matrices,
                layout.panelYaw(),
                layout.scale(),
                layout.mountX(),
                layout.mountY(),
                layout.mountZ()
        );
    }

    private static void applyPanelControlTransforms(
            PoseStack matrices,
            float panelYawRad,
            float scale,
            float mountXPx,
            float mountYPx,
            float mountZPx
    ) {
        matrices.translate(0.0, FirstDoctorConsoleControls.PANEL_PIVOT_Y_PX * PX, 0.0);
        matrices.mulPose(Axis.YP.rotation(panelYawRad));

        matrices.translate(
                0.0,
                FirstDoctorConsoleControls.DECK_PIVOT_Y_PX * PX,
                FirstDoctorConsoleControls.DECK_PIVOT_Z_PX * PX
        );
        matrices.mulPose(Axis.XP.rotation(FirstDoctorConsoleControls.DECK_PITCH_RAD));

        matrices.translate(
                mountXPx * PX,
                mountYPx * PX,
                mountZPx * PX
        );
        matrices.scale(scale, scale, scale);
    }

    @Override
    public int getViewDistance() {
        return 64;
    }
}
