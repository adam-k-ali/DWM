package com.adamkali.dwm.datagen;

import com.adamkali.dwm.DWMReference;
import com.adamkali.dwm.block.DWMBlocks;
import com.adamkali.dwm.block.wood.RegisteredWoodFamily;
import com.adamkali.dwm.item.DWMDataComponents;
import com.adamkali.dwm.item.DWMItemTags;
import com.adamkali.dwm.item.DWMItems;
import com.adamkali.dwm.item.SonicState;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricRecipeProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.TransmuteRecipeBuilder;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CookingBookCategory;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.advancements.Advancement;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.world.item.crafting.Recipe;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class DWMRecipeProvider extends FabricRecipeProvider {
    public DWMRecipeProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registriesFuture) {
        super(output, registriesFuture);
    }

    @Override
    protected RecipeProvider createRecipeProvider(
            HolderLookup.Provider registryLookup,
            BootstrapContext<Recipe<?>> recipes,
            BootstrapContext<Advancement> advancements
    ) {
        return new RecipeProvider(recipes, advancements) {
            @Override
            public void buildRecipes() {
                twoByTwoPacker(RecipeCategory.BUILDING_BLOCKS, DWMBlocks.GALLIFREY_STONE_BRICKS, DWMBlocks.GALLIFREY_STONE);
                twoByTwoPacker(RecipeCategory.BUILDING_BLOCKS, DWMBlocks.GALLIFREY_SANDSTONE, DWMBlocks.GALLIFREY_SAND);
                twoByTwoPacker(RecipeCategory.BUILDING_BLOCKS, DWMBlocks.GALLIFREY_CUT_SANDSTONE, DWMBlocks.GALLIFREY_SANDSTONE);

                shaped(RecipeCategory.BUILDING_BLOCKS, DWMBlocks.CHISELED_GALLIFREY_STONE_BRICKS)
                        .define('#', DWMBlocks.GALLIFREY_STONE_BRICKS)
                        .pattern("#")
                        .pattern("#")
                        .unlockedBy(getHasName(DWMBlocks.GALLIFREY_STONE_BRICKS), has(DWMBlocks.GALLIFREY_STONE_BRICKS))
                        .save(output);

                shaped(RecipeCategory.BUILDING_BLOCKS, DWMBlocks.GALLIFREY_CHISELED_SANDSTONE)
                        .define('#', DWMBlocks.GALLIFREY_SANDSTONE)
                        .pattern("#")
                        .pattern("#")
                        .unlockedBy(getHasName(DWMBlocks.GALLIFREY_SANDSTONE), has(DWMBlocks.GALLIFREY_SANDSTONE))
                        .save(output);

                shapeless(RecipeCategory.BUILDING_BLOCKS, DWMBlocks.MOSSY_GALLIFREY_STONE_BRICKS)
                        .requires(DWMBlocks.GALLIFREY_STONE_BRICKS)
                        .requires(Items.VINE)
                        .unlockedBy(getHasName(DWMBlocks.GALLIFREY_STONE_BRICKS), has(DWMBlocks.GALLIFREY_STONE_BRICKS))
                        .save(output);

                shapeless(RecipeCategory.BUILDING_BLOCKS, DWMBlocks.GALLIFREY_MOSSY_COBBLESTONE)
                        .requires(DWMBlocks.GALLIFREY_COBBLESTONE)
                        .requires(Items.VINE)
                        .unlockedBy(getHasName(DWMBlocks.GALLIFREY_COBBLESTONE), has(DWMBlocks.GALLIFREY_COBBLESTONE))
                        .save(output);

                shapeless(RecipeCategory.BUILDING_BLOCKS, DWMBlocks.GALLIFREY_COARSE_DIRT, 4)
                        .requires(DWMBlocks.GALLIFREY_DIRT)
                        .requires(DWMBlocks.GALLIFREY_DIRT)
                        .requires(Items.GRAVEL)
                        .requires(Items.GRAVEL)
                        .unlockedBy(getHasName(DWMBlocks.GALLIFREY_DIRT), has(DWMBlocks.GALLIFREY_DIRT))
                        .save(output);

                oreSmelting(
                        List.of(DWMBlocks.GALLIFREY_COBBLESTONE),
                        RecipeCategory.BUILDING_BLOCKS,
                        CookingBookCategory.BLOCKS,
                        DWMBlocks.GALLIFREY_STONE,
                        0.1F,
                        200,
                        "gallifrey_stone"
                );
                oreSmelting(
                        List.of(DWMBlocks.GALLIFREY_STONE),
                        RecipeCategory.BUILDING_BLOCKS,
                        CookingBookCategory.BLOCKS,
                        DWMBlocks.GALLIFREY_SMOOTH_STONE,
                        0.1F,
                        200,
                        "gallifrey_smooth_stone"
                );
                oreSmelting(
                        List.of(DWMBlocks.GALLIFREY_STONE_BRICKS),
                        RecipeCategory.BUILDING_BLOCKS,
                        CookingBookCategory.BLOCKS,
                        DWMBlocks.CRACKED_GALLIFREY_STONE_BRICKS,
                        0.1F,
                        200,
                        "cracked_gallifrey_stone_bricks"
                );

                stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, DWMBlocks.CITADEL_PANEL, DWMBlocks.CITADEL_WALL);
                stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, DWMBlocks.CITADEL_TILE, DWMBlocks.CITADEL_WALL);
                stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, DWMBlocks.CITADEL_WALL, DWMBlocks.CITADEL_PANEL);
                stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, DWMBlocks.CITADEL_TILE, DWMBlocks.CITADEL_PANEL);
                stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, DWMBlocks.CITADEL_WALL, DWMBlocks.CITADEL_TILE);
                stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, DWMBlocks.CITADEL_PANEL, DWMBlocks.CITADEL_TILE);

                shaped(RecipeCategory.BUILDING_BLOCKS, DWMBlocks.CITADEL_GLASS, 8)
                        .define('#', DWMBlocks.CITADEL_WALL)
                        .define('G', Items.GLASS)
                        .pattern("###")
                        .pattern("#G#")
                        .pattern("###")
                        .unlockedBy(getHasName(DWMBlocks.CITADEL_WALL), has(DWMBlocks.CITADEL_WALL))
                        .save(output);

                for (RegisteredWoodFamily family : DWMBlocks.WOOD_FAMILIES) {
                    WoodFamilyDatagen.generateRecipes(this, output, family);
                }

                generateGallifreyStoneShapeRecipes();
                generateOrangeSandRecipes();
                generatePetrifiedRecipes();
                generateAzbantiumRecipes();
                generateEvaSuitRecipes();
                generateSteelRecipes();
                generateSteelBlockRecipes();
                generateDalekaniumRecipes();
                generateZeitonRecipes();
                generateCircuitRecipes();
                generateGallifreyVanillaOreRecipes();
                generateInteriorDecorRecipes();
                generateTardisKeyRecipe();
                generateStattenheimRemoteRecipe();
                generateLaserGunRecipe();
                generateSonicRecipes();
            }

            private void generateGallifreyStoneShapeRecipes() {
                stoneShapes(
                        DWMBlocks.GALLIFREY_COBBLESTONE,
                        DWMBlocks.GALLIFREY_COBBLESTONE_STAIRS,
                        DWMBlocks.GALLIFREY_COBBLESTONE_SLAB,
                        DWMBlocks.GALLIFREY_COBBLESTONE_WALL
                );
                stoneShapes(
                        DWMBlocks.GALLIFREY_MOSSY_COBBLESTONE,
                        DWMBlocks.GALLIFREY_MOSSY_COBBLESTONE_STAIRS,
                        DWMBlocks.GALLIFREY_MOSSY_COBBLESTONE_SLAB,
                        DWMBlocks.GALLIFREY_MOSSY_COBBLESTONE_WALL
                );
                stoneShapes(
                        DWMBlocks.GALLIFREY_STONE_BRICKS,
                        DWMBlocks.GALLIFREY_STONE_BRICK_STAIRS,
                        DWMBlocks.GALLIFREY_STONE_BRICK_SLAB,
                        DWMBlocks.GALLIFREY_STONE_BRICK_WALL
                );
                stoneShapes(
                        DWMBlocks.MOSSY_GALLIFREY_STONE_BRICKS,
                        DWMBlocks.MOSSY_GALLIFREY_STONE_BRICK_STAIRS,
                        DWMBlocks.MOSSY_GALLIFREY_STONE_BRICK_SLAB,
                        DWMBlocks.MOSSY_GALLIFREY_STONE_BRICK_WALL
                );
                slab(RecipeCategory.BUILDING_BLOCKS, DWMBlocks.GALLIFREY_SMOOTH_STONE_SLAB, DWMBlocks.GALLIFREY_SMOOTH_STONE);
                stonecutterResultFromBase(
                        RecipeCategory.BUILDING_BLOCKS,
                        DWMBlocks.GALLIFREY_SMOOTH_STONE_SLAB,
                        DWMBlocks.GALLIFREY_SMOOTH_STONE,
                        2
                );
            }

            private void stoneShapes(
                    net.minecraft.world.level.block.Block full,
                    net.minecraft.world.level.block.Block stairs,
                    net.minecraft.world.level.block.Block slab,
                    net.minecraft.world.level.block.Block wall
            ) {
                stairBuilder(stairs, Ingredient.of(full))
                        .unlockedBy(getHasName(full), has(full))
                        .save(output);
                slab(RecipeCategory.BUILDING_BLOCKS, slab, full);
                wall(RecipeCategory.DECORATIONS, wall, full);
                stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, slab, full, 2);
                stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, stairs, full);
                stonecutterResultFromBase(RecipeCategory.DECORATIONS, wall, full);
            }

            private void generateSonicRecipes() {
                ItemStackTemplate openOnlySonic = new ItemStackTemplate(
                        DWMItems.SONIC_THIRD_DOCTOR,
                        DataComponentPatch.builder()
                                .set(DWMDataComponents.SONIC_STATE, SonicState.craftedOpenOnly())
                                .build()
                );
                shapeless(RecipeCategory.MISC, Items.DYE.lightBlue())
                        .requires(DWMBlocks.RIMEBLOOM)
                        .group("light_blue_dye")
                        .unlockedBy(getHasName(DWMBlocks.RIMEBLOOM), has(DWMBlocks.RIMEBLOOM))
                        .save(output, "dwm:light_blue_dye_from_rimebloom");

                shapeless(RecipeCategory.TOOLS, openOnlySonic)
                        .requires(Items.IRON_INGOT)
                        .requires(Items.REDSTONE_TORCH)
                        .requires(Items.GLASS_PANE)
                        .unlockedBy(getHasName(Items.IRON_INGOT), has(Items.IRON_INGOT))
                        .save(output);

                shapeless(RecipeCategory.MISC, DWMItems.SONIC_SETTING_SHATTER)
                        .requires(Items.REDSTONE)
                        .requires(Items.GLASS_PANE)
                        .unlockedBy(getHasName(Items.REDSTONE), has(Items.REDSTONE))
                        .save(output);
                shapeless(RecipeCategory.MISC, DWMItems.SONIC_SETTING_PRIME)
                        .requires(Items.REDSTONE)
                        .requires(Items.GUNPOWDER)
                        .unlockedBy(getHasName(Items.REDSTONE), has(Items.REDSTONE))
                        .save(output);
                shapeless(RecipeCategory.MISC, DWMItems.SONIC_SETTING_DISRUPT)
                        .requires(Items.REDSTONE)
                        .requires(Items.SLIME_BALL)
                        .unlockedBy(getHasName(Items.REDSTONE), has(Items.REDSTONE))
                        .save(output);
                shapeless(RecipeCategory.MISC, DWMItems.SONIC_SETTING_SHEAR)
                        .requires(Items.REDSTONE)
                        .requires(Items.IRON_NUGGET)
                        .unlockedBy(getHasName(Items.REDSTONE), has(Items.REDSTONE))
                        .save(output);

                sonicCasing(DWMItems.SONIC_SECOND_DOCTOR, Items.STAINED_GLASS_PANE.lightBlue(), "sonic_second_doctor_casing");
                sonicCasing(DWMItems.SONIC_THIRD_DOCTOR, Items.GLASS_PANE, "sonic_third_doctor_casing");
                sonicCasing(DWMItems.SONIC_FOURTH_DOCTOR, Items.STAINED_GLASS_PANE.gray(), "sonic_fourth_doctor_casing");
                sonicCasing(DWMItems.SONIC_FIFTH_DOCTOR, Items.STAINED_GLASS_PANE.red(), "sonic_fifth_doctor_casing");
            }

            private void sonicCasing(Item result, Item pane, String recipeName) {
                TransmuteRecipeBuilder.transmute(
                                RecipeCategory.TOOLS,
                                tag(DWMItemTags.SONIC_SCREWDRIVERS),
                                Ingredient.of(pane),
                                result
                        )
                        .group("sonic_casing")
                        .unlockedBy(getHasName(pane), has(pane))
                        .save(output, DWMReference.MOD_ID + ":" + recipeName);
            }

            private void generateTardisKeyRecipe() {
                shaped(RecipeCategory.TOOLS, DWMItems.TARDIS_KEY)
                        .define('G', Items.GOLD_NUGGET)
                        .define('I', Items.IRON_INGOT)
                        .pattern("GG")
                        .pattern("G ")
                        .pattern("I ")
                        .unlockedBy(getHasName(Items.GOLD_NUGGET), has(Items.GOLD_NUGGET))
                        .save(output);
            }

            private void generateLaserGunRecipe() {
                shaped(RecipeCategory.COMBAT, DWMItems.LASER_GUN)
                        .define('S', DWMItems.STEEL_INGOT)
                        .define('R', Items.REDSTONE)
                        .define('D', Items.DIAMOND)
                        .define('L', Items.LEVER)
                        .pattern("SSD")
                        .pattern("SRS")
                        .pattern(" L ")
                        .unlockedBy(getHasName(DWMItems.STEEL_INGOT), has(DWMItems.STEEL_INGOT))
                        .save(output);
            }

            private void generateStattenheimRemoteRecipe() {
                shaped(RecipeCategory.TOOLS, DWMItems.STATTENHEIM_REMOTE)
                        .define('G', Items.GOLD_INGOT)
                        .define('I', Items.IRON_INGOT)
                        .define('R', Items.REDSTONE)
                        .define('E', Items.ENDER_PEARL)
                        .pattern(" G ")
                        .pattern("IRI")
                        .pattern(" E ")
                        .unlockedBy(getHasName(Items.ENDER_PEARL), has(Items.ENDER_PEARL))
                        .save(output);
            }

            private void generateGallifreyVanillaOreRecipes() {
                oreSmelting(
                        List.of(DWMBlocks.GALLIFREY_COAL_ORE),
                        RecipeCategory.MISC,
                        CookingBookCategory.MISC,
                        Items.COAL,
                        0.1F,
                        200,
                        "coal"
                );
                oreBlasting(
                        List.of(DWMBlocks.GALLIFREY_COAL_ORE),
                        RecipeCategory.MISC,
                        CookingBookCategory.MISC,
                        Items.COAL,
                        0.1F,
                        100,
                        "coal"
                );

                oreSmelting(
                        List.of(DWMBlocks.GALLIFREY_IRON_ORE),
                        RecipeCategory.MISC,
                        CookingBookCategory.MISC,
                        Items.IRON_INGOT,
                        0.7F,
                        200,
                        "iron_ingot"
                );
                oreBlasting(
                        List.of(DWMBlocks.GALLIFREY_IRON_ORE),
                        RecipeCategory.MISC,
                        CookingBookCategory.MISC,
                        Items.IRON_INGOT,
                        0.7F,
                        100,
                        "iron_ingot"
                );

                oreSmelting(
                        List.of(DWMBlocks.GALLIFREY_GOLD_ORE),
                        RecipeCategory.MISC,
                        CookingBookCategory.MISC,
                        Items.GOLD_INGOT,
                        1.0F,
                        200,
                        "gold_ingot"
                );
                oreBlasting(
                        List.of(DWMBlocks.GALLIFREY_GOLD_ORE),
                        RecipeCategory.MISC,
                        CookingBookCategory.MISC,
                        Items.GOLD_INGOT,
                        1.0F,
                        100,
                        "gold_ingot"
                );

                oreSmelting(
                        List.of(DWMBlocks.GALLIFREY_DIAMOND_ORE),
                        RecipeCategory.MISC,
                        CookingBookCategory.MISC,
                        Items.DIAMOND,
                        1.0F,
                        200,
                        "diamond"
                );
                oreBlasting(
                        List.of(DWMBlocks.GALLIFREY_DIAMOND_ORE),
                        RecipeCategory.MISC,
                        CookingBookCategory.MISC,
                        Items.DIAMOND,
                        1.0F,
                        100,
                        "diamond"
                );
            }

            private void generateAzbantiumRecipes() {
                shaped(RecipeCategory.BUILDING_BLOCKS, DWMBlocks.AZBANTIUM_BLOCK)
                        .define('#', DWMItems.AZBANTIUM)
                        .pattern("###")
                        .pattern("###")
                        .pattern("###")
                        .unlockedBy(getHasName(DWMItems.AZBANTIUM), has(DWMItems.AZBANTIUM))
                        .save(output);

                shapeless(RecipeCategory.MISC, DWMItems.AZBANTIUM, 9)
                        .requires(DWMBlocks.AZBANTIUM_BLOCK)
                        .unlockedBy(getHasName(DWMBlocks.AZBANTIUM_BLOCK), has(DWMBlocks.AZBANTIUM_BLOCK))
                        .save(output);

                oreSmelting(
                        List.of(DWMBlocks.AZBANTIUM_ORE),
                        RecipeCategory.MISC,
                        CookingBookCategory.MISC,
                        DWMItems.AZBANTIUM,
                        1.0F,
                        200,
                        "azbantium"
                );
                oreBlasting(
                        List.of(DWMBlocks.AZBANTIUM_ORE),
                        RecipeCategory.MISC,
                        CookingBookCategory.MISC,
                        DWMItems.AZBANTIUM,
                        1.0F,
                        100,
                        "azbantium"
                );

                shaped(RecipeCategory.COMBAT, DWMItems.AZBANTIUM_SWORD)
                        .define('#', DWMItems.AZBANTIUM)
                        .define('S', Items.STICK)
                        .pattern("#")
                        .pattern("#")
                        .pattern("S")
                        .unlockedBy(getHasName(DWMItems.AZBANTIUM), has(DWMItems.AZBANTIUM))
                        .save(output);
                shaped(RecipeCategory.TOOLS, DWMItems.AZBANTIUM_SHOVEL)
                        .define('#', DWMItems.AZBANTIUM)
                        .define('S', Items.STICK)
                        .pattern("#")
                        .pattern("S")
                        .pattern("S")
                        .unlockedBy(getHasName(DWMItems.AZBANTIUM), has(DWMItems.AZBANTIUM))
                        .save(output);
                shaped(RecipeCategory.TOOLS, DWMItems.AZBANTIUM_PICKAXE)
                        .define('#', DWMItems.AZBANTIUM)
                        .define('S', Items.STICK)
                        .pattern("###")
                        .pattern(" S ")
                        .pattern(" S ")
                        .unlockedBy(getHasName(DWMItems.AZBANTIUM), has(DWMItems.AZBANTIUM))
                        .save(output);
                shaped(RecipeCategory.TOOLS, DWMItems.AZBANTIUM_AXE)
                        .define('#', DWMItems.AZBANTIUM)
                        .define('S', Items.STICK)
                        .pattern("##")
                        .pattern("#S")
                        .pattern(" S")
                        .unlockedBy(getHasName(DWMItems.AZBANTIUM), has(DWMItems.AZBANTIUM))
                        .save(output);
                shaped(RecipeCategory.TOOLS, DWMItems.AZBANTIUM_HOE)
                        .define('#', DWMItems.AZBANTIUM)
                        .define('S', Items.STICK)
                        .pattern("##")
                        .pattern(" S")
                        .pattern(" S")
                        .unlockedBy(getHasName(DWMItems.AZBANTIUM), has(DWMItems.AZBANTIUM))
                        .save(output);

                shaped(RecipeCategory.COMBAT, DWMItems.AZBANTIUM_HELMET)
                        .define('#', DWMItems.AZBANTIUM)
                        .pattern("###")
                        .pattern("# #")
                        .unlockedBy(getHasName(DWMItems.AZBANTIUM), has(DWMItems.AZBANTIUM))
                        .save(output);
                shaped(RecipeCategory.COMBAT, DWMItems.AZBANTIUM_CHESTPLATE)
                        .define('#', DWMItems.AZBANTIUM)
                        .pattern("# #")
                        .pattern("###")
                        .pattern("###")
                        .unlockedBy(getHasName(DWMItems.AZBANTIUM), has(DWMItems.AZBANTIUM))
                        .save(output);
                shaped(RecipeCategory.COMBAT, DWMItems.AZBANTIUM_LEGGINGS)
                        .define('#', DWMItems.AZBANTIUM)
                        .pattern("###")
                        .pattern("# #")
                        .pattern("# #")
                        .unlockedBy(getHasName(DWMItems.AZBANTIUM), has(DWMItems.AZBANTIUM))
                        .save(output);
                shaped(RecipeCategory.COMBAT, DWMItems.AZBANTIUM_BOOTS)
                        .define('#', DWMItems.AZBANTIUM)
                        .pattern("# #")
                        .pattern("# #")
                        .unlockedBy(getHasName(DWMItems.AZBANTIUM), has(DWMItems.AZBANTIUM))
                        .save(output);
            }

            private void generateEvaSuitRecipes() {
                shaped(RecipeCategory.COMBAT, DWMItems.EVA_SUIT_HELMET)
                        .define('Y', Items.WOOL.yellow())
                        .define('G', Items.GLASS)
                        .pattern("YYY")
                        .pattern("YGY")
                        .unlockedBy(getHasName(Items.WOOL.yellow()), has(Items.WOOL.yellow()))
                        .save(output);
                shaped(RecipeCategory.COMBAT, DWMItems.EVA_SUIT_CHESTPLATE)
                        .define('Y', Items.WOOL.yellow())
                        .pattern("Y Y")
                        .pattern("YYY")
                        .pattern("YYY")
                        .unlockedBy(getHasName(Items.WOOL.yellow()), has(Items.WOOL.yellow()))
                        .save(output);
                shaped(RecipeCategory.COMBAT, DWMItems.EVA_SUIT_LEGGINGS)
                        .define('Y', Items.WOOL.yellow())
                        .pattern("YYY")
                        .pattern("Y Y")
                        .pattern("Y Y")
                        .unlockedBy(getHasName(Items.WOOL.yellow()), has(Items.WOOL.yellow()))
                        .save(output);
                shaped(RecipeCategory.COMBAT, DWMItems.EVA_SUIT_BOOTS)
                        .define('Y', Items.WOOL.yellow())
                        .pattern("Y Y")
                        .pattern("Y Y")
                        .unlockedBy(getHasName(Items.WOOL.yellow()), has(Items.WOOL.yellow()))
                        .save(output);
                shaped(RecipeCategory.TOOLS, DWMItems.RADIATION_METER)
                        .define('I', Items.IRON_INGOT)
                        .define('G', Items.GLASS)
                        .define('R', Items.REDSTONE)
                        .pattern(" I ")
                        .pattern("GRG")
                        .pattern(" I ")
                        .unlockedBy(getHasName(Items.REDSTONE), has(Items.REDSTONE))
                        .save(output);
            }

            private void generateSteelRecipes() {
                shapeless(RecipeCategory.MISC, DWMItems.STEEL_INGOT)
                        .requires(Items.IRON_INGOT)
                        .requires(Items.COAL)
                        .unlockedBy(getHasName(Items.IRON_INGOT), has(Items.IRON_INGOT))
                        .save(output);

                shaped(RecipeCategory.COMBAT, DWMItems.STEEL_SWORD)
                        .define('#', DWMItems.STEEL_INGOT)
                        .define('S', Items.STICK)
                        .pattern("#")
                        .pattern("#")
                        .pattern("S")
                        .unlockedBy(getHasName(DWMItems.STEEL_INGOT), has(DWMItems.STEEL_INGOT))
                        .save(output);
                shaped(RecipeCategory.TOOLS, DWMItems.STEEL_SHOVEL)
                        .define('#', DWMItems.STEEL_INGOT)
                        .define('S', Items.STICK)
                        .pattern("#")
                        .pattern("S")
                        .pattern("S")
                        .unlockedBy(getHasName(DWMItems.STEEL_INGOT), has(DWMItems.STEEL_INGOT))
                        .save(output);
                shaped(RecipeCategory.TOOLS, DWMItems.STEEL_PICKAXE)
                        .define('#', DWMItems.STEEL_INGOT)
                        .define('S', Items.STICK)
                        .pattern("###")
                        .pattern(" S ")
                        .pattern(" S ")
                        .unlockedBy(getHasName(DWMItems.STEEL_INGOT), has(DWMItems.STEEL_INGOT))
                        .save(output);
                shaped(RecipeCategory.TOOLS, DWMItems.STEEL_AXE)
                        .define('#', DWMItems.STEEL_INGOT)
                        .define('S', Items.STICK)
                        .pattern("##")
                        .pattern("#S")
                        .pattern(" S")
                        .unlockedBy(getHasName(DWMItems.STEEL_INGOT), has(DWMItems.STEEL_INGOT))
                        .save(output);
                shaped(RecipeCategory.TOOLS, DWMItems.STEEL_HOE)
                        .define('#', DWMItems.STEEL_INGOT)
                        .define('S', Items.STICK)
                        .pattern("##")
                        .pattern(" S")
                        .pattern(" S")
                        .unlockedBy(getHasName(DWMItems.STEEL_INGOT), has(DWMItems.STEEL_INGOT))
                        .save(output);
            }

            private void generateSteelBlockRecipes() {
                var plating = DWMBlocks.STEEL_PLATING;

                shaped(RecipeCategory.MISC, DWMItems.STEEL_INGOT)
                        .define('#', DWMItems.STEEL_SCRAP)
                        .pattern("##")
                        .pattern("##")
                        .unlockedBy(getHasName(DWMItems.STEEL_SCRAP), has(DWMItems.STEEL_SCRAP))
                        .save(output, DWMReference.MOD_ID + ":steel_ingot_from_steel_scrap");
                shaped(RecipeCategory.BUILDING_BLOCKS, plating, 8)
                        .define('#', DWMItems.STEEL_INGOT)
                        .pattern("##")
                        .pattern("##")
                        .unlockedBy(getHasName(DWMItems.STEEL_INGOT), has(DWMItems.STEEL_INGOT))
                        .save(output);
                stoneShapes(
                        plating,
                        DWMBlocks.STEEL_PLATING_STAIRS,
                        DWMBlocks.STEEL_PLATING_SLAB,
                        DWMBlocks.STEEL_PLATING_WALL
                );
                shaped(RecipeCategory.BUILDING_BLOCKS, DWMBlocks.STEEL_CONTROL_PANEL, 8)
                        .define('#', plating)
                        .define('R', Items.REDSTONE)
                        .pattern("###")
                        .pattern("#R#")
                        .pattern("###")
                        .unlockedBy(getHasName(plating), has(plating))
                        .save(output);
                shaped(RecipeCategory.BUILDING_BLOCKS, DWMBlocks.STEEL_GRATING, 4)
                        .define('#', plating)
                        .pattern(" # ")
                        .pattern("# #")
                        .pattern(" # ")
                        .unlockedBy(getHasName(plating), has(plating))
                        .save(output);
                stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, DWMBlocks.STEEL_GRATING, plating);
                shaped(RecipeCategory.BUILDING_BLOCKS, DWMBlocks.STEEL_PILLAR, 2)
                        .define('#', plating)
                        .pattern("#")
                        .pattern("#")
                        .unlockedBy(getHasName(plating), has(plating))
                        .save(output);
                stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, DWMBlocks.STEEL_PILLAR, plating);
                doorBuilder(DWMBlocks.STEEL_DOOR, Ingredient.of(DWMItems.STEEL_INGOT))
                        .unlockedBy(getHasName(DWMItems.STEEL_INGOT), has(DWMItems.STEEL_INGOT))
                        .save(output);
                shaped(RecipeCategory.BUILDING_BLOCKS, DWMBlocks.STEEL_LAMP, 4)
                        .define('#', plating)
                        .define('G', Items.GLASS)
                        .define('C', DWMItems.CYBER_COMPONENT)
                        .pattern("#G#")
                        .pattern("GCG")
                        .pattern("#G#")
                        .unlockedBy(getHasName(DWMItems.CYBER_COMPONENT), has(DWMItems.CYBER_COMPONENT))
                        .save(output);
                shaped(RecipeCategory.DECORATIONS, DWMBlocks.CONVERSION_CHAMBER)
                        .define('I', DWMItems.STEEL_INGOT)
                        .define('C', DWMItems.CYBER_COMPONENT)
                        .define('L', DWMBlocks.STEEL_LAMP)
                        .define('G', Items.GLASS)
                        .define('P', DWMBlocks.STEEL_CONTROL_PANEL)
                        .pattern("ICI")
                        .pattern("LGL")
                        .pattern("IPI")
                        .unlockedBy(getHasName(DWMItems.CYBER_COMPONENT), has(DWMItems.CYBER_COMPONENT))
                        .save(output);
            }

            private void generateDalekaniumRecipes() {
                oreSmelting(
                        List.of(DWMBlocks.DALEKANIUM_ORE),
                        RecipeCategory.MISC,
                        CookingBookCategory.MISC,
                        DWMItems.SILVER_DALEKANIUM_INGOT,
                        0.7F,
                        200,
                        "silver_dalekanium"
                );
                oreBlasting(
                        List.of(DWMBlocks.DALEKANIUM_ORE),
                        RecipeCategory.MISC,
                        CookingBookCategory.MISC,
                        DWMItems.SILVER_DALEKANIUM_INGOT,
                        0.7F,
                        100,
                        "silver_dalekanium"
                );

                shapeless(RecipeCategory.MISC, DWMItems.BRONZE_DALEKANIUM_INGOT)
                        .requires(DWMItems.SILVER_DALEKANIUM_INGOT)
                        .requires(Items.COPPER_INGOT)
                        .unlockedBy(getHasName(DWMItems.SILVER_DALEKANIUM_INGOT), has(DWMItems.SILVER_DALEKANIUM_INGOT))
                        .save(output);

                generateDalekaniumToolRecipes(
                        DWMItems.SILVER_DALEKANIUM_INGOT,
                        DWMItems.SILVER_DALEKANIUM_SWORD,
                        DWMItems.SILVER_DALEKANIUM_SHOVEL,
                        DWMItems.SILVER_DALEKANIUM_PICKAXE,
                        DWMItems.SILVER_DALEKANIUM_AXE,
                        DWMItems.SILVER_DALEKANIUM_HOE
                );
                generateDalekaniumToolRecipes(
                        DWMItems.BRONZE_DALEKANIUM_INGOT,
                        DWMItems.BRONZE_DALEKANIUM_SWORD,
                        DWMItems.BRONZE_DALEKANIUM_SHOVEL,
                        DWMItems.BRONZE_DALEKANIUM_PICKAXE,
                        DWMItems.BRONZE_DALEKANIUM_AXE,
                        DWMItems.BRONZE_DALEKANIUM_HOE
                );

                generateDalekaniumPanelRecipes(
                        DWMItems.SILVER_DALEKANIUM_INGOT,
                        DWMBlocks.SILVER_DALEKANIUM_PANEL,
                        DWMBlocks.SILVER_DALEKANIUM_RIVETED_WALL
                );
                generateDalekaniumPanelRecipes(
                        DWMItems.BRONZE_DALEKANIUM_INGOT,
                        DWMBlocks.BRONZE_DALEKANIUM_PANEL,
                        DWMBlocks.BRONZE_DALEKANIUM_RIVETED_WALL
                );
            }

            private void generateDalekaniumToolRecipes(
                    Item ingot,
                    Item sword,
                    Item shovel,
                    Item pickaxe,
                    Item axe,
                    Item hoe
            ) {
                shaped(RecipeCategory.COMBAT, sword)
                        .define('#', ingot)
                        .define('S', Items.STICK)
                        .pattern("#")
                        .pattern("#")
                        .pattern("S")
                        .unlockedBy(getHasName(ingot), has(ingot))
                        .save(output);
                shaped(RecipeCategory.TOOLS, shovel)
                        .define('#', ingot)
                        .define('S', Items.STICK)
                        .pattern("#")
                        .pattern("S")
                        .pattern("S")
                        .unlockedBy(getHasName(ingot), has(ingot))
                        .save(output);
                shaped(RecipeCategory.TOOLS, pickaxe)
                        .define('#', ingot)
                        .define('S', Items.STICK)
                        .pattern("###")
                        .pattern(" S ")
                        .pattern(" S ")
                        .unlockedBy(getHasName(ingot), has(ingot))
                        .save(output);
                shaped(RecipeCategory.TOOLS, axe)
                        .define('#', ingot)
                        .define('S', Items.STICK)
                        .pattern("##")
                        .pattern("#S")
                        .pattern(" S")
                        .unlockedBy(getHasName(ingot), has(ingot))
                        .save(output);
                shaped(RecipeCategory.TOOLS, hoe)
                        .define('#', ingot)
                        .define('S', Items.STICK)
                        .pattern("##")
                        .pattern(" S")
                        .pattern(" S")
                        .unlockedBy(getHasName(ingot), has(ingot))
                        .save(output);
            }

            private void generateDalekaniumPanelRecipes(
                    Item ingot,
                    net.minecraft.world.level.block.Block panel,
                    net.minecraft.world.level.block.Block rivetedWall
            ) {
                shaped(RecipeCategory.BUILDING_BLOCKS, panel, 8)
                        .define('#', ingot)
                        .pattern("##")
                        .pattern("##")
                        .unlockedBy(getHasName(ingot), has(ingot))
                        .save(output);
                stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, rivetedWall, panel);
                stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, panel, rivetedWall);
            }

            private void generateZeitonRecipes() {
                oreSmelting(
                        List.of(DWMBlocks.ZEITON_ORE),
                        RecipeCategory.MISC,
                        CookingBookCategory.MISC,
                        DWMItems.ZEITON_CRYSTALS,
                        1.0F,
                        200,
                        "zeiton"
                );
                oreBlasting(
                        List.of(DWMBlocks.ZEITON_ORE),
                        RecipeCategory.MISC,
                        CookingBookCategory.MISC,
                        DWMItems.ZEITON_CRYSTALS,
                        1.0F,
                        100,
                        "zeiton"
                );

                shapeless(RecipeCategory.MISC, DWMItems.ZEITON_POWDER, 4)
                        .requires(DWMItems.ZEITON_CRYSTALS)
                        .unlockedBy(getHasName(DWMItems.ZEITON_CRYSTALS), has(DWMItems.ZEITON_CRYSTALS))
                        .save(output);
                shapeless(RecipeCategory.MISC, DWMItems.ZEITON_CRYSTALS)
                        .requires(DWMItems.ZEITON_POWDER)
                        .requires(DWMItems.ZEITON_POWDER)
                        .requires(DWMItems.ZEITON_POWDER)
                        .requires(DWMItems.ZEITON_POWDER)
                        .unlockedBy(getHasName(DWMItems.ZEITON_POWDER), has(DWMItems.ZEITON_POWDER))
                        .save(output);
                shapeless(RecipeCategory.MISC, DWMItems.FERRITE_POWDER)
                        .requires(Items.IRON_INGOT)
                        .requires(Items.REDSTONE)
                        .unlockedBy(getHasName(Items.IRON_INGOT), has(Items.IRON_INGOT))
                        .save(output);
            }

            private void generateCircuitRecipes() {
                shapelessCircuit(DWMItems.CIRCUIT_STABILISERS)
                        .requires(DWMItems.FERRITE_POWDER)
                        .requires(Items.REDSTONE)
                        .save(output);
                shapelessCircuit(DWMItems.CIRCUIT_WAYPOINTS)
                        .requires(DWMItems.FERRITE_POWDER)
                        .requires(Items.COMPASS)
                        .save(output);
                shapelessCircuit(DWMItems.CIRCUIT_FAST_RETURN)
                        .requires(DWMItems.FERRITE_POWDER)
                        .requires(Items.CLOCK)
                        .save(output);
                shapelessCircuit(DWMItems.CIRCUIT_COORDINATE_LOCKS)
                        .requires(DWMItems.FERRITE_POWDER)
                        .requires(Items.AMETHYST_SHARD)
                        .save(output);
                shapelessCircuit(DWMItems.CIRCUIT_PLANET_LOCATOR)
                        .requires(DWMItems.FERRITE_POWDER)
                        .requires(Items.ENDER_PEARL)
                        .save(output);
                shapelessCircuit(DWMItems.CIRCUIT_TELEPATHIC)
                        .requires(DWMItems.FERRITE_POWDER)
                        .requires(Items.ENDER_EYE)
                        .save(output);
                shapelessCircuit(DWMItems.CIRCUIT_CLOAK)
                        .requires(DWMItems.FERRITE_POWDER)
                        .requires(Items.PHANTOM_MEMBRANE)
                        .save(output);
                shapelessCircuit(DWMItems.CIRCUIT_CHAMELEON)
                        .requires(DWMItems.FERRITE_POWDER)
                        .requires(Items.GOLD_INGOT)
                        .save(output);
                shapelessCircuit(DWMItems.CIRCUIT_REMOTE_SUMMON)
                        .requires(DWMItems.FERRITE_POWDER)
                        .requires(Items.ENDER_PEARL)
                        .requires(Items.GOLD_NUGGET)
                        .save(output);
                shapelessCircuit(DWMItems.CIRCUIT_PLAYER_LOCATOR)
                        .requires(DWMItems.FERRITE_POWDER)
                        .requires(Items.COMPASS)
                        .requires(Items.ENDER_EYE)
                        .save(output);

                zeitonPowderAlt("circuit_telepathic");
                zeitonPowderAlt("circuit_cloak");
                zeitonPowderAlt("circuit_chameleon");
                zeitonPowderAlt("circuit_remote_summon");
                shapelessCircuit(DWMItems.CIRCUIT_PLAYER_LOCATOR)
                        .requires(DWMItems.FERRITE_POWDER)
                        .requires(DWMItems.ZEITON_CRYSTALS)
                        .save(output, DWMReference.MOD_ID + ":circuit_player_locator_from_zeiton");
            }

            private net.minecraft.data.recipes.ShapelessRecipeBuilder shapelessCircuit(Item result) {
                return shapeless(RecipeCategory.TOOLS, result)
                        .unlockedBy(getHasName(DWMItems.FERRITE_POWDER), has(DWMItems.FERRITE_POWDER));
            }

            private void zeitonPowderAlt(String path) {
                Item result = switch (path) {
                    case "circuit_telepathic" -> DWMItems.CIRCUIT_TELEPATHIC;
                    case "circuit_cloak" -> DWMItems.CIRCUIT_CLOAK;
                    case "circuit_chameleon" -> DWMItems.CIRCUIT_CHAMELEON;
                    case "circuit_remote_summon" -> DWMItems.CIRCUIT_REMOTE_SUMMON;
                    default -> throw new IllegalArgumentException(path);
                };
                shapelessCircuit(result)
                        .requires(DWMItems.FERRITE_POWDER)
                        .requires(DWMItems.ZEITON_POWDER)
                        .requires(DWMItems.ZEITON_POWDER)
                        .save(output, DWMReference.MOD_ID + ":" + path + "_from_zeiton");
            }

            private void generateInteriorDecorRecipes() {
                var wall = DWMBlocks.WHITE_TARDIS_WALL;

                shaped(RecipeCategory.DECORATIONS, DWMBlocks.TARDIS_CHAIR_SMALL)
                        .define('#', wall)
                        .pattern("#  ")
                        .pattern("###")
                        .unlockedBy(getHasName(wall), has(wall))
                        .save(output);

                shaped(RecipeCategory.DECORATIONS, DWMBlocks.TARDIS_CHAIR_LARGE)
                        .define('#', wall)
                        .pattern("#  ")
                        .pattern("###")
                        .pattern("###")
                        .unlockedBy(getHasName(wall), has(wall))
                        .save(output);

                shaped(RecipeCategory.DECORATIONS, DWMBlocks.DECORATIONAL_COLUMN)
                        .define('#', wall)
                        .pattern("#")
                        .pattern("#")
                        .unlockedBy(getHasName(wall), has(wall))
                        .save(output);

                shaped(RecipeCategory.DECORATIONS, DWMBlocks.TARDIS_CEILING_VENT)
                        .define('#', wall)
                        .pattern(" # ")
                        .pattern("# #")
                        .pattern(" # ")
                        .unlockedBy(getHasName(wall), has(wall))
                        .save(output);

                shapeless(RecipeCategory.DECORATIONS, DWMBlocks.TARDIS_GLOBE)
                        .requires(wall)
                        .requires(Items.GLASS_PANE)
                        .requires(Items.GOLD_NUGGET)
                        .unlockedBy(getHasName(wall), has(wall))
                        .save(output);

                shapeless(RecipeCategory.DECORATIONS, DWMBlocks.TARDIS_COMPACT_SCANNER)
                        .requires(wall)
                        .requires(Items.REDSTONE)
                        .requires(Items.GLASS_PANE)
                        .unlockedBy(getHasName(wall), has(wall))
                        .save(output);

                shaped(RecipeCategory.DECORATIONS, DWMBlocks.TARDIS_FULL_SCANNER)
                        .define('#', wall)
                        .define('R', Items.REDSTONE)
                        .define('G', Items.GLASS_PANE)
                        .pattern("###")
                        .pattern("RGR")
                        .unlockedBy(getHasName(wall), has(wall))
                        .save(output);
            }

            private void generateOrangeSandRecipes() {
                twoByTwoPacker(RecipeCategory.BUILDING_BLOCKS, DWMBlocks.ORANGE_SANDSTONE, DWMBlocks.ORANGE_SAND);
                cut(RecipeCategory.BUILDING_BLOCKS, DWMBlocks.CUT_ORANGE_SANDSTONE, DWMBlocks.ORANGE_SANDSTONE);
                chiseled(RecipeCategory.BUILDING_BLOCKS, DWMBlocks.CHISELED_ORANGE_SANDSTONE, DWMBlocks.ORANGE_SANDSTONE_SLAB);

                stairBuilder(DWMBlocks.ORANGE_SANDSTONE_STAIRS, Ingredient.of(DWMBlocks.ORANGE_SANDSTONE))
                        .unlockedBy(getHasName(DWMBlocks.ORANGE_SANDSTONE), has(DWMBlocks.ORANGE_SANDSTONE))
                        .save(output);
                slab(RecipeCategory.BUILDING_BLOCKS, DWMBlocks.ORANGE_SANDSTONE_SLAB, DWMBlocks.ORANGE_SANDSTONE);
                wall(RecipeCategory.DECORATIONS, DWMBlocks.ORANGE_SANDSTONE_WALL, DWMBlocks.ORANGE_SANDSTONE);

                slab(RecipeCategory.BUILDING_BLOCKS, DWMBlocks.CUT_ORANGE_SANDSTONE_SLAB, DWMBlocks.CUT_ORANGE_SANDSTONE);

                stairBuilder(DWMBlocks.SMOOTH_ORANGE_SANDSTONE_STAIRS, Ingredient.of(DWMBlocks.SMOOTH_ORANGE_SANDSTONE))
                        .unlockedBy(getHasName(DWMBlocks.SMOOTH_ORANGE_SANDSTONE), has(DWMBlocks.SMOOTH_ORANGE_SANDSTONE))
                        .save(output);
                slab(RecipeCategory.BUILDING_BLOCKS, DWMBlocks.SMOOTH_ORANGE_SANDSTONE_SLAB, DWMBlocks.SMOOTH_ORANGE_SANDSTONE);

                oreSmelting(
                        List.of(DWMBlocks.ORANGE_SANDSTONE),
                        RecipeCategory.BUILDING_BLOCKS,
                        CookingBookCategory.BLOCKS,
                        DWMBlocks.SMOOTH_ORANGE_SANDSTONE,
                        0.1F,
                        200,
                        "smooth_orange_sandstone"
                );

                stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, DWMBlocks.ORANGE_SANDSTONE_SLAB, DWMBlocks.ORANGE_SANDSTONE, 2);
                stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, DWMBlocks.ORANGE_SANDSTONE_STAIRS, DWMBlocks.ORANGE_SANDSTONE);
                stonecutterResultFromBase(RecipeCategory.DECORATIONS, DWMBlocks.ORANGE_SANDSTONE_WALL, DWMBlocks.ORANGE_SANDSTONE);
                stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, DWMBlocks.CUT_ORANGE_SANDSTONE, DWMBlocks.ORANGE_SANDSTONE);
                stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, DWMBlocks.CUT_ORANGE_SANDSTONE_SLAB, DWMBlocks.ORANGE_SANDSTONE, 2);
                stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, DWMBlocks.CHISELED_ORANGE_SANDSTONE, DWMBlocks.ORANGE_SANDSTONE);
                stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, DWMBlocks.CUT_ORANGE_SANDSTONE_SLAB, DWMBlocks.CUT_ORANGE_SANDSTONE, 2);
                stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, DWMBlocks.SMOOTH_ORANGE_SANDSTONE_SLAB, DWMBlocks.SMOOTH_ORANGE_SANDSTONE, 2);
                stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, DWMBlocks.SMOOTH_ORANGE_SANDSTONE_STAIRS, DWMBlocks.SMOOTH_ORANGE_SANDSTONE);
            }

            private void generatePetrifiedRecipes() {
                planksFromLogs(DWMBlocks.PETRIFIED_PLANKS, DWMItemTags.PETRIFIED_LOGS, 4);
                woodFromLogs(DWMBlocks.PETRIFIED_WOOD, DWMBlocks.PETRIFIED_LOG);
                woodFromLogs(DWMBlocks.STRIPPED_PETRIFIED_WOOD, DWMBlocks.STRIPPED_PETRIFIED_LOG);

                stairBuilder(DWMBlocks.PETRIFIED_STAIRS, Ingredient.of(DWMBlocks.PETRIFIED_PLANKS))
                        .unlockedBy(getHasName(DWMBlocks.PETRIFIED_PLANKS), has(DWMBlocks.PETRIFIED_PLANKS))
                        .save(output);
                slab(RecipeCategory.BUILDING_BLOCKS, DWMBlocks.PETRIFIED_SLAB, DWMBlocks.PETRIFIED_PLANKS);
                wall(RecipeCategory.DECORATIONS, DWMBlocks.PETRIFIED_WALL, DWMBlocks.PETRIFIED_PLANKS);

                stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, DWMBlocks.PETRIFIED_SLAB, DWMBlocks.PETRIFIED_PLANKS, 2);
                stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, DWMBlocks.PETRIFIED_STAIRS, DWMBlocks.PETRIFIED_PLANKS);
                stonecutterResultFromBase(RecipeCategory.DECORATIONS, DWMBlocks.PETRIFIED_WALL, DWMBlocks.PETRIFIED_PLANKS);
            }
        };
    }

    @Override
    public String getName() {
        return "DWM Recipes";
    }
}
