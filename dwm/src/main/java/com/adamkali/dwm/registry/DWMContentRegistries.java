package com.adamkali.dwm.registry;

import java.util.LinkedHashMap;
import java.util.Map;
import net.fabricmc.fabric.api.item.v1.BlockTransformerHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProvider;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;

/**
 * Single seam for the vanilla behaviour hooks DWM uses for stripping and composting.
 *
 * <p>Fabric API removed {@code StrippableBlockRegistry} and {@code CompostableRegistry} in its
 * Minecraft 26.3 line. Vanilla now models both as data:
 *
 * <ul>
 *   <li><b>Composting</b> is the {@code COMPOSTABLE} item component, set when the item is created,
 *       referencing one of vanilla's {@code compostable/*} int providers.
 *   <li><b>Stripping</b> is the {@code BLOCK_TRANSFORMER} registry: the axe's transformer is the single
 *       {@code minecraft:axe} entry, which Fabric API's {@code BlockTransformerHelper} extends when the data loads.
 * </ul>
 */
public final class DWMContentRegistries {
    private static final Map<Block, Block> STRIPPABLES = new LinkedHashMap<>();

    private DWMContentRegistries() {
    }

    /** Lets an axe turn {@code from} into {@code stripped}, keeping the block's properties (its axis). */
    public static void strippable(Block from, Block stripped) {
        STRIPPABLES.put(from, stripped);
        BlockTransformerHelper.registerStripping(from, stripped);
    }

    /** The registered strip pairs, in registration order (test and diagnostics seam). */
    public static Map<Block, Block> strippables() {
        return Map.copyOf(STRIPPABLES);
    }

    /** Makes the item compostable with the given chance (0–1) of raising the composter level. */
    public static Item.Properties compostable(Item.Properties properties, float chance) {
        return properties.compostable(compostLayers(chance));
    }

    /**
     * Maps a compost chance onto vanilla's fixed compost tiers.
     *
     * @throws IllegalArgumentException when the chance is not one of vanilla's tiers
     */
    static ResourceKey<ContextIntProvider> compostLayers(float chance) {
        if (chance == 0.30F) {
            return ContextIntProviders.COMPOSTABLE_LOW;
        }
        if (chance == 0.50F) {
            return ContextIntProviders.COMPOSTABLE_LOW_MEDIUM;
        }
        if (chance == 0.65F) {
            return ContextIntProviders.COMPOSTABLE_MEDIUM;
        }
        if (chance == 0.85F) {
            return ContextIntProviders.COMPOSTABLE_MEDIUM_HIGH;
        }
        if (chance == 1.0F) {
            return ContextIntProviders.COMPOSTABLE_ALWAYS_ADD_ONE;
        }
        throw new IllegalArgumentException("No vanilla compost tier for chance " + chance);
    }

    /** Compost chance for DWM block items, by block id path. */
    public static Float blockItemCompostChance(String path) {
        return BLOCK_ITEM_COMPOST.get(path);
    }

    private static final Map<String, Float> BLOCK_ITEM_COMPOST = Map.of(
            "flower_of_remembrance", 0.65F,
            "moonlight_bloom", 0.65F,
            "saccharine_cane", 0.50F,
            "scorchbriar", 0.30F,
            "gravelight_fungus", 0.50F,
            "wraithreed", 0.50F,
            "rimebloom", 0.65F,
            "frost_lichen", 0.50F,
            "ventcap", 0.65F
    );
}
