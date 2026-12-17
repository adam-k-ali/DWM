package com.adamkali.dwm.entity;

import com.adamkali.dwm.DWMReference;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;

/** Stone look of a {@link WeepingAngelEntity}. All variants share one model and one UV layout. */
public enum WeepingAngelVariant {
    LIMESTONE("limestone"),
    MOSSY("mossy"),
    SLATE("slate");

    private final String id;
    private final Identifier textureLocation;

    WeepingAngelVariant(String id) {
        this.id = id;
        this.textureLocation = Identifier.fromNamespaceAndPath(
                DWMReference.MOD_ID,
                "textures/entity/weeping_angel/" + id + ".png"
        );
    }

    public String getSerializedName() {
        return id;
    }

    public Identifier textureLocation() {
        return textureLocation;
    }

    public static WeepingAngelVariant byId(String id) {
        for (WeepingAngelVariant variant : values()) {
            if (variant.id.equals(id)) {
                return variant;
            }
        }
        return LIMESTONE;
    }

    public static WeepingAngelVariant byOrdinal(int ordinal) {
        WeepingAngelVariant[] values = values();
        if (ordinal < 0 || ordinal >= values.length) {
            return LIMESTONE;
        }
        return values[ordinal];
    }

    public static WeepingAngelVariant getRandom(RandomSource random) {
        WeepingAngelVariant[] values = values();
        return values[random.nextInt(values.length)];
    }
}
