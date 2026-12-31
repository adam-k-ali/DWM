package com.adamkali.dwm.world.structure;

import org.json.JSONObject;
import org.json.JSONTokener;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Worldgen data of the refuge, and the rules other Mondas structures must follow around it. */
class MondasianRefugeResourceTest {
    private static final Path WORLDGEN = Path.of("src/main/resources/data/dwm/worldgen");
    private static final Path STRUCTURE_SETS = WORLDGEN.resolve("structure_set");
    /** Structures with Cybermen in them, planned in DWM-087 and DWM-089. */
    private static final Set<String> CYBERMAN_STRUCTURES = Set.of("dwm:cyberman_post", "dwm:conversion_facility");
    /** The cavern reaches 26 blocks out and a facility is large, so half this distance would already be too close. */
    private static final int MIN_EXCLUSION_CHUNKS = 8;

    @Test
    void generatesOnlyInTheThermalCavernsAfterFeaturesAndWithoutMonsters() throws IOException {
        JSONObject structure = read(WORLDGEN.resolve("structure/mondasian_refuge.json"));
        assertEquals("dwm:mondasian_refuge", structure.getString("type"));
        assertEquals("#dwm:has_structure/mondasian_refuge", structure.getString("biomes"));
        assertEquals("top_layer_modification", structure.getString("step"));
        JSONObject monsters = structure.getJSONObject("spawn_overrides").getJSONObject("monster");
        assertEquals("full", monsters.getString("bounding_box"));
        assertEquals(0, monsters.getJSONArray("spawns").length(), "no Cybermen may spawn in a refuge");

        JSONObject biomes = read(Path.of("src/main/resources/data/dwm/tags/worldgen/biome/has_structure/mondasian_refuge.json"));
        assertEquals(List.of("dwm:mondas_thermal_caverns"), biomes.getJSONArray("values").toList());
    }

    @Test
    void isRare() throws IOException {
        JSONObject set = read(STRUCTURE_SETS.resolve("mondasian_refuge.json"));
        assertEquals("dwm:mondasian_refuge", set.getJSONArray("structures").getJSONObject(0).getString("structure"));
        JSONObject placement = set.getJSONObject("placement");
        assertTrue(placement.getInt("spacing") >= 24);
        assertTrue(placement.getInt("separation") < placement.getInt("spacing"));
    }

    /** Fails as soon as a Cyberman structure is added without an exclusion zone round the refuges. */
    @Test
    void cybermanStructuresKeepAwayFromRefuges() throws IOException {
        try (var files = Files.list(STRUCTURE_SETS)) {
            for (Path file : files.filter(path -> path.toString().endsWith(".json")).toList()) {
                JSONObject set = read(file);
                boolean cybermen = CYBERMAN_STRUCTURES.stream()
                        .anyMatch(set.getJSONArray("structures").toString()::contains);
                if (!cybermen) {
                    continue;
                }
                JSONObject zone = set.getJSONObject("placement").optJSONObject("exclusion_zone");
                assertNotNull(zone, file.getFileName() + " needs an exclusion_zone round dwm:mondasian_refuge");
                assertEquals("dwm:mondasian_refuge", zone.getString("other_set"), file.getFileName().toString());
                assertTrue(zone.getInt("chunk_count") >= MIN_EXCLUSION_CHUNKS, file.getFileName().toString());
            }
        }
    }

    @Test
    void noBiomeSpawnsMondasians() throws IOException {
        try (var biomes = Files.list(Path.of("src/main/generated/data/dwm/worldgen/biome"))) {
            for (Path biome : biomes.filter(path -> path.toString().endsWith(".json")).toList()) {
                assertFalse(Files.readString(biome).contains("dwm:mondasian\""), biome.getFileName().toString());
            }
        }
    }

    private static JSONObject read(Path path) throws IOException {
        try (var reader = Files.newBufferedReader(path)) {
            return new JSONObject(new JSONTokener(reader));
        }
    }
}
