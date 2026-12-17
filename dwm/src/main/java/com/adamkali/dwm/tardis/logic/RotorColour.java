package com.adamkali.dwm.tardis.logic;

import java.util.Locale;
import net.minecraft.util.StringRepresentable;

/**
 * Colour of a Toyota/Series 7 time rotor. Plain data, stored by name: nothing in the mod decides yet which
 * TARDIS state turns the rotor {@link #TURQUOISE}, so everything defaults to {@link #ORANGE} and callers set
 * the colour explicitly.
 */
public enum RotorColour implements StringRepresentable {
    ORANGE,
    TURQUOISE;

    public static final RotorColour DEFAULT = ORANGE;

    @Override
    public String getSerializedName() {
        return name().toLowerCase(Locale.ROOT);
    }

    /** Parses a stored name; anything unknown (damaged or future save) falls back to {@link #DEFAULT}. */
    public static RotorColour fromName(String name) {
        for (RotorColour colour : values()) {
            if (colour.getSerializedName().equals(name)) {
                return colour;
            }
        }
        return DEFAULT;
    }
}
