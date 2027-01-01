package com.adamkali.dwm.datagen;

import com.adamkali.dwm.block.DWMBlockTags;
import com.adamkali.dwm.block.DWMBlocks;
import com.adamkali.dwm.block.wood.RegisteredWoodFamily;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagsProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import java.util.concurrent.CompletableFuture;

public class DWMBlockTagProvider extends FabricTagsProvider.BlockTagsProvider {
    public DWMBlockTagProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registriesFuture) {
        super(output, registriesFuture);
    }

    @Override
    protected void addTags(HolderLookup.Provider wrapperLookup) {
        var gallifreyStoneTag = builder(DWMBlockTags.GALLIFREY_STONE);
        for (Block block : DWMBlocks.GALLIFREY_STONE_FAMILY) {
            gallifreyStoneTag.add(key(block));
        }

        builder(DWMBlockTags.CITADEL)
                .add(key(DWMBlocks.CITADEL_WALL))
                .add(key(DWMBlocks.CITADEL_PANEL))
                .add(key(DWMBlocks.CITADEL_TILE))
                .add(key(DWMBlocks.CITADEL_GLASS));

        var orangeSandTag = builder(DWMBlockTags.ORANGE_SAND);
        for (Block block : DWMBlocks.ORANGE_SAND_FAMILY) {
            orangeSandTag.add(key(block));
        }

        var petrifiedTag = builder(DWMBlockTags.PETRIFIED_BLOCKS);
        for (Block block : DWMBlocks.PETRIFIED_FAMILY) {
            petrifiedTag.add(key(block));
        }

        builder(DWMBlockTags.PETRIFIED_LOGS)
                .add(key(DWMBlocks.PETRIFIED_LOG))
                .add(key(DWMBlocks.PETRIFIED_WOOD))
                .add(key(DWMBlocks.STRIPPED_PETRIFIED_LOG))
                .add(key(DWMBlocks.STRIPPED_PETRIFIED_WOOD));

        var skaroPlantsTag = builder(DWMBlockTags.SKARO_PLANTS);
        for (Block plant : DWMBlocks.SKARO_PLANTS) {
            skaroPlantsTag.add(key(plant));
        }
        builder(DWMBlockTags.SKARO_PLANT_SOIL)
                .add(key(net.minecraft.world.level.block.Blocks.GRAVEL))
                .add(key(net.minecraft.world.level.block.Blocks.TUFF))
                .add(key(net.minecraft.world.level.block.Blocks.TERRACOTTA))
                .add(key(net.minecraft.world.level.block.Blocks.STONE))
                .add(key(net.minecraft.world.level.block.Blocks.MUD));

        var gallifreyPlantsTag = builder(DWMBlockTags.GALLIFREY_PLANTS);
        for (Block plant : DWMBlocks.GALLIFREY_PLANTS) {
            gallifreyPlantsTag.add(key(plant));
        }

        builder(DWMBlockTags.GALLIFREY_ORE_REPLACEABLES)
                .add(key(DWMBlocks.GALLIFREY_STONE));

        builder(DWMBlockTags.AZBANTIUM_ORES)
                .add(key(DWMBlocks.AZBANTIUM_ORE));

        builder(DWMBlockTags.ZEITON_ORES)
                .add(key(DWMBlocks.ZEITON_ORE));

        builder(DWMBlockTags.DALEKANIUM_ORES)
                .add(key(DWMBlocks.DALEKANIUM_ORE));

        var silverArchitecture = builder(DWMBlockTags.SILVER_DALEKANIUM_ARCHITECTURE);
        for (Block block : DWMBlocks.SILVER_DALEKANIUM_ARCHITECTURE) {
            silverArchitecture.add(key(block));
        }
        var bronzeArchitecture = builder(DWMBlockTags.BRONZE_DALEKANIUM_ARCHITECTURE);
        for (Block block : DWMBlocks.BRONZE_DALEKANIUM_ARCHITECTURE) {
            bronzeArchitecture.add(key(block));
        }
        var dalekaniumArchitecture = builder(DWMBlockTags.DALEKANIUM_ARCHITECTURE);
        for (Block block : DWMBlocks.DALEKANIUM_ARCHITECTURE) {
            dalekaniumArchitecture.add(key(block));
        }

        var smallFlowers = builder(BlockTags.SMALL_FLOWERS);
        for (Block flower : DWMBlocks.GALLIFREY_CROSS_PLANTS) {
            smallFlowers.add(key(flower));
        }
        smallFlowers.add(key(DWMBlocks.RIMEBLOOM));

        var flowers = builder(BlockTags.FLOWERS);
        for (Block flower : DWMBlocks.GALLIFREY_CROSS_PLANTS) {
            flowers.add(key(flower));
        }
        flowers.add(key(DWMBlocks.RIMEBLOOM));

        var flowerPots = builder(BlockTags.FLOWER_POTS);
        for (Block potted : DWMBlocks.GALLIFREY_POTTED_PLANTS) {
            flowerPots.add(key(potted));
        }
        flowerPots.add(key(DWMBlocks.POTTED_RIMEBLOOM));

        builder(BlockTags.CROPS).add(key(DWMBlocks.HEATROOT));

        builder(BlockTags.MINEABLE_WITH_AXE)
                .add(key(DWMBlocks.TOYOTA_CHALKBOARD))
                .add(key(DWMBlocks.TOYOTA_CHALKBOARD_EASEL));

        var pickaxe = builder(BlockTags.MINEABLE_WITH_PICKAXE);
        for (Block block : DWMBlocks.GALLIFREY_STONE_BUILDING_BLOCKS) {
            pickaxe.add(key(block));
        }
        pickaxe
                .add(key(DWMBlocks.TOYOTA_RAILING))
                .add(key(DWMBlocks.TOYOTA_ARCH_RIB))
                .add(key(DWMBlocks.TOYOTA_ARCH_RIB_TOP))
                .add(key(DWMBlocks.TOYOTA_DOOR_FRAME))
                .add(key(DWMBlocks.TOYOTA_BENCH))
                .add(key(DWMBlocks.TOYOTA_HALL_DOOR_FRAME))
                .add(key(DWMBlocks.TOYOTA_HALL_RIB))
                .add(key(DWMBlocks.TOYOTA_HALL_WALL))
                .add(key(DWMBlocks.TOYOTA_HALL_WALL_LAMP))
                .add(key(DWMBlocks.TOYOTA_HALL_CORNER))
                .add(key(DWMBlocks.TOYOTA_HALL_WALL_PIPES))
                .add(key(DWMBlocks.TOYOTA_HALL_BULKHEAD))
                .add(key(DWMBlocks.TOYOTA_HALL_CEILING))
                .add(key(DWMBlocks.TOYOTA_WALL_PANEL))
                .add(key(DWMBlocks.TOYOTA_COPPER_TRIM))
                .add(key(DWMBlocks.TOYOTA_FLOOR_PLATE))
                .add(key(DWMBlocks.TOYOTA_FLOOR_PLATE_STAIRS))
                .add(key(DWMBlocks.TOYOTA_FLOOR_PLATE_SLAB))
                .add(key(DWMBlocks.TOYOTA_FLOOR_GRILLE))
                .add(key(DWMBlocks.TOYOTA_CIRCUIT_PANEL_STRAIGHT))
                .add(key(DWMBlocks.TOYOTA_CIRCUIT_PANEL_CORNER))
                .add(key(DWMBlocks.TOYOTA_CIRCUIT_PANEL_TEE))
                .add(key(DWMBlocks.TOYOTA_CIRCUIT_PANEL_END))
                .add(key(DWMBlocks.TOYOTA_ROUNDEL))
                .add(key(DWMBlocks.TOYOTA_RING_LIGHT))
                .add(key(DWMBlocks.TOYOTA_LED_STRIP))
                .add(key(DWMBlocks.TIME_ROTOR_COLUMN))
                .add(key(DWMBlocks.TIME_ROTOR_CROWN))
                .add(key(DWMBlocks.ORANGE_SANDSTONE))
                .add(key(DWMBlocks.ORANGE_SANDSTONE_STAIRS))
                .add(key(DWMBlocks.ORANGE_SANDSTONE_SLAB))
                .add(key(DWMBlocks.ORANGE_SANDSTONE_WALL))
                .add(key(DWMBlocks.CUT_ORANGE_SANDSTONE))
                .add(key(DWMBlocks.CUT_ORANGE_SANDSTONE_SLAB))
                .add(key(DWMBlocks.CHISELED_ORANGE_SANDSTONE))
                .add(key(DWMBlocks.SMOOTH_ORANGE_SANDSTONE))
                .add(key(DWMBlocks.SMOOTH_ORANGE_SANDSTONE_STAIRS))
                .add(key(DWMBlocks.SMOOTH_ORANGE_SANDSTONE_SLAB))
                .add(key(DWMBlocks.CITADEL_WALL))
                .add(key(DWMBlocks.CITADEL_PANEL))
                .add(key(DWMBlocks.CITADEL_TILE))
                .add(key(DWMBlocks.AZBANTIUM_ORE))
                .add(key(DWMBlocks.AZBANTIUM_BLOCK))
                .add(key(DWMBlocks.ZEITON_ORE))
                .add(key(DWMBlocks.DALEKANIUM_ORE))
                .add(key(DWMBlocks.GALLIFREY_COAL_ORE))
                .add(key(DWMBlocks.GALLIFREY_IRON_ORE))
                .add(key(DWMBlocks.GALLIFREY_GOLD_ORE))
                .add(key(DWMBlocks.GALLIFREY_DIAMOND_ORE));
        for (Block block : DWMBlocks.DALEKANIUM_ARCHITECTURE) {
            pickaxe.add(key(block));
        }
        for (Block block : DWMBlocks.PETRIFIED_FAMILY) {
            pickaxe.add(key(block));
        }
        for (Block block : DWMBlocks.STEEL_BUILDING_BLOCKS) {
            pickaxe.add(key(block));
        }
        pickaxe.add(key(DWMBlocks.CONVERSION_CHAMBER));

        var needsStone = builder(BlockTags.NEEDS_STONE_TOOL)
                .add(key(DWMBlocks.GALLIFREY_IRON_ORE));
        for (Block block : DWMBlocks.STEEL_BUILDING_BLOCKS) {
            // The door drops with any tool, like the iron door.
            if (block != DWMBlocks.STEEL_DOOR) {
                needsStone.add(key(block));
            }
        }
        needsStone.add(key(DWMBlocks.CONVERSION_CHAMBER));

        builder(BlockTags.DOORS)
                .add(key(DWMBlocks.STEEL_DOOR));

        var needsIron = builder(BlockTags.NEEDS_IRON_TOOL)
                .add(key(DWMBlocks.GALLIFREY_GOLD_ORE))
                .add(key(DWMBlocks.GALLIFREY_DIAMOND_ORE))
                .add(key(DWMBlocks.ZEITON_ORE))
                .add(key(DWMBlocks.DALEKANIUM_ORE));
        for (Block block : DWMBlocks.DALEKANIUM_ARCHITECTURE) {
            needsIron.add(key(block));
        }

        builder(BlockTags.NEEDS_DIAMOND_TOOL)
                .add(key(DWMBlocks.AZBANTIUM_ORE))
                .add(key(DWMBlocks.AZBANTIUM_BLOCK));

        builder(DWMBlockTags.COAL_ORES)
                .add(key(DWMBlocks.GALLIFREY_COAL_ORE));
        builder(BlockTags.IRON_ORES)
                .add(key(DWMBlocks.GALLIFREY_IRON_ORE));
        builder(BlockTags.GOLD_ORES)
                .add(key(DWMBlocks.GALLIFREY_GOLD_ORE));
        builder(DWMBlockTags.DIAMOND_ORES)
                .add(key(DWMBlocks.GALLIFREY_DIAMOND_ORE));

        builder(BlockTags.IMPERMEABLE)
                .add(key(DWMBlocks.CITADEL_GLASS));

        builder(BlockTags.MINEABLE_WITH_SHOVEL)
                .add(key(DWMBlocks.GALLIFREY_SAND))
                .add(key(DWMBlocks.ORANGE_SAND))
                .add(key(DWMBlocks.GALLIFREY_DIRT))
                .add(key(DWMBlocks.GALLIFREY_COARSE_DIRT))
                .add(key(DWMBlocks.GALLIFREY_GRASS_BLOCK))
                .add(key(DWMBlocks.PERMAFROST))
                .add(key(DWMBlocks.FROZEN_PERMAFROST));

        builder(BlockTags.MINEABLE_WITH_HOE)
                .add(key(DWMBlocks.THERMAL_MOSS));

        builder(BlockTags.SAND)
                .add(key(DWMBlocks.GALLIFREY_SAND))
                .add(key(DWMBlocks.ORANGE_SAND));

        var stairs = builder(BlockTags.STAIRS)
                .add(key(DWMBlocks.ORANGE_SANDSTONE_STAIRS))
                .add(key(DWMBlocks.SMOOTH_ORANGE_SANDSTONE_STAIRS))
                .add(key(DWMBlocks.PETRIFIED_STAIRS));
        stairs.add(key(DWMBlocks.GALLIFREY_COBBLESTONE_STAIRS));
        stairs.add(key(DWMBlocks.GALLIFREY_MOSSY_COBBLESTONE_STAIRS));
        stairs.add(key(DWMBlocks.GALLIFREY_STONE_BRICK_STAIRS));
        stairs.add(key(DWMBlocks.MOSSY_GALLIFREY_STONE_BRICK_STAIRS));
        stairs.add(key(DWMBlocks.TOYOTA_FLOOR_PLATE_STAIRS));
        stairs.add(key(DWMBlocks.STEEL_PLATING_STAIRS));

        var slabs = builder(BlockTags.SLABS)
                .add(key(DWMBlocks.ORANGE_SANDSTONE_SLAB))
                .add(key(DWMBlocks.CUT_ORANGE_SANDSTONE_SLAB))
                .add(key(DWMBlocks.SMOOTH_ORANGE_SANDSTONE_SLAB))
                .add(key(DWMBlocks.PETRIFIED_SLAB))
                .add(key(DWMBlocks.TOYOTA_FLOOR_PLATE_SLAB))
                .add(key(DWMBlocks.STEEL_PLATING_SLAB));
        for (Block slab : DWMBlocks.GALLIFREY_STONE_SLABS) {
            slabs.add(key(slab));
        }

        var walls = builder(BlockTags.WALLS)
                .add(key(DWMBlocks.ORANGE_SANDSTONE_WALL))
                .add(key(DWMBlocks.PETRIFIED_WALL));
        walls.add(key(DWMBlocks.GALLIFREY_COBBLESTONE_WALL));
        walls.add(key(DWMBlocks.GALLIFREY_MOSSY_COBBLESTONE_WALL));
        walls.add(key(DWMBlocks.GALLIFREY_STONE_BRICK_WALL));
        walls.add(key(DWMBlocks.MOSSY_GALLIFREY_STONE_BRICK_WALL));
        walls.add(key(DWMBlocks.STEEL_PLATING_WALL));

        builder(BlockTags.PLANKS)
                .add(key(DWMBlocks.PETRIFIED_PLANKS));

        builder(BlockTags.DIRT)
                .add(key(DWMBlocks.GALLIFREY_DIRT))
                .add(key(DWMBlocks.GALLIFREY_COARSE_DIRT))
                .add(key(DWMBlocks.GALLIFREY_GRASS_BLOCK));
        var dirt = builder(BlockTags.DIRT);
        for (Block block : DWMBlocks.MONDAS_GROUND) {
            dirt.add(key(block));
        }

        for (RegisteredWoodFamily family : DWMBlocks.WOOD_FAMILIES) {
            WoodFamilyDatagen.generateBlockTags(new WoodFamilyDatagen.BlockTagSink() {
                @Override
                public void addToTag(TagKey<Block> tag, Block block) {
                    builder(tag).add(key(block));
                }

                @Override
                public void addTagToTag(TagKey<Block> tag, TagKey<Block> nested) {
                    builder(tag).addTag(nested);
                }
            }, family);
        }
    }

    private static net.minecraft.resources.ResourceKey<Block> key(Block block) {
        return block.builtInRegistryHolder().key();
    }
}
