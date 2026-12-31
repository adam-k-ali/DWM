package com.adamkali.dwm;

import com.adamkali.dwm.advancement.DWMCriteria;
import com.adamkali.dwm.analytics.DWMStatistics;
import com.adamkali.dwm.block.DWMBlocks;
import com.adamkali.dwm.block.definition.BlockDefinitions;
import com.adamkali.dwm.block.DWMWoodTypes;
import com.adamkali.dwm.block.entities.DWMBlockEntities;
import com.adamkali.dwm.command.BattleCommands;
import com.adamkali.dwm.command.TardisCommands;
import com.adamkali.dwm.config.DWMConfig;
import com.adamkali.dwm.entity.DWMEntityTypes;
import com.adamkali.dwm.entity.WeepingAngelDisplacement;
import com.adamkali.dwm.entity.definition.EntityDefinitions;
import com.adamkali.dwm.guide.FieldGuideGrant;
import com.adamkali.dwm.guide.FieldGuideRegistries;
import com.adamkali.dwm.item.DWMDataComponents;
import com.adamkali.dwm.item.DWMItems;
import com.adamkali.dwm.item.definition.ItemDefinitions;
import com.adamkali.dwm.network.ServerPayloadTypeRegistry;
import com.adamkali.dwm.sound.DWMSounds;
import com.adamkali.dwm.tardis.data.TardisDataLoader;
import com.adamkali.dwm.tardis.interior.migration.TardisPlotMigrationHooks;
import com.adamkali.dwm.tardis.interior.ars.ArsRegistries;
import com.adamkali.dwm.tardis.logic.TardisTravelService;
import com.adamkali.dwm.tardis.portal.PortalStreamSyncService;
import com.adamkali.dwm.tardis.worldgen.DWMStructureProcessors;
import com.adamkali.dwm.world.structure.DWMStructurePieceTypes;
import com.adamkali.dwm.world.structure.DWMStructurePoolElementTypes;
import com.adamkali.dwm.world.structure.DWMStructureTypes;
import com.adamkali.dwm.world.DWMPlacedFeatures;
import com.adamkali.dwm.world.DWMTrunkPlacers;
import com.adamkali.dwm.world.event.DalekThalBattleService;
import com.adamkali.dwm.world.radiation.RadiationExposureService;
import com.mojang.logging.LogUtils;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.storage.LevelResource;
import org.slf4j.Logger;

public class DWMMain implements ModInitializer {
    private static final Logger LOGGER = LogUtils.getLogger();

    @Override
    public void onInitialize() {
        LOGGER.info("Initializing Doctor Who Mod");
        DWMConfig.init();
        DWMCriteria.initialize();
        DWMStatistics.initialize();
        DWMWoodTypes.initialize();
        BlockDefinitions.initialize();
        ItemDefinitions.initialize();
        DWMBlocks.initialize();
        EntityDefinitions.initialize();
        DWMEntityTypes.initialize();
        DWMDataComponents.initialize();
        DWMItems.initialize();
        DWMBlockEntities.initialize();
        DWMSounds.initialize();
        DWMTrunkPlacers.initialize();
        DWMStructureProcessors.initialize();
        DWMStructureTypes.initialize();
        DWMStructurePoolElementTypes.initialize();
        DWMStructurePieceTypes.initialize();
        FieldGuideRegistries.initialize();
        ArsRegistries.initialize();
        FieldGuideGrant.initialize();
        ServerPayloadTypeRegistry.initialize();
        PortalStreamSyncService.initialize();
        TardisTravelService.initialize();
        RadiationExposureService.initialize();
        TardisCommands.initialize();
        DalekThalBattleService.initialize();
        WeepingAngelDisplacement.initialize();
        BattleCommands.initialize();
        BiomeModifications.addFeature(
                BiomeSelectors.tag(BiomeTags.IS_OVERWORLD),
                GenerationStep.Decoration.UNDERGROUND_ORES,
                DWMPlacedFeatures.ZEITON_ORE_OVERWORLD
        );
        // Rare, one at a time. The cave-only rule lives in WeepingAngelSpawnRules (the entity's spawn predicate).
        BiomeModifications.addSpawn(
                BiomeSelectors.foundInOverworld(),
                MobCategory.MONSTER,
                DWMEntityTypes.WEEPING_ANGEL,
                3, 1, 1
        );
        ServerLifecycleEvents.SERVER_STARTED.register(server -> {
            TardisDataLoader.tardisSaveDirectory = server.getWorldPath(LevelResource.ROOT).resolve("tardis_data");
            TardisPlotMigrationHooks.onServerStarted(server);
        });
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> TardisDataLoader.unload());
        TardisPlotMigrationHooks.initialize();
        ServerLifecycleEvents.AFTER_SAVE.register((server, flush, force) -> {
            TardisDataLoader.save();
        });

        LOGGER.info("Doctor Who Mod initialized");
    }

}
