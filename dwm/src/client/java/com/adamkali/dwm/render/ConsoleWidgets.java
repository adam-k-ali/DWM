package com.adamkali.dwm.render;

import com.adamkali.dwm.block.FirstDoctorConsoleControls.LookTarget;
import com.adamkali.dwm.model.json.EntityModelTextures;
import com.adamkali.dwm.model.tileentity.ArsControlModel;
import com.adamkali.dwm.model.tileentity.BiomeSelectorModel;
import com.adamkali.dwm.model.tileentity.ChameleonCircuitModel;
import com.adamkali.dwm.model.tileentity.CloakLeverModel;
import com.adamkali.dwm.model.tileentity.CoordinateLockModel;
import com.adamkali.dwm.model.tileentity.DoorLockModel;
import com.adamkali.dwm.model.tileentity.FastReturnModel;
import com.adamkali.dwm.model.tileentity.MaterialisationLeverModel;
import com.adamkali.dwm.model.tileentity.PlanetLocatorModel;
import com.adamkali.dwm.model.tileentity.PlayerLocatorModel;
import com.adamkali.dwm.model.tileentity.RadiationReaderModel;
import com.adamkali.dwm.model.tileentity.ReaderModel;
import com.adamkali.dwm.model.tileentity.StabilisersModel;
import com.adamkali.dwm.model.tileentity.TelepathicCircuitModel;
import com.adamkali.dwm.model.tileentity.WaypointSelectorModel;
import com.adamkali.dwm.render.state.TardisRenderState;
import com.adamkali.dwm.tardis.logic.ArtronLogic;
import com.adamkali.dwm.tardis.logic.ConsoleDisplayState;
import com.adamkali.dwm.tardis.logic.ExteriorEnvironmentReadout;
import java.util.List;
import java.util.function.ToDoubleFunction;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.Nullable;

/**
 * The control widget meshes shared by every console renderer: one mounted widget per control, with the
 * instrument needle (if any) it reads from the synced {@link ConsoleDisplayState}. Where each one sits is the
 * console's own {@code ConsoleControlLayout}; this only says what to draw.
 */
final class ConsoleWidgets {
    private ConsoleWidgets() {
    }

    /** A control's mesh, its texture, and how its needle (if it has one) follows the display. */
    record Mounted(
            LookTarget target,
            Model<? super TardisRenderState> model,
            Identifier texture,
            @Nullable ToDoubleFunction<ConsoleDisplayState> needle
    ) {
    }

    static List<Mounted> create(BlockEntityRendererProvider.Context context) {
        ReaderModel readerModel = new ReaderModel(context.bakeLayer(ReaderModel.LAYER_LOCATION));

        return List.of(
                widget(LookTarget.BIOME_SELECTOR,
                        new BiomeSelectorModel(context.bakeLayer(BiomeSelectorModel.LAYER_LOCATION)),
                        EntityModelTextures.get(BiomeSelectorModel.LAYER_LOCATION), null),
                widget(LookTarget.WAYPOINT_SELECTOR,
                        new WaypointSelectorModel(context.bakeLayer(WaypointSelectorModel.LAYER_LOCATION)),
                        EntityModelTextures.get(WaypointSelectorModel.LAYER_LOCATION), null),
                widget(LookTarget.PLAYER_LOCATOR,
                        new PlayerLocatorModel(context.bakeLayer(PlayerLocatorModel.LAYER_LOCATION)),
                        EntityModelTextures.get(PlayerLocatorModel.LAYER_LOCATION), null),
                widget(LookTarget.PLANET_LOCATOR,
                        new PlanetLocatorModel(context.bakeLayer(PlanetLocatorModel.LAYER_LOCATION)),
                        EntityModelTextures.get(PlanetLocatorModel.LAYER_LOCATION), null),
                widget(LookTarget.CHAMELEON_CIRCUIT,
                        new ChameleonCircuitModel(context.bakeLayer(ChameleonCircuitModel.LAYER_LOCATION)),
                        EntityModelTextures.get(ChameleonCircuitModel.LAYER_LOCATION), null),
                widget(LookTarget.MATERIALISATION_LEVER,
                        new MaterialisationLeverModel(context.bakeLayer(MaterialisationLeverModel.LAYER_LOCATION)),
                        EntityModelTextures.get(MaterialisationLeverModel.LAYER_LOCATION), null),
                widget(LookTarget.FAST_RETURN,
                        new FastReturnModel(context.bakeLayer(FastReturnModel.LAYER_LOCATION)),
                        EntityModelTextures.get(FastReturnModel.LAYER_LOCATION), null),
                widget(LookTarget.STABILISERS,
                        new StabilisersModel(context.bakeLayer(StabilisersModel.LAYER_LOCATION)),
                        EntityModelTextures.get(StabilisersModel.LAYER_LOCATION), null),
                widget(LookTarget.OXYGEN_READER, readerModel, ReaderModel.OXYGEN_TEXTURE,
                        display -> needle(display.reading(), ExteriorEnvironmentReadout.Reading::oxygen)),
                widget(LookTarget.PRESSURE_READER, readerModel, ReaderModel.PRESSURE_TEXTURE,
                        display -> needle(display.reading(), ExteriorEnvironmentReadout.Reading::pressure)),
                widget(LookTarget.TEMPERATURE_READER, readerModel, ReaderModel.TEMPERATURE_TEXTURE,
                        display -> needle(display.reading(), ExteriorEnvironmentReadout.Reading::temperature)),
                widget(LookTarget.RADIATION_READER,
                        new RadiationReaderModel(context.bakeLayer(RadiationReaderModel.LAYER_LOCATION)),
                        EntityModelTextures.get(RadiationReaderModel.LAYER_LOCATION),
                        display -> needle(display.reading(), ExteriorEnvironmentReadout.Reading::radiation)),
                widget(LookTarget.REFUELER, readerModel, ReaderModel.REFUELER_TEXTURE,
                        display -> ArtronLogic.needleFrom(display.artron(), display.artronCapacity())),
                widget(LookTarget.TELEPATHIC_CIRCUIT,
                        new TelepathicCircuitModel(context.bakeLayer(TelepathicCircuitModel.LAYER_LOCATION)),
                        EntityModelTextures.get(TelepathicCircuitModel.LAYER_LOCATION), null),
                widget(LookTarget.CLOAK,
                        new CloakLeverModel(context.bakeLayer(CloakLeverModel.LAYER_LOCATION)),
                        EntityModelTextures.get(CloakLeverModel.LAYER_LOCATION), null),
                widget(LookTarget.DOOR_LOCK,
                        new DoorLockModel(context.bakeLayer(DoorLockModel.LAYER_LOCATION)),
                        EntityModelTextures.get(DoorLockModel.LAYER_LOCATION), null),
                // One mesh for all three coordinate-lock pads; Y/Z are hitboxes only.
                widget(LookTarget.COORDINATE_LOCK_X,
                        new CoordinateLockModel(context.bakeLayer(CoordinateLockModel.LAYER_LOCATION)),
                        EntityModelTextures.get(CoordinateLockModel.LAYER_LOCATION), null),
                widget(LookTarget.ARS,
                        new ArsControlModel(context.bakeLayer(ArsControlModel.LAYER_LOCATION)),
                        EntityModelTextures.get(ArsControlModel.LAYER_LOCATION), null)
        );
    }

    /** Copies the console's toggles onto the animation state the widget meshes read. */
    static void applyDisplay(TardisRenderState animState, ConsoleDisplayState display) {
        ConsoleDisplayState safe = display == null ? ConsoleDisplayState.defaults() : display;
        animState.setStabilisersEnabled(safe.stabilisersEnabled());
        animState.setCloaked(safe.cloaked());
        animState.setDoorsLocked(safe.doorsLocked());
        animState.setLockX(safe.lockX());
        animState.setLockY(safe.lockY());
        animState.setLockZ(safe.lockZ());
    }

    private static Mounted widget(
            LookTarget target,
            Model<? super TardisRenderState> controlModel,
            Identifier texture,
            @Nullable ToDoubleFunction<ConsoleDisplayState> needle
    ) {
        return new Mounted(target, controlModel, texture, needle);
    }

    private static float needle(
            ExteriorEnvironmentReadout.Reading reading,
            ToDoubleFunction<ExteriorEnvironmentReadout.Reading> value
    ) {
        return reading.needle((float) value.applyAsDouble(reading));
    }
}
