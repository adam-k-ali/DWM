package com.adamkali.dwm.datagen;

import com.adamkali.dwm.DWMReference;
import com.adamkali.dwm.block.ConversionChamberBlock;
import com.adamkali.dwm.block.DWMBlocks;
import com.adamkali.dwm.block.wood.RegisteredWoodFamily;
import com.adamkali.dwm.item.DWMDataComponents;
import com.adamkali.dwm.item.DWMItems;
import net.fabricmc.fabric.api.client.datagen.v1.provider.FabricModelProvider;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.blockstates.MultiVariantGenerator;
import net.minecraft.client.data.models.blockstates.PropertyDispatch;
import net.minecraft.client.data.models.model.ItemModelUtils;
import net.minecraft.client.data.models.model.ModelLocationUtils;
import net.minecraft.client.data.models.model.ModelTemplate;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.minecraft.client.data.models.model.TextureMapping;
import net.minecraft.client.data.models.model.TextureSlot;
import net.minecraft.client.data.models.model.TexturedModel;
import net.minecraft.client.renderer.item.properties.conditional.HasComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

import java.util.Optional;

public class DWMModelProvider extends FabricModelProvider {
    private static final ModelTemplate GRAVELIGHT_FUNGUS_TEMPLATE = new ModelTemplate(
            Optional.of(Identifier.fromNamespaceAndPath(DWMReference.MOD_ID, "block/template_gravelight_fungus")),
            Optional.empty(),
            TextureSlot.TEXTURE
    );

    public DWMModelProvider(FabricPackOutput output) {
        super(output);
    }

    @Override
    public void generateBlockStateModels(BlockModelGenerators blockStateModelGenerator) {
        registerCubeAll(blockStateModelGenerator, DWMBlocks.GALLIFREY_STONE);
        registerCubeFamily(
                blockStateModelGenerator,
                DWMBlocks.GALLIFREY_STONE_BRICKS,
                DWMBlocks.GALLIFREY_STONE_BRICK_STAIRS,
                DWMBlocks.GALLIFREY_STONE_BRICK_SLAB,
                DWMBlocks.GALLIFREY_STONE_BRICK_WALL
        );
        registerCubeAll(blockStateModelGenerator, DWMBlocks.CHISELED_GALLIFREY_STONE_BRICKS);
        registerCubeAll(blockStateModelGenerator, DWMBlocks.CRACKED_GALLIFREY_STONE_BRICKS);
        registerCubeFamily(
                blockStateModelGenerator,
                DWMBlocks.MOSSY_GALLIFREY_STONE_BRICKS,
                DWMBlocks.MOSSY_GALLIFREY_STONE_BRICK_STAIRS,
                DWMBlocks.MOSSY_GALLIFREY_STONE_BRICK_SLAB,
                DWMBlocks.MOSSY_GALLIFREY_STONE_BRICK_WALL
        );
        registerCubeFamily(
                blockStateModelGenerator,
                DWMBlocks.GALLIFREY_COBBLESTONE,
                DWMBlocks.GALLIFREY_COBBLESTONE_STAIRS,
                DWMBlocks.GALLIFREY_COBBLESTONE_SLAB,
                DWMBlocks.GALLIFREY_COBBLESTONE_WALL
        );
        registerCubeFamily(
                blockStateModelGenerator,
                DWMBlocks.GALLIFREY_MOSSY_COBBLESTONE,
                DWMBlocks.GALLIFREY_MOSSY_COBBLESTONE_STAIRS,
                DWMBlocks.GALLIFREY_MOSSY_COBBLESTONE_SLAB,
                DWMBlocks.GALLIFREY_MOSSY_COBBLESTONE_WALL
        );
        registerCubeSlab(
                blockStateModelGenerator,
                DWMBlocks.GALLIFREY_SMOOTH_STONE,
                DWMBlocks.GALLIFREY_SMOOTH_STONE_SLAB
        );
        registerCubeAll(blockStateModelGenerator, DWMBlocks.GALLIFREY_SAND);
        registerCubeAll(blockStateModelGenerator, DWMBlocks.GALLIFREY_DIRT);
        registerCubeAll(blockStateModelGenerator, DWMBlocks.GALLIFREY_COARSE_DIRT);
        registerGallifreyGrass(blockStateModelGenerator);

        registerCubeAll(blockStateModelGenerator, DWMBlocks.CITADEL_WALL);
        registerCubeAll(blockStateModelGenerator, DWMBlocks.CITADEL_PANEL);
        registerCubeAll(blockStateModelGenerator, DWMBlocks.CITADEL_TILE);
        registerCubeAll(blockStateModelGenerator, DWMBlocks.CITADEL_GLASS);

        registerSandstone(blockStateModelGenerator, DWMBlocks.GALLIFREY_SANDSTONE);
        registerCutSandstone(blockStateModelGenerator, DWMBlocks.GALLIFREY_CUT_SANDSTONE, DWMBlocks.GALLIFREY_SANDSTONE);
        registerChiseledSandstone(blockStateModelGenerator, DWMBlocks.GALLIFREY_CHISELED_SANDSTONE, DWMBlocks.GALLIFREY_SANDSTONE);

        registerOrangeSandFamily(blockStateModelGenerator);
        registerToyotaBlocks(blockStateModelGenerator);
        registerPetrifiedFamily(blockStateModelGenerator);

        for (RegisteredWoodFamily family : DWMBlocks.WOOD_FAMILIES) {
            WoodFamilyClientDatagen.generateBlockModels(blockStateModelGenerator, family);
        }

        registerGallifreyPlants(blockStateModelGenerator);
        registerSkaroPlants(blockStateModelGenerator);
        registerMondasPlants(blockStateModelGenerator);

        registerCubeAll(blockStateModelGenerator, DWMBlocks.AZBANTIUM_ORE);
        registerCubeAll(blockStateModelGenerator, DWMBlocks.AZBANTIUM_BLOCK);
        registerCubeAll(blockStateModelGenerator, DWMBlocks.ZEITON_ORE);
        registerCubeAll(blockStateModelGenerator, DWMBlocks.DALEKANIUM_ORE);
        for (Block block : DWMBlocks.DALEKANIUM_ARCHITECTURE) {
            registerCubeAll(blockStateModelGenerator, block);
        }
        registerSteelBlocks(blockStateModelGenerator);

        registerCubeAll(blockStateModelGenerator, DWMBlocks.GALLIFREY_COAL_ORE);
        registerCubeAll(blockStateModelGenerator, DWMBlocks.GALLIFREY_IRON_ORE);
        registerCubeAll(blockStateModelGenerator, DWMBlocks.GALLIFREY_GOLD_ORE);
        registerCubeAll(blockStateModelGenerator, DWMBlocks.GALLIFREY_DIAMOND_ORE);
    }

    @Override
    public void generateItemModels(ItemModelGenerators itemModelGenerator) {
        for (RegisteredWoodFamily family : DWMBlocks.WOOD_FAMILIES) {
            WoodFamilyClientDatagen.generateItemModels(itemModelGenerator, family);
        }

        itemModelGenerator.generateFlatItem(DWMItems.AZBANTIUM, ModelTemplates.FLAT_ITEM);
        itemModelGenerator.generateFlatItem(DWMItems.STEEL_INGOT, ModelTemplates.FLAT_ITEM);
        itemModelGenerator.generateFlatItem(DWMItems.STEEL_SCRAP, ModelTemplates.FLAT_ITEM);
        itemModelGenerator.generateFlatItem(DWMItems.CYBER_COMPONENT, ModelTemplates.FLAT_ITEM);
        itemModelGenerator.generateFlatItem(DWMItems.SILVER_DALEKANIUM_INGOT, ModelTemplates.FLAT_ITEM);
        itemModelGenerator.generateFlatItem(DWMItems.BRONZE_DALEKANIUM_INGOT, ModelTemplates.FLAT_ITEM);
        itemModelGenerator.generateFlatItem(DWMItems.ZEITON_CRYSTALS, ModelTemplates.FLAT_ITEM);
        itemModelGenerator.generateFlatItem(DWMItems.ZEITON_POWDER, ModelTemplates.FLAT_ITEM);
        itemModelGenerator.generateFlatItem(DWMItems.FERRITE_POWDER, ModelTemplates.FLAT_ITEM);
        itemModelGenerator.generateFlatItem(DWMItems.CIRCUIT_STABILISERS, ModelTemplates.FLAT_ITEM);
        itemModelGenerator.generateFlatItem(DWMItems.CIRCUIT_WAYPOINTS, ModelTemplates.FLAT_ITEM);
        itemModelGenerator.generateFlatItem(DWMItems.CIRCUIT_FAST_RETURN, ModelTemplates.FLAT_ITEM);
        itemModelGenerator.generateFlatItem(DWMItems.CIRCUIT_COORDINATE_LOCKS, ModelTemplates.FLAT_ITEM);
        itemModelGenerator.generateFlatItem(DWMItems.CIRCUIT_PLANET_LOCATOR, ModelTemplates.FLAT_ITEM);
        itemModelGenerator.generateFlatItem(DWMItems.CIRCUIT_TELEPATHIC, ModelTemplates.FLAT_ITEM);
        itemModelGenerator.generateFlatItem(DWMItems.CIRCUIT_CLOAK, ModelTemplates.FLAT_ITEM);
        itemModelGenerator.generateFlatItem(DWMItems.CIRCUIT_CHAMELEON, ModelTemplates.FLAT_ITEM);
        itemModelGenerator.generateFlatItem(DWMItems.CIRCUIT_REMOTE_SUMMON, ModelTemplates.FLAT_ITEM);
        itemModelGenerator.generateFlatItem(DWMItems.CIRCUIT_PLAYER_LOCATOR, ModelTemplates.FLAT_ITEM);
        itemModelGenerator.generateFlatItem(DWMItems.STEEL_SWORD, ModelTemplates.FLAT_HANDHELD_ITEM);
        itemModelGenerator.generateFlatItem(DWMItems.STEEL_SHOVEL, ModelTemplates.FLAT_HANDHELD_ITEM);
        itemModelGenerator.generateFlatItem(DWMItems.STEEL_PICKAXE, ModelTemplates.FLAT_HANDHELD_ITEM);
        itemModelGenerator.generateFlatItem(DWMItems.STEEL_AXE, ModelTemplates.FLAT_HANDHELD_ITEM);
        itemModelGenerator.generateFlatItem(DWMItems.STEEL_HOE, ModelTemplates.FLAT_HANDHELD_ITEM);
        itemModelGenerator.generateFlatItem(DWMItems.SILVER_DALEKANIUM_SWORD, ModelTemplates.FLAT_HANDHELD_ITEM);
        itemModelGenerator.generateFlatItem(DWMItems.SILVER_DALEKANIUM_SHOVEL, ModelTemplates.FLAT_HANDHELD_ITEM);
        itemModelGenerator.generateFlatItem(DWMItems.SILVER_DALEKANIUM_PICKAXE, ModelTemplates.FLAT_HANDHELD_ITEM);
        itemModelGenerator.generateFlatItem(DWMItems.SILVER_DALEKANIUM_AXE, ModelTemplates.FLAT_HANDHELD_ITEM);
        itemModelGenerator.generateFlatItem(DWMItems.SILVER_DALEKANIUM_HOE, ModelTemplates.FLAT_HANDHELD_ITEM);
        itemModelGenerator.generateFlatItem(DWMItems.BRONZE_DALEKANIUM_SWORD, ModelTemplates.FLAT_HANDHELD_ITEM);
        itemModelGenerator.generateFlatItem(DWMItems.BRONZE_DALEKANIUM_SHOVEL, ModelTemplates.FLAT_HANDHELD_ITEM);
        itemModelGenerator.generateFlatItem(DWMItems.BRONZE_DALEKANIUM_PICKAXE, ModelTemplates.FLAT_HANDHELD_ITEM);
        itemModelGenerator.generateFlatItem(DWMItems.BRONZE_DALEKANIUM_AXE, ModelTemplates.FLAT_HANDHELD_ITEM);
        itemModelGenerator.generateFlatItem(DWMItems.BRONZE_DALEKANIUM_HOE, ModelTemplates.FLAT_HANDHELD_ITEM);
        itemModelGenerator.generateFlatItem(DWMItems.AZBANTIUM_SWORD, ModelTemplates.FLAT_HANDHELD_ITEM);
        itemModelGenerator.generateFlatItem(DWMItems.AZBANTIUM_SHOVEL, ModelTemplates.FLAT_HANDHELD_ITEM);
        itemModelGenerator.generateFlatItem(DWMItems.AZBANTIUM_PICKAXE, ModelTemplates.FLAT_HANDHELD_ITEM);
        itemModelGenerator.generateFlatItem(DWMItems.AZBANTIUM_AXE, ModelTemplates.FLAT_HANDHELD_ITEM);
        itemModelGenerator.generateFlatItem(DWMItems.AZBANTIUM_HOE, ModelTemplates.FLAT_HANDHELD_ITEM);
        itemModelGenerator.generateFlatItem(DWMItems.AZBANTIUM_HELMET, ModelTemplates.FLAT_ITEM);
        itemModelGenerator.generateFlatItem(DWMItems.AZBANTIUM_CHESTPLATE, ModelTemplates.FLAT_ITEM);
        itemModelGenerator.generateFlatItem(DWMItems.AZBANTIUM_LEGGINGS, ModelTemplates.FLAT_ITEM);
        itemModelGenerator.generateFlatItem(DWMItems.AZBANTIUM_BOOTS, ModelTemplates.FLAT_ITEM);
        itemModelGenerator.generateFlatItem(DWMItems.EVA_SUIT_HELMET, ModelTemplates.FLAT_ITEM);
        itemModelGenerator.generateFlatItem(DWMItems.EVA_SUIT_CHESTPLATE, ModelTemplates.FLAT_ITEM);
        itemModelGenerator.generateFlatItem(DWMItems.EVA_SUIT_LEGGINGS, ModelTemplates.FLAT_ITEM);
        itemModelGenerator.generateFlatItem(DWMItems.EVA_SUIT_BOOTS, ModelTemplates.FLAT_ITEM);
        itemModelGenerator.generateFlatItem(DWMItems.STATTENHEIM_REMOTE, ModelTemplates.FLAT_HANDHELD_ITEM);
        itemModelGenerator.generateFlatItem(DWMItems.SONIC_SETTING_SHATTER, ModelTemplates.FLAT_ITEM);
        itemModelGenerator.generateFlatItem(DWMItems.SONIC_SETTING_PRIME, ModelTemplates.FLAT_ITEM);
        itemModelGenerator.generateFlatItem(DWMItems.SONIC_SETTING_DISRUPT, ModelTemplates.FLAT_ITEM);
        itemModelGenerator.generateFlatItem(DWMItems.SONIC_SETTING_SHEAR, ModelTemplates.FLAT_ITEM);
        itemModelGenerator.generateFlatItem(DWMItems.SONIC_SETTING_SURVEY, ModelTemplates.FLAT_ITEM);
        itemModelGenerator.generateFlatItem(DWMItems.ARTRON_CELL, ModelTemplates.FLAT_ITEM);
        itemModelGenerator.generateFlatItem(DWMItems.ARTRON_CAPACITOR, ModelTemplates.FLAT_ITEM);
        generateSatchel(itemModelGenerator);
        itemModelGenerator.generateFlatItem(DWMItems.BROAKIR_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
        itemModelGenerator.generateFlatItem(DWMItems.FLUTTERWING_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
        itemModelGenerator.generateFlatItem(DWMItems.MEWING_DOG_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
        itemModelGenerator.generateFlatItem(DWMItems.FROSTBACK_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
        itemModelGenerator.generateFlatItem(DWMItems.LANTERNMOTH_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
        itemModelGenerator.generateFlatItem(DWMItems.TIME_LORD_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
        itemModelGenerator.generateFlatItem(DWMItems.THAL_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
        itemModelGenerator.generateFlatItem(DWMItems.MONDASIAN_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
        itemModelGenerator.generateFlatItem(DWMItems.WEEPING_ANGEL_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
        itemModelGenerator.generateFlatItem(DWMItems.DALEK_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
        itemModelGenerator.generateFlatItem(DWMItems.PARADIGM_DALEK_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
        itemModelGenerator.generateFlatItem(DWMItems.DALEK_MUTANT_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
        itemModelGenerator.generateFlatItem(DWMItems.CYBERMONDAN_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
        itemModelGenerator.generateFlatItem(DWMItems.CYBUS_CYBERMAN_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
        itemModelGenerator.generateFlatItem(DWMItems.CYBERMASTER_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
        itemModelGenerator.generateFlatItem(DWMItems.WEAPONS_GRADE_CYBERMAN_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
    }

    private static void registerGallifreyPlants(BlockModelGenerators generator) {
        generator.createPlantWithDefaultItem(
                DWMBlocks.FLOWER_OF_REMEMBRANCE,
                DWMBlocks.POTTED_FLOWER_OF_REMEMBRANCE,
                BlockModelGenerators.PlantType.NOT_TINTED
        );
        generator.createPlantWithDefaultItem(
                DWMBlocks.MOONLIGHT_BLOOM,
                DWMBlocks.POTTED_MOONLIGHT_BLOOM,
                BlockModelGenerators.PlantType.NOT_TINTED
        );
        // Cross block model from block texture; flat item uses textures/item/saccharine_cane.png
        generator.createCrossBlock(DWMBlocks.SACCHARINE_CANE, BlockModelGenerators.PlantType.NOT_TINTED);
        generator.registerSimpleFlatItemModel(DWMBlocks.SACCHARINE_CANE.asItem());
    }

    private static void registerSkaroPlants(BlockModelGenerators generator) {
        for (Block plant : DWMBlocks.SKARO_PLANTS) {
            if (plant == DWMBlocks.GRAVELIGHT_FUNGUS) {
                continue;
            }
            generator.createCrossBlock(plant, BlockModelGenerators.PlantType.NOT_TINTED);
            generator.registerSimpleFlatItemModel(plant.asItem());
        }
        registerGravelightFungus(generator);
        // Eight growth ages share four visual stages (block/ashwheat_stage0..3).
        generator.createCropBlock(
                DWMBlocks.ASHWHEAT,
                com.adamkali.dwm.block.plant.AshwheatBlock.AGE,
                0, 0, 1, 1, 2, 2, 2, 3
        );
    }

    private static void registerMondasPlants(BlockModelGenerators generator) {
        generator.createPlantWithDefaultItem(
                DWMBlocks.RIMEBLOOM,
                DWMBlocks.POTTED_RIMEBLOOM,
                BlockModelGenerators.PlantType.NOT_TINTED
        );
        generator.createCrossBlockWithDefaultItem(DWMBlocks.VENTCAP, BlockModelGenerators.PlantType.NOT_TINTED);
        // Hand-authored flat mat with tufts; random turns hide the repeat.
        Block lichen = DWMBlocks.FROST_LICHEN;
        generator.blockStateOutput.accept(BlockModelGenerators.createSimpleBlock(
                lichen, BlockModelGenerators.createRotatedVariants(
                        BlockModelGenerators.plainModel(ModelLocationUtils.getModelLocation(lichen)))));
        generator.registerSimpleFlatItemModel(lichen);
        generator.createCropBlock(
                DWMBlocks.HEATROOT, com.adamkali.dwm.block.plant.HeatrootBlock.AGE, 0, 1, 2, 3);
    }

    /**
     * Toadstool cluster from the hand-authored {@code block/template_gravelight_fungus} (UV atlas in
     * {@code textures/block/gravelight_fungus.png}); random Y rotation breaks up patches. Item stays flat.
     */
    private static void registerGravelightFungus(BlockModelGenerators generator) {
        Block fungus = DWMBlocks.GRAVELIGHT_FUNGUS;
        Identifier modelId = GRAVELIGHT_FUNGUS_TEMPLATE.create(
                fungus, TextureMapping.defaultTexture(fungus), generator.modelOutput);
        generator.blockStateOutput.accept(BlockModelGenerators.createSimpleBlock(
                fungus, BlockModelGenerators.createRotatedVariants(BlockModelGenerators.plainModel(modelId))));
        generator.registerSimpleFlatItemModel(fungus.asItem());
    }

    private static void registerCubeAll(BlockModelGenerators generator, Block block) {
        generator.createTrivialCube(block);
        generator.registerSimpleItemModel(block, ModelLocationUtils.getModelLocation(block));
    }

    private static void registerCubeFamily(
            BlockModelGenerators generator,
            Block full,
            Block stairs,
            Block slab,
            Block wall
    ) {
        TexturedModel cube = TexturedModel.CUBE.get(full);
        generator.new BlockFamilyProvider(cube.getMapping())
                .fullBlock(full, cube.getTemplate())
                .stairs(stairs)
                .slab(slab)
                .wall(wall);
        generator.registerSimpleItemModel(full, ModelLocationUtils.getModelLocation(full));
    }

    private static void registerCubeSlab(BlockModelGenerators generator, Block full, Block slab) {
        TexturedModel cube = TexturedModel.CUBE.get(full);
        generator.new BlockFamilyProvider(cube.getMapping())
                .fullBlock(full, cube.getTemplate())
                .slab(slab);
        generator.registerSimpleItemModel(full, ModelLocationUtils.getModelLocation(full));
    }

    /** Toyota interior plain blocks: cubes, the floor-plate stairs/slab and the grille (plate sides, insert on top). */
    private static void registerToyotaBlocks(BlockModelGenerators generator) {
        registerCubeAll(generator, DWMBlocks.TOYOTA_WALL_PANEL);
        registerCubeAll(generator, DWMBlocks.TOYOTA_COPPER_TRIM);

        TexturedModel plate = TexturedModel.CUBE.get(DWMBlocks.TOYOTA_FLOOR_PLATE);
        generator.new BlockFamilyProvider(plate.getMapping())
                .fullBlock(DWMBlocks.TOYOTA_FLOOR_PLATE, plate.getTemplate())
                .stairs(DWMBlocks.TOYOTA_FLOOR_PLATE_STAIRS)
                .slab(DWMBlocks.TOYOTA_FLOOR_PLATE_SLAB);
        generator.registerSimpleItemModel(
                DWMBlocks.TOYOTA_FLOOR_PLATE,
                ModelLocationUtils.getModelLocation(DWMBlocks.TOYOTA_FLOOR_PLATE)
        );

        Block grille = DWMBlocks.TOYOTA_FLOOR_GRILLE;
        var plateTexture = TextureMapping.getBlockTexture(DWMBlocks.TOYOTA_FLOOR_PLATE);
        TextureMapping textures = new TextureMapping()
                .put(TextureSlot.TOP, TextureMapping.getBlockTexture(grille))
                .put(TextureSlot.BOTTOM, plateTexture)
                .put(TextureSlot.SIDE, plateTexture)
                .put(TextureSlot.PARTICLE, plateTexture);
        var modelId = ModelTemplates.CUBE_BOTTOM_TOP.create(grille, textures, generator.modelOutput);
        generator.blockStateOutput.accept(BlockModelGenerators.createSimpleBlock(grille, BlockModelGenerators.plainVariant(modelId)));
        generator.registerSimpleItemModel(grille, modelId);
    }

    /** Steel architecture, plus the conversion chamber's hand-authored half and item models. */
    private static void registerSteelBlocks(BlockModelGenerators generator) {
        registerCubeFamily(
                generator,
                DWMBlocks.STEEL_PLATING,
                DWMBlocks.STEEL_PLATING_STAIRS,
                DWMBlocks.STEEL_PLATING_SLAB,
                DWMBlocks.STEEL_PLATING_WALL
        );
        registerCubeAll(generator, DWMBlocks.STEEL_CONTROL_PANEL);
        registerCubeAll(generator, DWMBlocks.STEEL_GRATING);
        for (Block pillar : new Block[]{DWMBlocks.STEEL_PILLAR, DWMBlocks.STEEL_LAMP}) {
            generator.createRotatedPillarWithHorizontalVariant(
                    pillar, TexturedModel.COLUMN_ALT, TexturedModel.COLUMN_HORIZONTAL_ALT);
            generator.registerSimpleItemModel(pillar, ModelLocationUtils.getModelLocation(pillar));
        }
        generator.createDoor(DWMBlocks.STEEL_DOOR);

        Block chamber = DWMBlocks.CONVERSION_CHAMBER;
        generator.blockStateOutput.accept(MultiVariantGenerator.dispatch(chamber)
                .with(PropertyDispatch.initial(ConversionChamberBlock.HALF)
                        .select(DoubleBlockHalf.LOWER, BlockModelGenerators.plainVariant(
                                ModelLocationUtils.getModelLocation(chamber, "_lower")))
                        .select(DoubleBlockHalf.UPPER, BlockModelGenerators.plainVariant(
                                ModelLocationUtils.getModelLocation(chamber, "_upper"))))
                .with(BlockModelGenerators.ROTATION_HORIZONTAL_FACING));
        generator.registerSimpleItemModel(chamber, ModelLocationUtils.getModelLocation(chamber, "_inventory"));
    }

    private static void registerGallifreyGrass(BlockModelGenerators generator) {
        Block grass = DWMBlocks.GALLIFREY_GRASS_BLOCK;
        TextureMapping textures = new TextureMapping()
                .put(TextureSlot.TOP, TextureMapping.getBlockTexture(grass, "_top"))
                .put(TextureSlot.BOTTOM, TextureMapping.getBlockTexture(DWMBlocks.GALLIFREY_DIRT))
                .put(TextureSlot.SIDE, TextureMapping.getBlockTexture(grass, "_side"))
                .put(TextureSlot.PARTICLE, TextureMapping.getBlockTexture(grass, "_side"));
        var modelId = ModelTemplates.CUBE_BOTTOM_TOP.create(grass, textures, generator.modelOutput);
        generator.blockStateOutput.accept(BlockModelGenerators.createSimpleBlock(grass, BlockModelGenerators.plainVariant(modelId)));
        generator.registerSimpleItemModel(grass, modelId);
    }

    private static void registerSandstone(BlockModelGenerators generator, Block sandstone) {
        generator.createTrivialBlock(sandstone, TexturedModel.TOP_BOTTOM_WITH_WALL);
        generator.registerSimpleItemModel(sandstone, ModelLocationUtils.getModelLocation(sandstone));
    }

    private static void registerCutSandstone(BlockModelGenerators generator, Block cutSandstone, Block sandstone) {
        TextureMapping textures = new TextureMapping()
                .put(TextureSlot.SIDE, TextureMapping.getBlockTexture(cutSandstone))
                .put(TextureSlot.END, TextureMapping.getBlockTexture(sandstone, "_top"))
                .put(TextureSlot.PARTICLE, TextureMapping.getBlockTexture(cutSandstone));
        var modelId = ModelTemplates.CUBE_COLUMN.create(cutSandstone, textures, generator.modelOutput);
        generator.blockStateOutput.accept(BlockModelGenerators.createSimpleBlock(cutSandstone, BlockModelGenerators.plainVariant(modelId)));
        generator.registerSimpleItemModel(cutSandstone, modelId);
    }

    private static void registerChiseledSandstone(BlockModelGenerators generator, Block chiseledSandstone, Block sandstone) {
        TextureMapping textures = new TextureMapping()
                .put(TextureSlot.SIDE, TextureMapping.getBlockTexture(chiseledSandstone))
                .put(TextureSlot.END, TextureMapping.getBlockTexture(sandstone, "_top"))
                .put(TextureSlot.PARTICLE, TextureMapping.getBlockTexture(chiseledSandstone));
        var modelId = ModelTemplates.CUBE_COLUMN.create(chiseledSandstone, textures, generator.modelOutput);
        generator.blockStateOutput.accept(BlockModelGenerators.createSimpleBlock(chiseledSandstone, BlockModelGenerators.plainVariant(modelId)));
        generator.registerSimpleItemModel(chiseledSandstone, modelId);
    }

    /**
     * Vanilla red-sandstone parity: sand + sandstone stairs/slab/wall + cut slab + smooth stairs/slab.
     * Smooth reuses {@code orange_sandstone_top} (no dedicated smooth texture).
     */
    private static void registerOrangeSandFamily(BlockModelGenerators generator) {
        registerCubeAll(generator, DWMBlocks.ORANGE_SAND);

        TexturedModel sandstone = TexturedModel.TOP_BOTTOM_WITH_WALL.get(DWMBlocks.ORANGE_SANDSTONE);
        generator.new BlockFamilyProvider(sandstone.getMapping())
                .fullBlock(DWMBlocks.ORANGE_SANDSTONE, sandstone.getTemplate())
                .stairs(DWMBlocks.ORANGE_SANDSTONE_STAIRS)
                .slab(DWMBlocks.ORANGE_SANDSTONE_SLAB)
                .wall(DWMBlocks.ORANGE_SANDSTONE_WALL);
        generator.registerSimpleItemModel(
                DWMBlocks.ORANGE_SANDSTONE,
                ModelLocationUtils.getModelLocation(DWMBlocks.ORANGE_SANDSTONE)
        );

        TexturedModel cut = TexturedModel.COLUMN.get(DWMBlocks.ORANGE_SANDSTONE)
                .updateTextures(m -> m.put(
                        TextureSlot.SIDE,
                        TextureMapping.getBlockTexture(DWMBlocks.CUT_ORANGE_SANDSTONE)
                ));
        generator.new BlockFamilyProvider(cut.getMapping())
                .fullBlock(DWMBlocks.CUT_ORANGE_SANDSTONE, cut.getTemplate())
                .slab(DWMBlocks.CUT_ORANGE_SANDSTONE_SLAB);
        generator.registerSimpleItemModel(
                DWMBlocks.CUT_ORANGE_SANDSTONE,
                ModelLocationUtils.getModelLocation(DWMBlocks.CUT_ORANGE_SANDSTONE)
        );

        registerChiseledSandstone(
                generator,
                DWMBlocks.CHISELED_ORANGE_SANDSTONE,
                DWMBlocks.ORANGE_SANDSTONE
        );

        TexturedModel smooth = TexturedModel.createAllSame(
                TextureMapping.getBlockTexture(DWMBlocks.ORANGE_SANDSTONE, "_top")
        );
        generator.new BlockFamilyProvider(smooth.getMapping())
                .fullBlock(DWMBlocks.SMOOTH_ORANGE_SANDSTONE, smooth.getTemplate())
                .stairs(DWMBlocks.SMOOTH_ORANGE_SANDSTONE_STAIRS)
                .slab(DWMBlocks.SMOOTH_ORANGE_SANDSTONE_SLAB);
        generator.registerSimpleItemModel(
                DWMBlocks.SMOOTH_ORANGE_SANDSTONE,
                ModelLocationUtils.getModelLocation(DWMBlocks.SMOOTH_ORANGE_SANDSTONE)
        );
    }

    /** Swaps to the open bag while the satchel's screen is open. */
    private static void generateSatchel(ItemModelGenerators generator) {
        generator.itemModelOutput.accept(DWMItems.SATCHEL, ItemModelUtils.conditional(
                new HasComponent(DWMDataComponents.SATCHEL_OPEN, false),
                ItemModelUtils.plainModel(
                        generator.createFlatItemModel(DWMItems.SATCHEL, "_open", ModelTemplates.FLAT_ITEM)),
                ItemModelUtils.plainModel(
                        generator.createFlatItemModel(DWMItems.SATCHEL, ModelTemplates.FLAT_ITEM))
        ));
    }

    /** Petrified log/wood pillars + planks stairs/slab/wall (stone-like builder set). */
    private static void registerPetrifiedFamily(BlockModelGenerators generator) {
        generator.woodProvider(DWMBlocks.PETRIFIED_LOG)
                .log(DWMBlocks.PETRIFIED_LOG)
                .wood(DWMBlocks.PETRIFIED_WOOD);
        generator.woodProvider(DWMBlocks.STRIPPED_PETRIFIED_LOG)
                .log(DWMBlocks.STRIPPED_PETRIFIED_LOG)
                .wood(DWMBlocks.STRIPPED_PETRIFIED_WOOD);
        registerCubeFamily(
                generator,
                DWMBlocks.PETRIFIED_PLANKS,
                DWMBlocks.PETRIFIED_STAIRS,
                DWMBlocks.PETRIFIED_SLAB,
                DWMBlocks.PETRIFIED_WALL
        );
    }
}
