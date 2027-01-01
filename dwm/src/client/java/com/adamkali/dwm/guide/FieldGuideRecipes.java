package com.adamkali.dwm.guide;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.Util;
import net.minecraft.util.context.ContextMap;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.display.FurnaceRecipeDisplay;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.item.crafting.display.ShapedCraftingRecipeDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplayContext;
import net.minecraft.world.item.crafting.display.StonecutterRecipeDisplay;
import org.jetbrains.annotations.Nullable;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Reads recipes for the Field Guide from the integrated server. Everything here is empty in multiplayer, where
 * the client does not know recipe ids.
 */
@Environment(EnvType.CLIENT)
public final class FieldGuideRecipes {
    private static final long OPTION_CYCLE_MS = 1000L;

    private static WeakReference<RecipeManager> cachedManager = new WeakReference<>(null);
    private static final Map<Identifier, Optional<View>> VIEWS = new HashMap<>();
    private static @Nullable Map<Item, Identifier> recipeByResult;

    private FieldGuideRecipes() {
    }

    public enum Station {
        CRAFTING("dwm.guide.recipe.crafting"),
        SMELTING("dwm.guide.recipe.smelting"),
        STONECUTTING("dwm.guide.recipe.stonecutting");

        private final String labelKey;

        Station(String labelKey) {
            this.labelKey = labelKey;
        }

        public Component label() {
            return Component.translatable(labelKey);
        }
    }

    /**
     * An ingredient, the items that satisfy it, and how many the recipe needs.
     */
    public record Ingredient(List<ItemStack> options, int needed) {
        /** The item to show now; ingredients that accept several items cycle through them. */
        public ItemStack shown() {
            return FieldGuideRecipes.shown(options);
        }

        public int have(Inventory inventory) {
            int count = 0;
            for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
                ItemStack held = inventory.getItem(slot);
                if (!held.isEmpty() && options.stream().anyMatch(option -> option.getItem() == held.getItem())) {
                    count += held.getCount();
                }
            }
            return count;
        }
    }

    /**
     * A recipe laid out for drawing. Smelting and stonecutting put their input in the middle of the grid.
     */
    public record View(
            Station station,
            boolean shaped,
            List<FieldGuideRecipeGridBuilder.GridSlot> slots,
            List<Ingredient> ingredients,
            ItemStack result
    ) {
    }

    public static List<Station> availableStations(FieldGuidePage page) {
        List<Station> stations = new ArrayList<>(3);
        if (!page.craftingRecipes().isEmpty()) {
            stations.add(Station.CRAFTING);
        }
        if (page.smeltingRecipe() != null) {
            stations.add(Station.SMELTING);
        }
        if (page.stonecuttingRecipe() != null) {
            stations.add(Station.STONECUTTING);
        }
        return stations;
    }

    public static ItemStack shown(List<ItemStack> options) {
        if (options.isEmpty()) {
            return ItemStack.EMPTY;
        }
        return options.get((int) (Util.getMillis() / OPTION_CYCLE_MS % options.size()));
    }

    public static Optional<View> view(Minecraft client, Identifier recipeId) {
        RecipeManager manager = manager(client);
        if (manager == null) {
            return Optional.empty();
        }
        Optional<View> cached = VIEWS.get(recipeId);
        if (cached == null) {
            cached = manager.byKey(ResourceKey.create(Registries.RECIPE, recipeId))
                    .flatMap(holder -> view(holder, displayContext(client)));
            VIEWS.put(recipeId, cached);
        }
        return cached;
    }

    /** Item id of the recipe's result, or the recipe id itself when the recipe cannot be read. */
    public static Identifier resultId(Minecraft client, Identifier recipeId) {
        return view(client, recipeId)
                .map(view -> BuiltInRegistries.ITEM.getKey(view.result().getItem()))
                .orElse(recipeId);
    }

    /**
     * The recipe that best explains how to get an item: one named after the item, then smelting, then the
     * shortest id.
     */
    public static @Nullable Identifier recipeFor(Minecraft client, Item item) {
        RecipeManager manager = manager(client);
        if (manager == null) {
            return null;
        }
        if (recipeByResult == null) {
            recipeByResult = indexByResult(manager, displayContext(client));
        }
        return recipeByResult.get(item);
    }

    private static @Nullable RecipeManager manager(Minecraft client) {
        RecipeManager manager = client.getSingleplayerServer() == null
                ? null
                : client.getSingleplayerServer().getRecipeManager();
        // A new manager means a new world or a /reload.
        if (cachedManager.get() != manager) {
            cachedManager = new WeakReference<>(manager);
            VIEWS.clear();
            recipeByResult = null;
        }
        return manager;
    }

    private static Map<Item, Identifier> indexByResult(RecipeManager manager, ContextMap context) {
        record Candidate(Identifier id, Station station, Item result) {
            int rank() {
                if (id.equals(BuiltInRegistries.ITEM.getKey(result))) {
                    return 0;
                }
                return station == Station.SMELTING ? 1 : 2;
            }
        }
        List<Candidate> candidates = new ArrayList<>();
        for (RecipeHolder<?> holder : manager.getRecipes()) {
            view(holder, context).ifPresent(view ->
                    candidates.add(new Candidate(holder.id().identifier(), view.station(), view.result().getItem())));
        }
        candidates.sort(Comparator.comparingInt(Candidate::rank)
                .thenComparingInt(candidate -> candidate.id().toString().length())
                .thenComparing(candidate -> candidate.id().toString()));
        Map<Item, Identifier> index = new HashMap<>();
        for (Candidate candidate : candidates) {
            index.putIfAbsent(candidate.result(), candidate.id());
        }
        return index;
    }

    private static Optional<View> view(RecipeHolder<?> holder, ContextMap context) {
        for (RecipeDisplay display : holder.value().display()) {
            // Blasting, smoking and campfire recipes share the furnace display.
            if (display instanceof FurnaceRecipeDisplay && holder.value().getType() != RecipeType.SMELTING) {
                continue;
            }
            Optional<View> view = view(display, context);
            if (view.isPresent()) {
                return view;
            }
        }
        return Optional.empty();
    }

    private static Optional<View> view(RecipeDisplay display, ContextMap context) {
        if (display instanceof FurnaceRecipeDisplay furnace) {
            return single(
                    Station.SMELTING,
                    FieldGuideRecipeGridBuilder.options(furnace.ingredient(), context),
                    furnace.result().resolveForFirstStack(context)
            );
        }
        if (display instanceof StonecutterRecipeDisplay stonecutter) {
            return single(
                    Station.STONECUTTING,
                    FieldGuideRecipeGridBuilder.options(stonecutter.input(), context),
                    stonecutter.result().resolveForFirstStack(context)
            );
        }
        return FieldGuideRecipeGridBuilder.craftingPreview(display, context).flatMap(preview -> build(
                Station.CRAFTING,
                display instanceof ShapedCraftingRecipeDisplay,
                preview.slots(),
                preview.result()
        ));
    }

    private static Optional<View> single(Station station, List<ItemStack> input, ItemStack result) {
        if (input.isEmpty()) {
            return Optional.empty();
        }
        return build(station, false, List.of(new FieldGuideRecipeGridBuilder.GridSlot(1, 1, input)), result);
    }

    private static Optional<View> build(
            Station station,
            boolean shaped,
            List<FieldGuideRecipeGridBuilder.GridSlot> slots,
            ItemStack result
    ) {
        if (slots.isEmpty() || result.isEmpty()) {
            return Optional.empty();
        }
        List<Ingredient> ingredients = FieldGuideRecipeGridBuilder.tally(
                slots.stream().map(FieldGuideRecipeGridBuilder.GridSlot::options).toList(),
                options -> options.stream().map(ItemStack::getItem).toList()
        ).stream().map(tally -> new Ingredient(tally.ingredient(), tally.count())).toList();
        return Optional.of(new View(station, shaped, slots, ingredients, result));
    }

    private static ContextMap displayContext(Minecraft client) {
        if (client.level != null) {
            return SlotDisplayContext.fromLevel(client.level);
        }
        return ContextMap.builder().buildAndValidate(SlotDisplayContext.CONTEXT);
    }
}
