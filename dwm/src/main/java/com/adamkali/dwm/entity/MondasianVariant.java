package com.adamkali.dwm.entity;

import com.adamkali.dwm.DWMReference;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;

/** Skins of the {@link MondasianEntity}: a farmer, an elder and, less often, a part-converted survivor. */
public enum MondasianVariant {
    FARMER("mondasian_1", 2),
    ELDER("mondasian_2", 2),
    PART_CONVERTED("mondasian_3", 1);

    private static final MondasianVariant[] VALUES = values();

    private final String id;
    private final int weight;
    private final Identifier textureLocation;

    MondasianVariant(String id, int weight) {
        this.id = id;
        this.weight = weight;
        this.textureLocation = Identifier.fromNamespaceAndPath(
                DWMReference.MOD_ID,
                "textures/entity/mondasian/" + id + ".png"
        );
    }

    public String getSerializedName() {
        return id;
    }

    public Identifier textureLocation() {
        return textureLocation;
    }

    public static MondasianVariant byId(String id) {
        for (MondasianVariant variant : VALUES) {
            if (variant.id.equals(id)) {
                return variant;
            }
        }
        return FARMER;
    }

    public static MondasianVariant byOrdinal(int ordinal) {
        return ordinal < 0 || ordinal >= VALUES.length ? FARMER : VALUES[ordinal];
    }

    public static MondasianVariant getRandom(RandomSource random) {
        int total = 0;
        for (MondasianVariant variant : VALUES) {
            total += variant.weight;
        }
        int roll = random.nextInt(total);
        for (MondasianVariant variant : VALUES) {
            roll -= variant.weight;
            if (roll < 0) {
                return variant;
            }
        }
        return FARMER;
    }
}
