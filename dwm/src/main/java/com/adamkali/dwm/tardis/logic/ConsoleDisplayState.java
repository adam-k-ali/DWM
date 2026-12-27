package com.adamkali.dwm.tardis.logic;

import com.adamkali.dwm.tardis.data.model.TardisChameleonVariant;
import com.adamkali.dwm.tardis.data.model.TardisDataModel;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/**
 * Client-facing snapshot of console instruments (all consoles).
 * Built from {@link TardisDataModel} plus an exterior environment {@link ExteriorEnvironmentReadout.Reading}.
 */
public record ConsoleDisplayState(
        TardisChameleonVariant variant,
        boolean stabilisersEnabled,
        boolean cloaked,
        boolean doorsLocked,
        boolean lockX,
        boolean lockY,
        boolean lockZ,
        ExteriorEnvironmentReadout.Reading reading,
        int artron,
        int artronCapacity,
        RotorColour rotorColour
) {
    public ConsoleDisplayState {
        variant = variant == null ? TardisChameleonVariant.TT_CAPSULE : variant;
        reading = reading == null ? ExteriorEnvironmentReadout.Reading.none() : reading;
        artronCapacity = ArtronLogic.clampCapacity(artronCapacity);
        artron = Mth.clamp(artron, 0, artronCapacity);
        rotorColour = rotorColour == null ? RotorColour.DEFAULT : rotorColour;
    }

    /**
     * A display with the basic tank size and the default {@link RotorColour}; only the Series 7 console draws the
     * colour.
     */
    public ConsoleDisplayState(
            TardisChameleonVariant variant,
            boolean stabilisersEnabled,
            boolean cloaked,
            boolean doorsLocked,
            boolean lockX,
            boolean lockY,
            boolean lockZ,
            ExteriorEnvironmentReadout.Reading reading,
            int artron
    ) {
        this(variant, stabilisersEnabled, cloaked, doorsLocked, lockX, lockY, lockZ, reading, artron,
                ArtronLogic.CAPACITY, RotorColour.DEFAULT);
    }

    public static ConsoleDisplayState defaults() {
        return new ConsoleDisplayState(
                TardisChameleonVariant.TT_CAPSULE,
                true,
                false,
                false,
                false,
                false,
                false,
                ExteriorEnvironmentReadout.Reading.none(),
                ArtronLogic.CAPACITY
        );
    }

    public static ConsoleDisplayState from(
            @Nullable TardisDataModel model,
            ExteriorEnvironmentReadout.Reading reading
    ) {
        ExteriorEnvironmentReadout.Reading safeReading =
                reading == null ? ExteriorEnvironmentReadout.Reading.none() : reading;
        if (model == null) {
            return new ConsoleDisplayState(
                    TardisChameleonVariant.TT_CAPSULE,
                    true,
                    false,
                    false,
                    false,
                    false,
                    false,
                    safeReading,
                    ArtronLogic.CAPACITY,
                    ArtronLogic.CAPACITY,
                    RotorColour.DEFAULT
            );
        }
        return new ConsoleDisplayState(
                model.variant == null ? TardisChameleonVariant.TT_CAPSULE : model.variant,
                StabiliserLogic.isEnabled(model),
                model.cloaked,
                model.doorsLocked,
                model.lockX,
                model.lockY,
                model.lockZ,
                safeReading,
                ArtronLogic.read(model),
                ArtronLogic.capacity(model),
                RotorColour.DEFAULT
        );
    }

    /**
     * A fresh snapshot of {@code model} that keeps this one's {@link RotorColour}. The colour is not derived from
     * the model (nothing decides yet which TARDIS state turns the rotor turquoise), so a refresh must not reset it.
     */
    public ConsoleDisplayState refreshedFrom(
            @Nullable TardisDataModel model,
            ExteriorEnvironmentReadout.Reading reading
    ) {
        return from(model, reading).withRotorColour(rotorColour);
    }

    public ConsoleDisplayState withReading(ExteriorEnvironmentReadout.Reading nextReading) {
        return new ConsoleDisplayState(
                variant,
                stabilisersEnabled,
                cloaked,
                doorsLocked,
                lockX,
                lockY,
                lockZ,
                nextReading == null ? ExteriorEnvironmentReadout.Reading.none() : nextReading,
                artron,
                artronCapacity,
                rotorColour
        );
    }

    public ConsoleDisplayState withRotorColour(RotorColour nextColour) {
        return new ConsoleDisplayState(
                variant,
                stabilisersEnabled,
                cloaked,
                doorsLocked,
                lockX,
                lockY,
                lockZ,
                reading,
                artron,
                artronCapacity,
                nextColour
        );
    }

    public void write(ValueOutput output) {
        output.putString("syncedVariant", variant.getId().toString());
        output.putBoolean("syncedStabilisersEnabled", stabilisersEnabled);
        output.putBoolean("syncedCloaked", cloaked);
        output.putBoolean("syncedDoorsLocked", doorsLocked);
        output.putBoolean("syncedLockX", lockX);
        output.putBoolean("syncedLockY", lockY);
        output.putBoolean("syncedLockZ", lockZ);
        boolean noSignal = reading.noSignal();
        output.putBoolean("syncedNoSignal", noSignal);
        output.putFloat("syncedOxygen", noSignal ? 0.0F : reading.oxygen());
        output.putFloat("syncedPressure", noSignal ? 0.0F : reading.pressure());
        output.putFloat("syncedTemperature", noSignal ? 0.0F : reading.temperature());
        output.putFloat("syncedRadiation", noSignal ? 0.0F : reading.radiation());
        output.putInt("syncedArtron", artron);
        output.putInt("syncedArtronCapacity", artronCapacity);
        output.putString("rotor_colour", rotorColour.getSerializedName());
    }

    public static ConsoleDisplayState read(ValueInput input) {
        boolean noSignal = input.getBooleanOr("syncedNoSignal", true);
        ExteriorEnvironmentReadout.Reading reading = noSignal
                ? ExteriorEnvironmentReadout.Reading.none()
                : new ExteriorEnvironmentReadout.Reading(
                        false,
                        input.getFloatOr("syncedOxygen", 0.0F),
                        input.getFloatOr("syncedPressure", 0.0F),
                        input.getFloatOr("syncedTemperature", 0.0F),
                        input.getFloatOr("syncedRadiation", 0.0F)
                );
        return new ConsoleDisplayState(
                parseVariant(input.getStringOr("syncedVariant", "")),
                input.getBooleanOr("syncedStabilisersEnabled", true),
                input.getBooleanOr("syncedCloaked", false),
                input.getBooleanOr("syncedDoorsLocked", false),
                input.getBooleanOr("syncedLockX", false),
                input.getBooleanOr("syncedLockY", false),
                input.getBooleanOr("syncedLockZ", false),
                reading,
                input.getIntOr("syncedArtron", ArtronLogic.CAPACITY),
                input.getIntOr("syncedArtronCapacity", ArtronLogic.CAPACITY),
                RotorColour.fromName(input.getStringOr("rotor_colour", ""))
        );
    }

    private static TardisChameleonVariant parseVariant(String id) {
        if (id == null || id.isBlank()) {
            return TardisChameleonVariant.TT_CAPSULE;
        }
        Identifier identifier = Identifier.tryParse(id);
        if (identifier == null) {
            return TardisChameleonVariant.TT_CAPSULE;
        }
        try {
            return TardisChameleonVariant.fromId(identifier);
        } catch (IllegalArgumentException ignored) {
            return TardisChameleonVariant.TT_CAPSULE;
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ConsoleDisplayState other)) {
            return false;
        }
        return stabilisersEnabled == other.stabilisersEnabled
                && cloaked == other.cloaked
                && doorsLocked == other.doorsLocked
                && lockX == other.lockX
                && lockY == other.lockY
                && lockZ == other.lockZ
                && artron == other.artron
                && artronCapacity == other.artronCapacity
                && variant == other.variant
                && rotorColour == other.rotorColour
                && Objects.equals(reading, other.reading);
    }

    @Override
    public int hashCode() {
        return Objects.hash(
                variant, stabilisersEnabled, cloaked, doorsLocked, lockX, lockY, lockZ, reading, artron,
                artronCapacity, rotorColour);
    }
}
