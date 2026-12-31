package com.adamkali.dwm.datagen;

import com.adamkali.dwm.block.ConversionChamberBlock;
import com.adamkali.dwm.block.DWMBlocks;
import com.adamkali.dwm.block.plant.HeatrootBlock;
import com.adamkali.dwm.item.DWMItems;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricBlockLootSubProvider;
import net.minecraft.advancements.predicates.StatePropertiesPredicate;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.ApplyBonusCount;
import net.minecraft.world.level.storage.loot.predicates.BonusLevelTableCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemBlockStatePropertyCondition;
import java.util.concurrent.CompletableFuture;

public class DWMLootTableProvider extends FabricBlockLootSubProvider {
    /**
     * By Fortune level. A bare tree is about 27 logs, so felling one gives two or three saplings and only about
     * one tree in seventeen gives none.
     */
    private static final float[] LEAFLESS_LOG_SAPLING_CHANCES = {0.1F, 0.125F, 0.15F, 0.2F};

    public DWMLootTableProvider(FabricPackOutput dataOutput, CompletableFuture<HolderLookup.Provider> registryLookup) {
        super(dataOutput, registryLookup);
    }

    @Override
    public void generate() {
        for (Block block : DWMBlocks.GALLIFREY_STONE_FAMILY) {
            if (block == DWMBlocks.GALLIFREY_GRASS_BLOCK) {
                continue;
            }
            if (DWMBlocks.GALLIFREY_STONE_SLABS.contains(block)) {
                add(block, createSlabItemTable(block));
            } else {
                dropSelf(block);
            }
        }
        add(DWMBlocks.GALLIFREY_GRASS_BLOCK, createSingleItemTableWithSilkTouch(
                DWMBlocks.GALLIFREY_GRASS_BLOCK,
                DWMBlocks.GALLIFREY_DIRT
        ));

        dropSelf(DWMBlocks.PERMAFROST);
        add(DWMBlocks.FROZEN_PERMAFROST, createSingleItemTableWithSilkTouch(
                DWMBlocks.FROZEN_PERMAFROST,
                DWMBlocks.PERMAFROST
        ));
        dropSelf(DWMBlocks.THERMAL_MOSS);

        for (Block block : DWMBlocks.ORANGE_SAND_FAMILY) {
            if (block == DWMBlocks.ORANGE_SANDSTONE_SLAB
                    || block == DWMBlocks.CUT_ORANGE_SANDSTONE_SLAB
                    || block == DWMBlocks.SMOOTH_ORANGE_SANDSTONE_SLAB) {
                add(block, createSlabItemTable(block));
            } else {
                dropSelf(block);
            }
        }

        for (Block block : DWMBlocks.PETRIFIED_FAMILY) {
            if (block == DWMBlocks.PETRIFIED_SLAB) {
                add(block, createSlabItemTable(block));
            } else {
                dropSelf(block);
            }
        }

        for (Block block : DWMBlocks.CITADEL_BUILDING_BLOCKS) {
            dropSelf(block);
        }
        add(DWMBlocks.CITADEL_GLASS, createSilkTouchOnlyTable(DWMBlocks.CITADEL_GLASS));

        for (Block plant : DWMBlocks.GALLIFREY_PLANTS) {
            dropSelf(plant);
        }
        for (Block plant : DWMBlocks.SKARO_PLANTS) {
            dropSelf(plant);
        }
        add(DWMBlocks.ASHWHEAT, createCropDrops(
                DWMBlocks.ASHWHEAT,
                DWMItems.ASHWHEAT_SEEDS,
                DWMItems.ASHWHEAT_SEEDS,
                net.minecraft.world.level.storage.loot.predicates.LootItemBlockStatePropertyCondition
                        .hasBlockStateProperties(DWMBlocks.ASHWHEAT)
                        .setProperties(net.minecraft.advancements.predicates.StatePropertiesPredicate.Builder.properties()
                                .hasProperty(com.adamkali.dwm.block.plant.AshwheatBlock.AGE, 7))));
        for (Block plant : DWMBlocks.MONDAS_PLANTS) {
            dropSelf(plant);
        }
        dropPottedContents(DWMBlocks.POTTED_RIMEBLOOM);
        add(DWMBlocks.HEATROOT, createHeatrootDrops());
        for (Block potted : DWMBlocks.GALLIFREY_POTTED_PLANTS) {
            dropPottedContents(potted);
        }

        add(DWMBlocks.AZBANTIUM_ORE, createOreDrop(DWMBlocks.AZBANTIUM_ORE, DWMItems.AZBANTIUM));
        dropSelf(DWMBlocks.AZBANTIUM_BLOCK);
        add(DWMBlocks.ZEITON_ORE, createOreDrop(DWMBlocks.ZEITON_ORE, DWMItems.ZEITON_CRYSTALS));
        dropSelf(DWMBlocks.DALEKANIUM_ORE);
        for (Block block : DWMBlocks.DALEKANIUM_ARCHITECTURE) {
            dropSelf(block);
        }
        for (Block block : DWMBlocks.STEEL_BUILDING_BLOCKS) {
            if (block == DWMBlocks.STEEL_PLATING_SLAB) {
                add(block, createSlabItemTable(block));
            } else if (block == DWMBlocks.STEEL_DOOR) {
                add(block, createDoorTable(block));
            } else {
                dropSelf(block);
            }
        }
        add(DWMBlocks.CONVERSION_CHAMBER, createSinglePropConditionTable(
                DWMBlocks.CONVERSION_CHAMBER,
                ConversionChamberBlock.HALF,
                DoubleBlockHalf.LOWER
        ));

        add(DWMBlocks.GALLIFREY_COAL_ORE, createOreDrop(DWMBlocks.GALLIFREY_COAL_ORE, Items.COAL));
        add(DWMBlocks.GALLIFREY_IRON_ORE, createOreDrop(DWMBlocks.GALLIFREY_IRON_ORE, Items.RAW_IRON));
        add(DWMBlocks.GALLIFREY_GOLD_ORE, createOreDrop(DWMBlocks.GALLIFREY_GOLD_ORE, Items.RAW_GOLD));
        add(DWMBlocks.GALLIFREY_DIAMOND_ORE, createOreDrop(DWMBlocks.GALLIFREY_DIAMOND_ORE, Items.DIAMOND));

        for (var family : DWMBlocks.WOOD_FAMILIES) {
            WoodFamilyDatagen.generateLoot(new WoodFamilyDatagen.LootDropSink() {
                @Override
                public void addDrop(Block block) {
                    DWMLootTableProvider.this.dropSelf(block);
                }

                @Override
                public void addDrop(Block block, net.minecraft.world.level.storage.loot.LootTable.Builder builder) {
                    DWMLootTableProvider.this.add(block, builder);
                }

                @Override
                public void addPottedPlantDrops(Block block) {
                    DWMLootTableProvider.this.dropPottedContents(block);
                }

                @Override
                public net.minecraft.world.level.storage.loot.LootTable.Builder slabDrops(Block block) {
                    return DWMLootTableProvider.this.createSlabItemTable(block);
                }

                @Override
                public net.minecraft.world.level.storage.loot.LootTable.Builder leavesDrops(Block leaves, Block sapling, float... chances) {
                    return DWMLootTableProvider.this.createLeavesDrops(leaves, sapling, chances);
                }

                @Override
                public net.minecraft.world.level.storage.loot.LootTable.Builder leaflessLogDrops(Block log, Block sapling) {
                    return DWMLootTableProvider.this.createLeaflessLogDrops(log, sapling);
                }

                @Override
                public net.minecraft.world.level.storage.loot.LootTable.Builder doorDrops(Block door) {
                    return DWMLootTableProvider.this.createDoorTable(door);
                }

                @Override
                public net.minecraft.world.level.storage.loot.LootTable.Builder tallDoorDrops(Block door) {
                    return DWMLootTableProvider.this.createSinglePropConditionTable(
                            door,
                            com.adamkali.dwm.block.wood.TallDoorBlock.SEGMENT,
                            com.adamkali.dwm.block.wood.TallDoorSegment.BOTTOM
                    );
                }

                @Override
                public void excludeFromStrictValidation(Block block) {
                    DWMLootTableProvider.this.excludeFromStrictValidation(block);
                }
            }, family, NORMAL_LEAVES_SAPLING_CHANCES);
        }

        // Existing building blocks that previously had no loot tables.
        dropSelf(DWMBlocks.BLACK_ROUNDEL_A);
        dropSelf(DWMBlocks.BLUE_ROUNDEL_A);
        dropSelf(DWMBlocks.BROWN_ROUNDEL_A);
        dropSelf(DWMBlocks.CYAN_ROUNDEL_A);
        dropSelf(DWMBlocks.GREEN_ROUNDEL_A);
        dropSelf(DWMBlocks.LIGHT_BLUE_ROUNDEL_A);
        dropSelf(DWMBlocks.LIGHT_GRAY_ROUNDEL_A);
        dropSelf(DWMBlocks.LIME_ROUNDEL_A);
        dropSelf(DWMBlocks.MAGENTA_ROUNDEL_A);
        dropSelf(DWMBlocks.ORANGE_ROUNDEL_A);
        dropSelf(DWMBlocks.PINK_ROUNDEL_A);
        dropSelf(DWMBlocks.RED_ROUNDEL_A);
        dropSelf(DWMBlocks.WHITE_ROUNDEL_A);
        dropSelf(DWMBlocks.YELLOW_ROUNDEL_A);
        dropSelf(DWMBlocks.GRAY_ROUNDEL_A);
        dropSelf(DWMBlocks.PURPLE_ROUNDEL_A);
        dropSelf(DWMBlocks.TEAL_ROUNDEL_A);

        dropSelf(DWMBlocks.BLACK_ROUNDEL_B);
        dropSelf(DWMBlocks.BLUE_ROUNDEL_B);
        dropSelf(DWMBlocks.BROWN_ROUNDEL_B);
        dropSelf(DWMBlocks.CYAN_ROUNDEL_B);
        dropSelf(DWMBlocks.GREEN_ROUNDEL_B);
        dropSelf(DWMBlocks.LIGHT_BLUE_ROUNDEL_B);
        dropSelf(DWMBlocks.LIGHT_GRAY_ROUNDEL_B);
        dropSelf(DWMBlocks.LIME_ROUNDEL_B);
        dropSelf(DWMBlocks.MAGENTA_ROUNDEL_B);
        dropSelf(DWMBlocks.ORANGE_ROUNDEL_B);
        dropSelf(DWMBlocks.PINK_ROUNDEL_B);
        dropSelf(DWMBlocks.RED_ROUNDEL_B);
        dropSelf(DWMBlocks.WHITE_ROUNDEL_B);
        dropSelf(DWMBlocks.YELLOW_ROUNDEL_B);
        dropSelf(DWMBlocks.GRAY_ROUNDEL_B);
        dropSelf(DWMBlocks.PURPLE_ROUNDEL_B);
        dropSelf(DWMBlocks.TEAL_ROUNDEL_B);

        dropSelf(DWMBlocks.BLACK_BIG_ROUNDEL_A);
        dropSelf(DWMBlocks.BLUE_BIG_ROUNDEL_A);
        dropSelf(DWMBlocks.BROWN_BIG_ROUNDEL_A);
        dropSelf(DWMBlocks.CYAN_BIG_ROUNDEL_A);
        dropSelf(DWMBlocks.GREEN_BIG_ROUNDEL_A);
        dropSelf(DWMBlocks.LIGHT_BLUE_BIG_ROUNDEL_A);
        dropSelf(DWMBlocks.LIGHT_GRAY_BIG_ROUNDEL_A);
        dropSelf(DWMBlocks.LIME_BIG_ROUNDEL_A);
        dropSelf(DWMBlocks.MAGENTA_BIG_ROUNDEL_A);
        dropSelf(DWMBlocks.ORANGE_BIG_ROUNDEL_A);
        dropSelf(DWMBlocks.PINK_BIG_ROUNDEL_A);
        dropSelf(DWMBlocks.RED_BIG_ROUNDEL_A);
        dropSelf(DWMBlocks.WHITE_BIG_ROUNDEL_A);
        dropSelf(DWMBlocks.YELLOW_BIG_ROUNDEL_A);
        dropSelf(DWMBlocks.GRAY_BIG_ROUNDEL_A);
        dropSelf(DWMBlocks.PURPLE_BIG_ROUNDEL_A);
        dropSelf(DWMBlocks.TEAL_BIG_ROUNDEL_A);

        dropSelf(DWMBlocks.BLACK_BIG_ROUNDEL_B);
        dropSelf(DWMBlocks.BLUE_BIG_ROUNDEL_B);
        dropSelf(DWMBlocks.BROWN_BIG_ROUNDEL_B);
        dropSelf(DWMBlocks.CYAN_BIG_ROUNDEL_B);
        dropSelf(DWMBlocks.GREEN_BIG_ROUNDEL_B);
        dropSelf(DWMBlocks.LIGHT_BLUE_BIG_ROUNDEL_B);
        dropSelf(DWMBlocks.LIGHT_GRAY_BIG_ROUNDEL_B);
        dropSelf(DWMBlocks.LIME_BIG_ROUNDEL_B);
        dropSelf(DWMBlocks.MAGENTA_BIG_ROUNDEL_B);
        dropSelf(DWMBlocks.ORANGE_BIG_ROUNDEL_B);
        dropSelf(DWMBlocks.PINK_BIG_ROUNDEL_B);
        dropSelf(DWMBlocks.RED_BIG_ROUNDEL_B);
        dropSelf(DWMBlocks.WHITE_BIG_ROUNDEL_B);
        dropSelf(DWMBlocks.YELLOW_BIG_ROUNDEL_B);
        dropSelf(DWMBlocks.GRAY_BIG_ROUNDEL_B);
        dropSelf(DWMBlocks.PURPLE_BIG_ROUNDEL_B);
        dropSelf(DWMBlocks.TEAL_BIG_ROUNDEL_B);

        dropSelf(DWMBlocks.TOYOTA_RAILING);
        dropSelf(DWMBlocks.TOYOTA_ARCH_RIB);
        dropSelf(DWMBlocks.TOYOTA_ARCH_RIB_TOP);
        dropSelf(DWMBlocks.TOYOTA_DOOR_FRAME);
        dropSelf(DWMBlocks.TOYOTA_BENCH);
        dropSelf(DWMBlocks.TOYOTA_HALL_DOOR_FRAME);
        dropSelf(DWMBlocks.TOYOTA_HALL_RIB);
        dropSelf(DWMBlocks.TOYOTA_HALL_WALL);
        dropSelf(DWMBlocks.TOYOTA_HALL_WALL_LAMP);
        dropSelf(DWMBlocks.TOYOTA_HALL_CORNER);
        dropSelf(DWMBlocks.TOYOTA_HALL_WALL_PIPES);
        dropSelf(DWMBlocks.TOYOTA_HALL_BULKHEAD);
        dropSelf(DWMBlocks.TOYOTA_HALL_CEILING);
        dropSelf(DWMBlocks.TOYOTA_WALL_PANEL);
        dropSelf(DWMBlocks.TOYOTA_COPPER_TRIM);
        dropSelf(DWMBlocks.TOYOTA_FLOOR_PLATE);
        dropSelf(DWMBlocks.TOYOTA_FLOOR_PLATE_STAIRS);
        add(DWMBlocks.TOYOTA_FLOOR_PLATE_SLAB, createSlabItemTable(DWMBlocks.TOYOTA_FLOOR_PLATE_SLAB));
        dropSelf(DWMBlocks.TOYOTA_FLOOR_GRILLE);
        dropSelf(DWMBlocks.TOYOTA_CIRCUIT_PANEL_STRAIGHT);
        dropSelf(DWMBlocks.TOYOTA_CIRCUIT_PANEL_CORNER);
        dropSelf(DWMBlocks.TOYOTA_CIRCUIT_PANEL_TEE);
        dropSelf(DWMBlocks.TOYOTA_CIRCUIT_PANEL_END);
        dropSelf(DWMBlocks.TOYOTA_ROUNDEL);
        dropSelf(DWMBlocks.TOYOTA_RING_LIGHT);
        dropSelf(DWMBlocks.TOYOTA_LED_STRIP);
        dropSelf(DWMBlocks.BLACK_TARDIS_WALL);
        dropSelf(DWMBlocks.BLUE_TARDIS_WALL);
        dropSelf(DWMBlocks.BROWN_TARDIS_WALL);
        dropSelf(DWMBlocks.CYAN_TARDIS_WALL);
        dropSelf(DWMBlocks.GREEN_TARDIS_WALL);
        dropSelf(DWMBlocks.LIGHT_BLUE_TARDIS_WALL);
        dropSelf(DWMBlocks.LIGHT_GRAY_TARDIS_WALL);
        dropSelf(DWMBlocks.LIME_TARDIS_WALL);
        dropSelf(DWMBlocks.MAGENTA_TARDIS_WALL);
        dropSelf(DWMBlocks.ORANGE_TARDIS_WALL);
        dropSelf(DWMBlocks.PINK_TARDIS_WALL);
        dropSelf(DWMBlocks.RED_TARDIS_WALL);
        dropSelf(DWMBlocks.WHITE_TARDIS_WALL);
        dropSelf(DWMBlocks.YELLOW_TARDIS_WALL);
        dropSelf(DWMBlocks.GRAY_TARDIS_WALL);
        dropSelf(DWMBlocks.PURPLE_TARDIS_WALL);
        dropSelf(DWMBlocks.TEAL_TARDIS_WALL);

        dropSelf(DWMBlocks.BLACK_CHRONOPLASM_POWDER);
        dropSelf(DWMBlocks.BLUE_CHRONOPLASM_POWDER);
        dropSelf(DWMBlocks.BROWN_CHRONOPLASM_POWDER);
        dropSelf(DWMBlocks.CYAN_CHRONOPLASM_POWDER);
        dropSelf(DWMBlocks.GREEN_CHRONOPLASM_POWDER);
        dropSelf(DWMBlocks.LIGHT_BLUE_CHRONOPLASM_POWDER);
        dropSelf(DWMBlocks.LIGHT_GRAY_CHRONOPLASM_POWDER);
        dropSelf(DWMBlocks.LIME_CHRONOPLASM_POWDER);
        dropSelf(DWMBlocks.MAGENTA_CHRONOPLASM_POWDER);
        dropSelf(DWMBlocks.ORANGE_CHRONOPLASM_POWDER);
        dropSelf(DWMBlocks.PINK_CHRONOPLASM_POWDER);
        dropSelf(DWMBlocks.RED_CHRONOPLASM_POWDER);
        dropSelf(DWMBlocks.WHITE_CHRONOPLASM_POWDER);
        dropSelf(DWMBlocks.YELLOW_CHRONOPLASM_POWDER);
        dropSelf(DWMBlocks.GRAY_CHRONOPLASM_POWDER);
        dropSelf(DWMBlocks.PURPLE_CHRONOPLASM_POWDER);
        dropSelf(DWMBlocks.TEAL_CHRONOPLASM_POWDER);

        dropSelf(DWMBlocks.TARDIS_DOOR_BUTTON);

        dropSelf(DWMBlocks.TARDIS_CHAIR_SMALL);
        dropSelf(DWMBlocks.TARDIS_CHAIR_LARGE);
        dropSelf(DWMBlocks.DECORATIONAL_COLUMN);
        dropSelf(DWMBlocks.TARDIS_CEILING_VENT);
        dropSelf(DWMBlocks.TARDIS_GLOBE);
        dropSelf(DWMBlocks.TOYOTA_CHALKBOARD);
        add(DWMBlocks.TOYOTA_CHALKBOARD_EASEL, createDoorTable(DWMBlocks.TOYOTA_CHALKBOARD_EASEL));
        dropSelf(DWMBlocks.TARDIS_COMPACT_SCANNER);
        dropSelf(DWMBlocks.TARDIS_FULL_SCANNER);
        dropSelf(DWMBlocks.TIME_ROTOR_COLUMN);
        dropSelf(DWMBlocks.TIME_ROTOR_CROWN);

        // Unbreakable / special blocks: empty drops, excluded from strict validation if needed.
        excludeFromStrictValidation(DWMBlocks.TARDIS_BLOCK);
        excludeFromStrictValidation(DWMBlocks.TARDIS_INTERIOR_DOOR);
        excludeFromStrictValidation(DWMBlocks.SERIES_7_INTERIOR_DOOR);
        excludeFromStrictValidation(DWMBlocks.FIRST_DOCTOR_CONSOLE);
        excludeFromStrictValidation(DWMBlocks.SERIES_7_CONSOLE);
    }

    /** The root itself, plus carrot-like extra roots once ripe. */
    private LootTable.Builder createHeatrootDrops() {
        return applyExplosionDecay(DWMBlocks.HEATROOT, LootTable.lootTable()
                .withPool(LootPool.lootPool().add(LootItem.lootTableItem(DWMItems.HEATROOT)))
                .withPool(LootPool.lootPool()
                        .when(LootItemBlockStatePropertyCondition.hasBlockStateProperties(DWMBlocks.HEATROOT)
                                .setProperties(StatePropertiesPredicate.Builder.properties()
                                        .hasProperty(HeatrootBlock.AGE, HeatrootBlock.MAX_AGE)))
                        .add(LootItem.lootTableItem(DWMItems.HEATROOT).apply(
                                ApplyBonusCount.addBonusBinomialDistributionCount(fortune(), 0.5714286F, 3)))));
    }

    private LootTable.Builder createLeaflessLogDrops(Block log, Block sapling) {
        return createSingleItemTable(log).withPool(applyExplosionCondition(sapling, LootPool.lootPool()
                .add(LootItem.lootTableItem(sapling))
                .when(BonusLevelTableCondition.bonusLevelFlatChance(fortune(), LEAFLESS_LOG_SAPLING_CHANCES))));
    }

    private Holder<Enchantment> fortune() {
        return registries.lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.FORTUNE);
    }
}
