package com.adamkali.dwm.world;

import com.adamkali.dwm.DWMReference;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.Level;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MondasDimensionsTest {
    @Test
    void idsMatchContract() {
        assertEquals(id("mondas"), MondasDimensions.DIMENSION_ID);
        assertEquals(id("mondas"), DWMChunkGeneratorSettings.MONDAS.identifier());
        assertEquals(id("mondas_frost_plains"), DWMBiomeKeys.MONDAS_FROST_PLAINS.identifier());
        assertEquals(id("mondas_frostwood"), DWMBiomeKeys.MONDAS_FROSTWOOD.identifier());
        assertEquals(id("mondas_machine_fields"), DWMBiomeKeys.MONDAS_MACHINE_FIELDS.identifier());
        assertEquals(id("mondas_thermal_caverns"), DWMBiomeKeys.MONDAS_THERMAL_CAVERNS.identifier());
        assertEquals(id("is_mondas"), DWMBiomeTags.IS_MONDAS.location());
        assertEquals(id("is_mondas_surface"), DWMBiomeTags.IS_MONDAS_SURFACE.location());
    }

    @Test
    void isMondasWorld_matchesOnlyMondas() {
        assertTrue(MondasDimensions.isMondasWorld(MondasDimensions.MONDAS_WORLD_KEY));
        assertFalse(MondasDimensions.isMondasWorld(SkaroDimensions.SKARO_WORLD_KEY));
        assertFalse(MondasDimensions.isMondasWorld((Level) null));
    }

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(DWMReference.MOD_ID, path);
    }
}
