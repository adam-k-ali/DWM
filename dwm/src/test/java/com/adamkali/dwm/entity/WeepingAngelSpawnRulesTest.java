package com.adamkali.dwm.entity;

import com.adamkali.dwm.MinecraftTestBootstrap;
import net.minecraft.world.entity.EntitySpawnReason;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WeepingAngelSpawnRulesTest {
    private static final int SEA_LEVEL = 63;
    private static final int DEEP = 20;
    private static final int SURFACE = 70;

    @BeforeAll
    static void bootstrap() {
        MinecraftTestBootstrap.ensure();
    }

    @Test
    void ambientSpawnsNeedACaveWithNoSkyAndDepth() {
        for (EntitySpawnReason reason : new EntitySpawnReason[] {
                EntitySpawnReason.NATURAL, EntitySpawnReason.CHUNK_GENERATION}) {
            assertTrue(WeepingAngelSpawnRules.allowsNaturalSpawn(reason, false, DEEP, SEA_LEVEL), reason.name());
            assertFalse(WeepingAngelSpawnRules.allowsNaturalSpawn(reason, true, DEEP, SEA_LEVEL), reason + " open sky");
            assertFalse(WeepingAngelSpawnRules.allowsNaturalSpawn(reason, false, SURFACE, SEA_LEVEL), reason + " surface");
        }
    }

    @Test
    void depthBoundaryIsEightBlocksBelowSeaLevel() {
        int limit = SEA_LEVEL - WeepingAngelSpawnRules.MIN_DEPTH_BELOW_SEA_LEVEL;
        assertFalse(WeepingAngelSpawnRules.allowsNaturalSpawn(EntitySpawnReason.NATURAL, false, limit, SEA_LEVEL));
        assertTrue(WeepingAngelSpawnRules.allowsNaturalSpawn(EntitySpawnReason.NATURAL, false, limit - 1, SEA_LEVEL));
    }

    @Test
    void deepButSkylitSpotsAreRefused() {
        // A ravine open to the sky is deep enough but not a cave.
        assertFalse(WeepingAngelSpawnRules.allowsNaturalSpawn(EntitySpawnReason.NATURAL, true, 30, SEA_LEVEL));
    }

    @Test
    void everyOtherReasonIsAlwaysAllowed() {
        for (EntitySpawnReason reason : EntitySpawnReason.values()) {
            if (reason == EntitySpawnReason.NATURAL || reason == EntitySpawnReason.CHUNK_GENERATION) {
                continue;
            }
            assertTrue(WeepingAngelSpawnRules.allowsNaturalSpawn(reason, true, SURFACE, SEA_LEVEL), reason.name());
        }
    }
}
