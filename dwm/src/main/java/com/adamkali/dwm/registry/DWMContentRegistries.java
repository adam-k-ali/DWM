package com.adamkali.dwm.registry;

import net.fabricmc.fabric.api.registry.CompostableRegistry;
import net.fabricmc.fabric.api.registry.StrippableBlockRegistry;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;

/**
 * Single seam for the Fabric content registries DWM uses to hook into vanilla block/item behaviour.
 *
 * <p>Fabric API removed {@code StrippableBlockRegistry} and {@code CompostableRegistry} in its
 * Minecraft 26.3 line (vanilla now models compostables through {@code Item.Properties#compostable}
 * and axe stripping through a block-transformer data component). Every DWM call site goes through
 * here so that upgrade touches this file rather than the block and wood-family registration code.
 */
public final class DWMContentRegistries {
    private DWMContentRegistries() {
    }

    /** Lets an axe turn {@code from} into {@code stripped}, keeping its axis/properties. */
    public static void strippable(Block from, Block stripped) {
        StrippableBlockRegistry.register(from, stripped);
    }

    /** Makes {@code item} compostable with the given chance (0–1) of raising the composter level. */
    public static void compostable(ItemLike item, float chance) {
        CompostableRegistry.INSTANCE.add(item, chance);
    }

    /** Convenience for the common block-item case. */
    public static void compostable(Block block, float chance) {
        compostable(block.asItem(), chance);
    }
}
