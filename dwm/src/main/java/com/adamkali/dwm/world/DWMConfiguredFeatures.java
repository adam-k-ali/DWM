package com.adamkali.dwm.world;

import com.adamkali.dwm.DWMReference;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;

public final class DWMConfiguredFeatures {
    public static final ResourceKey<ConfiguredFeature<?, ?>> ASH = key("ash");
    public static final ResourceKey<ConfiguredFeature<?, ?>> DARK_ASH = key("dark_ash");
    public static final ResourceKey<ConfiguredFeature<?, ?>> CARDINAL = key("cardinal");
    public static final ResourceKey<ConfiguredFeature<?, ?>> GALLIFREY_FLOWERS = key("gallifrey_flowers");
    public static final ResourceKey<ConfiguredFeature<?, ?>> SACCHARINE_CANE = key("saccharine_cane");
    public static final ResourceKey<ConfiguredFeature<?, ?>> AZBANTIUM_ORE = key("azbantium_ore");
    public static final ResourceKey<ConfiguredFeature<?, ?>> ZEITON_ORE = key("zeiton_ore");
    public static final ResourceKey<ConfiguredFeature<?, ?>> ZEITON_ORE_OVERWORLD = key("zeiton_ore_overworld");
    public static final ResourceKey<ConfiguredFeature<?, ?>> DALEKANIUM_ORE = key("dalekanium_ore");

    public static final ResourceKey<ConfiguredFeature<?, ?>> GALLIFREY_COAL_ORE = key("gallifrey_coal_ore");
    public static final ResourceKey<ConfiguredFeature<?, ?>> GALLIFREY_COAL_ORE_BURIED = key("gallifrey_coal_ore_buried");
    public static final ResourceKey<ConfiguredFeature<?, ?>> GALLIFREY_IRON_ORE = key("gallifrey_iron_ore");
    public static final ResourceKey<ConfiguredFeature<?, ?>> GALLIFREY_IRON_ORE_SMALL = key("gallifrey_iron_ore_small");
    public static final ResourceKey<ConfiguredFeature<?, ?>> GALLIFREY_GOLD_ORE = key("gallifrey_gold_ore");
    public static final ResourceKey<ConfiguredFeature<?, ?>> GALLIFREY_GOLD_ORE_BURIED = key("gallifrey_gold_ore_buried");
    public static final ResourceKey<ConfiguredFeature<?, ?>> GALLIFREY_DIAMOND_ORE_SMALL = key("gallifrey_diamond_ore_small");
    public static final ResourceKey<ConfiguredFeature<?, ?>> GALLIFREY_DIAMOND_ORE_MEDIUM = key("gallifrey_diamond_ore_medium");
    public static final ResourceKey<ConfiguredFeature<?, ?>> GALLIFREY_DIAMOND_ORE_LARGE = key("gallifrey_diamond_ore_large");
    public static final ResourceKey<ConfiguredFeature<?, ?>> GALLIFREY_DIAMOND_ORE_BURIED = key("gallifrey_diamond_ore_buried");

    public static final ResourceKey<ConfiguredFeature<?, ?>> VARGA_PATCH = key("varga_patch");
    public static final ResourceKey<ConfiguredFeature<?, ?>> GRAVELIGHT_FUNGUS_PATCH = key("gravelight_fungus_patch");
    public static final ResourceKey<ConfiguredFeature<?, ?>> SCORCHBRIAR_PATCH = key("scorchbriar_patch");
    public static final ResourceKey<ConfiguredFeature<?, ?>> WRAITHREED = key("wraithreed");
    public static final ResourceKey<ConfiguredFeature<?, ?>> PETRIFIED_TREE = key("petrified_tree");
    public static final ResourceKey<ConfiguredFeature<?, ?>> PETRIFIED_SNAG = key("petrified_snag");
    public static final ResourceKey<ConfiguredFeature<?, ?>> FALLEN_PETRIFIED_TREE = key("fallen_petrified_tree");

    public static final ResourceKey<ConfiguredFeature<?, ?>> MONDAS_STEEL_DEBRIS = key("mondas_steel_debris");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MONDAS_THERMAL_MOSS_PATCH = key("mondas_thermal_moss_patch");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MONDAS_THERMAL_POOL = key("mondas_thermal_pool");
    public static final ResourceKey<ConfiguredFeature<?, ?>> FROSTWOOD = key("frostwood");
    public static final ResourceKey<ConfiguredFeature<?, ?>> RIMEBLOOM = key("rimebloom");
    public static final ResourceKey<ConfiguredFeature<?, ?>> FROST_LICHEN = key("frost_lichen");
    public static final ResourceKey<ConfiguredFeature<?, ?>> VENTCAP = key("ventcap");

    private static ResourceKey<ConfiguredFeature<?, ?>> key(String path) {
        return ResourceKey.create(
                Registries.CONFIGURED_FEATURE,
                Identifier.fromNamespaceAndPath(DWMReference.MOD_ID, path)
        );
    }

    private DWMConfiguredFeatures() {
    }
}
