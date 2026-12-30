package com.adamkali.dwm.guide;

import net.minecraft.util.context.ContextMap;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.item.crafting.display.ShapedCraftingRecipeDisplay;
import net.minecraft.world.item.crafting.display.ShapelessCraftingRecipeDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplay;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;

/**
 * Maps recipe display data to a 3×3 crafting grid for Field Guide previews.
 */
public final class FieldGuideRecipeGridBuilder {
    public static final int GRID_SIZE = 3;

    private FieldGuideRecipeGridBuilder() {
    }

    /**
     * One occupied grid cell. {@code options} holds every item the slot accepts (tags resolve to several).
     */
    public record GridSlot(int column, int row, List<ItemStack> options) {
        public GridSlot {
            options = List.copyOf(options);
        }
    }

    /**
     * An ingredient and how many of it the recipe needs.
     */
    public record Tally<T>(T ingredient, int count) {
    }

    public record CraftingPreview(List<GridSlot> slots, ItemStack result) {
        public static CraftingPreview empty() {
            return new CraftingPreview(List.of(), ItemStack.EMPTY);
        }
    }

    public static Optional<CraftingPreview> craftingPreview(RecipeDisplay display, ContextMap context) {
        if (display instanceof ShapedCraftingRecipeDisplay shaped) {
            return Optional.of(buildShaped(shaped.width(), shaped.height(), resolveStacks(shaped.ingredients(), context),
                    shaped.result().resolveForFirstStack(context)));
        }
        if (display instanceof ShapelessCraftingRecipeDisplay shapeless) {
            return Optional.of(buildShapeless(resolveStacks(shapeless.ingredients(), context),
                    shapeless.result().resolveForFirstStack(context)));
        }
        return Optional.empty();
    }

    /**
     * Collapses repeated ingredients into counts, keeping first-seen order.
     *
     * @param key identity used to decide that two ingredients are the same
     */
    public static <T, K> List<Tally<T>> tally(List<T> ingredients, Function<T, K> key) {
        Map<K, Tally<T>> tallies = new LinkedHashMap<>();
        for (T ingredient : ingredients) {
            tallies.merge(
                    key.apply(ingredient),
                    new Tally<>(ingredient, 1),
                    (seen, next) -> new Tally<>(seen.ingredient(), seen.count() + 1)
            );
        }
        return List.copyOf(tallies.values());
    }

    static CraftingPreview buildShaped(int width, int height, List<List<ItemStack>> ingredients, ItemStack result) {
        List<GridSlot> slots = new ArrayList<>();
        for (int index = 0; index < ingredients.size(); index++) {
            List<ItemStack> options = ingredients.get(index);
            if (options.isEmpty()) {
                continue;
            }
            addShapedSlot(slots, width, height, index, options);
        }
        return new CraftingPreview(slots, result);
    }

    static CraftingPreview buildShapeless(List<List<ItemStack>> ingredients, ItemStack result) {
        List<GridSlot> slots = new ArrayList<>();
        int slot = 0;
        for (List<ItemStack> options : ingredients) {
            if (options.isEmpty()) {
                continue;
            }
            addShapelessSlot(slots, slot, options);
            slot++;
            if (slot >= GRID_SIZE * GRID_SIZE) {
                break;
            }
        }
        return new CraftingPreview(slots, result);
    }

    /**
     * Maps occupied shaped-crafting indices to grid coordinates without requiring bound item stacks.
     */
    static List<GridSlot> shapedSlotLayout(int width, int height, java.util.function.IntPredicate occupied) {
        List<GridSlot> slots = new ArrayList<>();
        for (int index = 0; index < width * height; index++) {
            if (!occupied.test(index)) {
                continue;
            }
            addShapedSlot(slots, width, height, index, List.of());
        }
        return slots;
    }

    /**
     * Maps shapeless ingredient count to left-to-right grid coordinates without requiring bound item stacks.
     */
    static List<GridSlot> shapelessSlotLayout(int ingredientCount) {
        List<GridSlot> slots = new ArrayList<>();
        for (int slot = 0; slot < ingredientCount && slot < GRID_SIZE * GRID_SIZE; slot++) {
            addShapelessSlot(slots, slot, List.of());
        }
        return slots;
    }

    private static void addShapedSlot(List<GridSlot> slots, int width, int height, int index, List<ItemStack> options) {
        int column = index % width;
        int row = index / width;
        if (row >= height) {
            return;
        }
        slots.add(new GridSlot(column, row, options));
    }

    private static void addShapelessSlot(List<GridSlot> slots, int slotIndex, List<ItemStack> options) {
        slots.add(new GridSlot(slotIndex % GRID_SIZE, slotIndex / GRID_SIZE, options));
    }

    private static List<List<ItemStack>> resolveStacks(List<SlotDisplay> ingredients, ContextMap context) {
        return ingredients.stream().map(display -> options(display, context)).toList();
    }

    /**
     * Every non-empty stack a slot accepts; empty when the slot is unused.
     */
    public static List<ItemStack> options(SlotDisplay display, ContextMap context) {
        return display.resolveForStacks(context).stream().filter(stack -> !stack.isEmpty()).toList();
    }
}
