package com.adamkali.dwm.client;

import com.adamkali.dwm.DWMReference;
import com.adamkali.dwm.block.DWMBlocks;
import com.adamkali.dwm.block.wood.RegisteredWoodFamily;
import com.adamkali.dwm.entity.DWMEntityTypes;
import com.adamkali.dwm.model.armor.EvaSuitModel;
import com.adamkali.dwm.model.entity.BroakirModel;
import com.adamkali.dwm.model.entity.CyberMondanModel;
import com.adamkali.dwm.model.entity.CybermasterModel;
import com.adamkali.dwm.model.entity.CybusCybermanModel;
import com.adamkali.dwm.model.entity.DalekLaserModel;
import com.adamkali.dwm.model.entity.DalekMutantModel;
import com.adamkali.dwm.model.entity.DalekModel;
import com.adamkali.dwm.model.entity.FlutterwingModel;
import com.adamkali.dwm.model.entity.FrostbackModel;
import com.adamkali.dwm.model.entity.LanternmothModel;
import com.adamkali.dwm.model.entity.ParadigmDalekModel;
import com.adamkali.dwm.model.entity.TimeWarDalekModel;
import com.adamkali.dwm.model.entity.MondasianModel;
import com.adamkali.dwm.model.entity.ThalModel;
import com.adamkali.dwm.model.entity.WeepingAngelModel;
import com.adamkali.dwm.render.WeepingAngelRenderer;
import com.adamkali.dwm.model.entity.TimeLordModel;
import com.adamkali.dwm.model.entity.WeaponsGradeCybermanModel;
import com.adamkali.dwm.model.json.JsonEntityModelLayers;
import com.adamkali.dwm.render.BroakirRenderer;
import com.adamkali.dwm.render.CybermanRenderer;
import com.adamkali.dwm.render.DalekLaserRenderer;
import com.adamkali.dwm.render.DalekMutantRenderer;
import com.adamkali.dwm.render.DalekRenderer;
import com.adamkali.dwm.render.FlutterwingRenderer;
import com.adamkali.dwm.render.FrostbackRenderer;
import com.adamkali.dwm.render.LanternmothRenderer;
import com.adamkali.dwm.render.MewingDogRenderer;
import com.adamkali.dwm.render.ParadigmDalekRenderer;
import com.adamkali.dwm.render.EvaSuitArmorRenderer;
import com.adamkali.dwm.render.MondasianRenderer;
import com.adamkali.dwm.render.ThalRenderer;
import com.adamkali.dwm.render.TimeLordRenderer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.object.boat.BoatModel;
import net.minecraft.client.renderer.entity.BoatRenderer;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.minecraft.resources.Identifier;

public final class DWMEntityRenderers {
    private DWMEntityRenderers() {
    }

    public static void initialize() {
        JsonEntityModelLayers.registerArmor(EvaSuitModel.LAYER_SET);
        EvaSuitArmorRenderer.register();

        for (RegisteredWoodFamily family : DWMBlocks.WOOD_FAMILIES) {
            ModelLayerLocation layer = new ModelLayerLocation(
                    Identifier.fromNamespaceAndPath(DWMReference.MOD_ID, "boat/" + family.definition().id()),
                    "main"
            );
            ModelLayerRegistry.registerModelLayer(layer, BoatModel::createBoatModel);
            EntityRendererRegistry.register(
                    family.boatEntity(),
                    context -> new BoatRenderer(context, layer)
            );
        }
        EntityRendererRegistry.register(DWMEntityTypes.TARDIS_SEAT, NoopRenderer::new);
        EntityRendererRegistry.register(DWMEntityTypes.CONSOLE_CONTROL, NoopRenderer::new);
        JsonEntityModelLayers.register(BroakirModel.LAYER_LOCATION);
        EntityRendererRegistry.register(DWMEntityTypes.BROAKIR, BroakirRenderer::new);
        JsonEntityModelLayers.register(FlutterwingModel.LAYER_LOCATION);
        EntityRendererRegistry.register(DWMEntityTypes.FLUTTERWING, FlutterwingRenderer::new);
        EntityRendererRegistry.register(DWMEntityTypes.MEWING_DOG, MewingDogRenderer::new);
        JsonEntityModelLayers.register(FrostbackModel.LAYER_LOCATION);
        JsonEntityModelLayers.register(FrostbackModel.CALF_LAYER_LOCATION);
        EntityRendererRegistry.register(DWMEntityTypes.FROSTBACK, FrostbackRenderer::new);
        JsonEntityModelLayers.registerWithEmissive(LanternmothModel.LAYER_LOCATION);
        EntityRendererRegistry.register(DWMEntityTypes.LANTERNMOTH, LanternmothRenderer::new);
        JsonEntityModelLayers.register(TimeLordModel.LAYER_LOCATION);
        EntityRendererRegistry.register(DWMEntityTypes.TIME_LORD, TimeLordRenderer::new);
        JsonEntityModelLayers.register(ThalModel.LAYER_LOCATION);
        EntityRendererRegistry.register(DWMEntityTypes.THAL, ThalRenderer::new);
        JsonEntityModelLayers.registerWithEmissive(MondasianModel.LAYER_LOCATION);
        EntityRendererRegistry.register(DWMEntityTypes.MONDASIAN, MondasianRenderer::new);
        JsonEntityModelLayers.register(WeepingAngelModel.LAYER_LOCATION);
        EntityRendererRegistry.register(DWMEntityTypes.WEEPING_ANGEL, WeepingAngelRenderer::new);
        JsonEntityModelLayers.registerWithEmissive(DalekModel.LAYER_LOCATION);
        JsonEntityModelLayers.registerWithEmissive(TimeWarDalekModel.LAYER_LOCATION);
        EntityRendererRegistry.register(DWMEntityTypes.DALEK, DalekRenderer::new);
        JsonEntityModelLayers.registerWithEmissive(ParadigmDalekModel.LAYER_LOCATION);
        EntityRendererRegistry.register(DWMEntityTypes.PARADIGM_DALEK, ParadigmDalekRenderer::new);
        JsonEntityModelLayers.register(DalekMutantModel.LAYER_LOCATION);
        EntityRendererRegistry.register(DWMEntityTypes.DALEK_MUTANT, DalekMutantRenderer::new);
        JsonEntityModelLayers.register(DalekLaserModel.LAYER_LOCATION);
        EntityRendererRegistry.register(DWMEntityTypes.DALEK_LASER, DalekLaserRenderer::new);
        JsonEntityModelLayers.register(CyberMondanModel.LAYER_LOCATION);
        EntityRendererRegistry.register(DWMEntityTypes.CYBERMONDAN,
                context -> new CybermanRenderer<>(context, CyberMondanModel.LAYER_LOCATION, CyberMondanModel::new));
        JsonEntityModelLayers.register(CybusCybermanModel.LAYER_LOCATION);
        EntityRendererRegistry.register(DWMEntityTypes.CYBUS_CYBERMAN,
                context -> new CybermanRenderer<>(context, CybusCybermanModel.LAYER_LOCATION, CybusCybermanModel::new));
        JsonEntityModelLayers.register(CybermasterModel.LAYER_LOCATION);
        EntityRendererRegistry.register(DWMEntityTypes.CYBERMASTER,
                context -> new CybermanRenderer<>(context, CybermasterModel.LAYER_LOCATION, CybermasterModel::new));
        JsonEntityModelLayers.register(WeaponsGradeCybermanModel.LAYER_LOCATION);
        EntityRendererRegistry.register(DWMEntityTypes.WEAPONS_GRADE_CYBERMAN,
                context -> new CybermanRenderer<>(context, WeaponsGradeCybermanModel.LAYER_LOCATION, WeaponsGradeCybermanModel::new));
    }
}
