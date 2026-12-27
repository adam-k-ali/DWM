package com.adamkali.dwm.tardis.logic;

import com.adamkali.dwm.item.DWMItems;
import com.adamkali.dwm.tardis.data.model.TardisDataModel;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * Single persisted artron tank: missing/null Gson means full; found Type 40s start low.
 * Holds {@link #CAPACITY}, plus {@link #CAPACITOR_BONUS} for each fitted Artron Capacitor.
 */
public final class ArtronLogic {
    /** Tank size with no Artron Capacitors fitted; see {@link #capacity(TardisDataModel)}. */
    public static final int CAPACITY = 500;
    public static final int CAPACITOR_BONUS = 250;
    public static final int MAX_CAPACITORS = 2;
    public static final int MAX_CAPACITY = CAPACITY + MAX_CAPACITORS * CAPACITOR_BONUS;
    public static final int FOUND_START = 30;
    public static final int FILL_AMOUNT = 25;
    public static final int CELL_FILL_AMOUNT = 250;
    public static final int SAME_WORLD_COST = 10;
    public static final int DIMENSION_CHANGE_COST = 30;

    public static final String ARTRON_KEY = "dwm.console.artron";
    public static final String ARTRON_EMPTY_KEY = "dwm.console.artron_empty";
    public static final String ARTRON_FULL_KEY = "dwm.console.artron_full";
    public static final String ARTRON_USE_CRYSTALS_KEY = "dwm.console.artron_use_crystals";
    public static final String NOT_ENOUGH_KEY = "dwm.console.not_enough_artron";
    public static final String CAPACITOR_FITTED_KEY = "dwm.console.capacitor_fitted";
    public static final String CAPACITOR_LIMIT_KEY = "dwm.console.capacitor_limit";

    private ArtronLogic() {
    }

    /**
     * {@code null} model or missing Gson field means a full tank (legacy worlds / unset).
     */
    public static int read(@Nullable TardisDataModel model) {
        if (model == null || model.artron == null) {
            return capacity(model);
        }
        return Mth.clamp(model.artron, 0, capacity(model));
    }

    /** Fitted Artron Capacitors, 0 to {@link #MAX_CAPACITORS}. Missing Gson field (older saves) means none. */
    public static int capacitors(@Nullable TardisDataModel model) {
        if (model == null || model.artronCapacitors == null) {
            return 0;
        }
        return Mth.clamp(model.artronCapacitors, 0, MAX_CAPACITORS);
    }

    /** Tank size of {@code model}, including its fitted Artron Capacitors. */
    public static int capacity(@Nullable TardisDataModel model) {
        return capacityFor(capacitors(model));
    }

    public static int capacityFor(int capacitors) {
        return CAPACITY + Mth.clamp(capacitors, 0, MAX_CAPACITORS) * CAPACITOR_BONUS;
    }

    /** Tank size received from the network or a save, limited to sizes a tank can have. */
    public static int clampCapacity(int capacity) {
        return Mth.clamp(capacity, CAPACITY, MAX_CAPACITY);
    }

    /**
     * Fits one Artron Capacitor. The new space arrives empty, so the artron in the tank does not change.
     *
     * @return {@code false} when there is no model or it already has {@link #MAX_CAPACITORS}
     */
    public static boolean tryFitCapacitor(@Nullable TardisDataModel model) {
        int fitted = capacitors(model);
        if (model == null || fitted >= MAX_CAPACITORS) {
            return false;
        }
        // Read before growing the tank: a missing artron field means full, which must not fill the new space.
        int artron = read(model);
        model.artronCapacitors = fitted + 1;
        write(model, artron);
        return true;
    }

    public static float needle(@Nullable TardisDataModel model) {
        return needleFrom(read(model), capacity(model));
    }

    public static float needleFrom(int artron, int capacity) {
        return capacity <= 0 ? 0.0F : Mth.clamp(artron, 0, capacity) / (float) capacity;
    }

    public static int percent(int artron, int capacity) {
        return Math.round(needleFrom(artron, capacity) * 100.0F);
    }

    public static Component reservesMessage(@Nullable TardisDataModel model) {
        return reservesMessage(read(model), capacity(model));
    }

    public static Component reservesMessage(int artron, int capacity) {
        if (artron <= 0) {
            return Component.translatable(ARTRON_EMPTY_KEY);
        }
        return Component.translatable(ARTRON_KEY, percent(artron, capacity));
    }

    public static String spendRefuseKey(int artron) {
        return artron <= 0 ? ARTRON_EMPTY_KEY : NOT_ENOUGH_KEY;
    }

    public static String spendRefuseKey(@Nullable TardisDataModel model) {
        return spendRefuseKey(read(model));
    }

    /**
     * Same-world hops cost {@link #SAME_WORLD_COST}; a proven dimension change costs
     * {@link #DIMENSION_CHANGE_COST}. Blank or missing ids cannot prove a change.
     */
    public static int cost(@Nullable String originDimension, @Nullable String destinationDimension) {
        if (originDimension == null || originDimension.isBlank()
                || destinationDimension == null || destinationDimension.isBlank()) {
            return SAME_WORLD_COST;
        }
        return originDimension.equals(destinationDimension) ? SAME_WORLD_COST : DIMENSION_CHANGE_COST;
    }

    /**
     * Creative ({@code instabuild}) always succeeds without deducting.
     * Otherwise deducts {@code cost} when the tank can afford it.
     */
    public static boolean trySpend(@Nullable TardisDataModel model, int cost, boolean instabuild) {
        if (instabuild) {
            return true;
        }
        if (model == null || cost < 0) {
            return false;
        }
        int current = read(model);
        if (current < cost) {
            return false;
        }
        write(model, current - cost);
        return true;
    }

    /**
     * Returns {@code amount} artron to the tank, clamped to the tank size, and marks the model
     * changed. A {@code null} model or a non-positive amount is a no-op.
     */
    public static void refund(@Nullable TardisDataModel model, int amount) {
        if (model == null || amount <= 0) {
            return;
        }
        write(model, (int) Math.min((long) capacity(model), (long) read(model) + amount));
    }

    /**
     * Found Type 40 starting reserve (three local hops).
     */
    public static void applyFoundStart(@Nullable TardisDataModel model) {
        if (model == null) {
            return;
        }
        write(model, FOUND_START);
    }

    public static FillResult tryFill(
            @Nullable TardisDataModel model,
            @Nullable ItemStack stack,
            boolean instabuild
    ) {
        FillResult result = tryFill(model, classify(stack));
        if (result == FillResult.FILLED && !instabuild && stack != null) {
            stack.shrink(1);
        }
        return result;
    }

    public static FillResult tryFill(@Nullable TardisDataModel model, HeldFuel held) {
        if (model == null) {
            return FillResult.READ;
        }
        if (held == HeldFuel.POWDER) {
            return FillResult.POWDER_HINT;
        }
        int amount = switch (held) {
            case CRYSTALS -> FILL_AMOUNT;
            case CELL -> CELL_FILL_AMOUNT;
            case NONE, POWDER -> 0;
        };
        if (amount == 0) {
            return FillResult.READ;
        }
        int current = read(model);
        int capacity = capacity(model);
        if (current >= capacity) {
            return FillResult.ALREADY_FULL;
        }
        write(model, Math.min(capacity, current + amount));
        return FillResult.FILLED;
    }

    public static HeldFuel classify(@Nullable ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return HeldFuel.NONE;
        }
        if (stack.getItem() == DWMItems.ZEITON_POWDER) {
            return HeldFuel.POWDER;
        }
        if (stack.getItem() == DWMItems.ZEITON_CRYSTALS) {
            return HeldFuel.CRYSTALS;
        }
        if (stack.getItem() == DWMItems.ARTRON_CELL) {
            return HeldFuel.CELL;
        }
        return HeldFuel.NONE;
    }

    private static void write(TardisDataModel model, int artron) {
        model.artron = Mth.clamp(artron, 0, capacity(model));
        model.setChanged();
    }

    public enum HeldFuel {
        NONE,
        POWDER,
        CRYSTALS,
        CELL
    }

    public enum FillResult {
        READ,
        POWDER_HINT,
        ALREADY_FULL,
        FILLED
    }
}
