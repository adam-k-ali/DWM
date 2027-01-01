package com.adamkali.dwm.entity;

import com.adamkali.dwm.BiomeSpawnJson;
import com.adamkali.dwm.MinecraftTestBootstrap;
import com.adamkali.dwm.item.DWMItems;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.DefaultAttributes;
import org.json.JSONArray;
import org.json.JSONObject;
import org.json.JSONTokener;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Registration, spawn policy and resources of the Frostback and the Lanternmoth. */
class MondasFaunaTest {
    private static final Path CLIENT_ASSETS = Path.of("src/client/resources/assets/dwm");
    private static final Path GENERATED = Path.of("src/main/generated");
    private static final List<String> ANIMALS = List.of("frostback", "lanternmoth");
    private static final List<EntitySpawnReason> AMBIENT =
            List.of(EntitySpawnReason.NATURAL, EntitySpawnReason.CHUNK_GENERATION);

    @BeforeAll
    static void bootstrap() {
        MinecraftTestBootstrap.ensure();
        if (DWMEntityTypes.FROSTBACK == null) {
            DWMEntityTypes.initialize();
        }
        if (DWMItems.FROSTBACK_SPAWN_EGG == null) {
            DWMItems.initialize();
        }
    }

    @Test
    void typesAndSpawnEggsAreRegistered() {
        assertRegistered(DWMEntityTypes.FROSTBACK, "frostback", MobCategory.CREATURE);
        assertRegistered(DWMEntityTypes.LANTERNMOTH, "lanternmoth", MobCategory.AMBIENT);
        assertEquals(id("frostback_spawn_egg"), BuiltInRegistries.ITEM.getKey(DWMItems.FROSTBACK_SPAWN_EGG));
        assertEquals(id("lanternmoth_spawn_egg"), BuiltInRegistries.ITEM.getKey(DWMItems.LANTERNMOTH_SPAWN_EGG));
    }

    private static void assertRegistered(EntityType<?> type, String path, MobCategory category) {
        assertEquals(id(path), BuiltInRegistries.ENTITY_TYPE.getKey(type));
        assertEquals(category, type.getCategory());
        assertTrue(DefaultAttributes.hasSupplier(type), path + " attributes");
    }

    @Test
    void wildFrostbacksNeedFrozenGroundUnderOpenSky() {
        for (EntitySpawnReason reason : AMBIENT) {
            assertTrue(MondasFaunaSpawnRules.allowsFrostback(reason, true, true), reason.name());
            assertFalse(MondasFaunaSpawnRules.allowsFrostback(reason, true, false), reason + " in a cave");
            assertFalse(MondasFaunaSpawnRules.allowsFrostback(reason, false, true), reason + " on other ground");
        }
        assertTrue(MondasFaunaSpawnRules.allowsFrostback(EntitySpawnReason.SPAWNER, true, false));
    }

    @Test
    void wildLanternmothsNeedThermalMoss() {
        for (EntitySpawnReason reason : AMBIENT) {
            assertTrue(MondasFaunaSpawnRules.allowsLanternmoth(reason, true), reason.name());
            assertFalse(MondasFaunaSpawnRules.allowsLanternmoth(reason, false), reason + " on other ground");
        }
        assertTrue(MondasFaunaSpawnRules.allowsLanternmoth(EntitySpawnReason.SPAWNER, false));
    }

    @Test
    void eachAnimalIsListedOnlyInItsOwnBiomes() throws Exception {
        assertEquals(List.of("mondas_frost_plains", "mondas_frostwood"), biomesSpawning("dwm:frostback", "creature"));
        assertEquals(List.of("mondas_thermal_caverns"), biomesSpawning("dwm:lanternmoth", "ambient"));
    }

    /** Biomes that list the mob, which must be under {@code category} and nowhere else. */
    private static List<String> biomesSpawning(String mob, String category) throws Exception {
        List<String> found = new ArrayList<>();
        try (Stream<Path> biomes = Files.list(GENERATED.resolve("data/dwm/worldgen/biome"))) {
            for (Path biome : biomes.sorted().toList()) {
                JSONObject spawners = BiomeSpawnJson.byCategory(readJson(biome));
                for (String key : spawners.keySet()) {
                    JSONArray entries = spawners.getJSONArray(key);
                    for (int i = 0; i < entries.length(); i++) {
                        if (mob.equals(entries.getJSONObject(i).getString("type"))) {
                            assertEquals(category, key, biome + " lists " + mob);
                            found.add(biome.getFileName().toString().replace(".json", ""));
                        }
                    }
                }
            }
        }
        return found;
    }

    @Test
    void frostbackDropsMuttonAndLeatherAndLanternmothNothing() throws Exception {
        Path tables = GENERATED.resolve("data/dwm/loot_table/entities");
        JSONArray pools = readJson(tables.resolve("frostback.json")).getJSONArray("pools");
        List<String> items = new ArrayList<>();
        for (int i = 0; i < pools.length(); i++) {
            items.add(pools.getJSONObject(i).getJSONArray("entries").getJSONObject(0).getString("name"));
        }
        assertEquals(List.of("minecraft:mutton", "minecraft:leather"), items);
        assertFalse(readJson(tables.resolve("lanternmoth.json")).has("pools"), "Lanternmoths drop nothing");
    }

    @Test
    void skinsMatchTheirModelAtlas() throws Exception {
        for (String model : List.of("frostback", "frostback_calf", "lanternmoth")) {
            JSONObject json = readJson(CLIENT_ASSETS.resolve("models/entity/" + model + ".json"));
            var skin = ImageIO.read(CLIENT_ASSETS.resolve(json.getString("texture").substring("dwm:".length())).toFile());
            assertEquals(json.getInt("texture_width"), skin.getWidth(), model + " skin width");
            assertEquals(json.getInt("texture_height"), skin.getHeight(), model + " skin height");
        }
    }

    /** The generated item models also guard against {@code pruneDatagenItemModels} dropping the eggs. */
    @Test
    void spawnEggsHaveTexturesAndItemModels() {
        for (String animal : ANIMALS) {
            Path texture = CLIENT_ASSETS.resolve("textures/item/" + animal + "_spawn_egg.png");
            assertTrue(Files.isRegularFile(texture), "Missing " + texture);
            Path item = GENERATED.resolve("assets/dwm/items/" + animal + "_spawn_egg.json");
            assertTrue(Files.isRegularFile(item), "Missing " + item);
        }
    }

    @Test
    void soundsAndSubtitlesExist() throws Exception {
        JSONObject sounds = readJson(Path.of("src/main/resources/assets/dwm/sounds.json"));
        JSONObject lang = readJson(GENERATED.resolve("assets/dwm/lang/en_us.json"));
        for (String animal : ANIMALS) {
            for (String event : List.of("ambient", "hurt", "death")) {
                String key = "entity." + animal + "." + event;
                assertTrue(lang.has(sounds.getJSONObject(key).getString("subtitle")), key + " subtitle");
            }
        }
        assertTrue(sounds.has("entity.frostback.step"));
    }

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath("dwm", path);
    }

    private static JSONObject readJson(Path path) throws Exception {
        try (var reader = Files.newBufferedReader(path)) {
            return new JSONObject(new JSONTokener(reader));
        }
    }
}
