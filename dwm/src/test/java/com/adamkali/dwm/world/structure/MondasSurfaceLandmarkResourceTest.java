package com.adamkali.dwm.world.structure;

import com.adamkali.dwm.MinecraftTestBootstrap;
import com.adamkali.dwm.block.DWMBlocks;
import com.adamkali.dwm.entity.DalekJob;
import com.adamkali.dwm.item.DWMItems;
import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.Identifier;
import org.json.JSONArray;
import org.json.JSONObject;
import org.json.JSONTokener;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Resource contract of the small Mondas surface structures (DWM-087): homesteads and Cyberman posts. */
class MondasSurfaceLandmarkResourceTest {
    private static final Path DATA = Path.of("src/main/resources/data/dwm");
    private static final Path SETS = DATA.resolve("worldgen/structure_set");
    private static final String HOMESTEAD = "mondas_homestead";
    private static final String POST = "cyberman_post";

    private static final Map<String, Set<String>> BIOMES = Map.of(
            HOMESTEAD, Set.of("dwm:mondas_frost_plains", "dwm:mondas_frostwood"),
            POST, Set.of("dwm:mondas_machine_fields", "dwm:mondas_frost_plains"));
    private static final Map<String, List<TemplateLayout>> TEMPLATES = Map.of(
            HOMESTEAD, List.of(MondasSurfaceTemplates.cottage(), MondasSurfaceTemplates.farmstead()),
            POST, List.of(MondasSurfaceTemplates.checkpoint(), MondasSurfaceTemplates.relay()));
    private static final Map<String, String> LOOT = Map.of(
            HOMESTEAD, MondasSurfaceTemplates.HOMESTEAD_LOOT, POST, MondasSurfaceTemplates.POST_LOOT);

    @BeforeAll
    static void bootstrap() {
        MinecraftTestBootstrap.ensure();
        // Loading the registry classes registers DWM's blocks and items for the id lookups below.
        assertNotNull(DWMBlocks.STEEL_PLATING);
        assertNotNull(DWMItems.STEEL_SCRAP);
    }

    @Test
    void structuresStandOnLevelGroundInTheirListedBiomesOnly() throws IOException {
        for (String id : BIOMES.keySet()) {
            JSONObject structure = read("worldgen/structure/" + id);
            assertEquals("dwm:level_site_jigsaw", structure.getString("type"), id);
            assertTrue(structure.getInt("max_height_difference") <= 4, id);
            assertEquals("surface_structures", structure.getString("step"), id);
            assertEquals("beard_thin", structure.getString("terrain_adaptation"), id);
            assertEquals("dwm:mondas/" + id, structure.getString("start_pool"), id);
            assertEquals("#dwm:has_structure/" + id, structure.getString("biomes"), id);
            Set<Object> biomes = new HashSet<>(
                    read("tags/worldgen/biome/has_structure/" + id).getJSONArray("values").toList());
            assertEquals(BIOMES.get(id), biomes, id);
        }
    }

    /** One set for all, so no two of their buildings ever end up on top of each other. */
    @Test
    void homesteadsAreCommonerThanPostsAndFacilitiesAreRarest() throws IOException {
        JSONObject set = read("worldgen/structure_set/mondas_surface_landmarks");
        Map<String, Integer> weights = new java.util.HashMap<>();
        for (Object entry : set.getJSONArray("structures")) {
            weights.put(((JSONObject) entry).getString("structure"), ((JSONObject) entry).getInt("weight"));
        }
        assertEquals(Set.of("dwm:" + HOMESTEAD, "dwm:" + POST, "dwm:conversion_facility"), weights.keySet());
        assertTrue(weights.get("dwm:" + HOMESTEAD) > weights.get("dwm:" + POST));
        assertTrue(weights.get("dwm:" + POST) > weights.get("dwm:conversion_facility"));

        JSONObject placement = set.getJSONObject("placement");
        JSONObject refuges = read("worldgen/structure_set/mondasian_refuge").getJSONObject("placement");
        assertTrue(placement.getInt("spacing") < refuges.getInt("spacing"), "homesteads are common, refuges are rare");
        assertTrue(placement.getInt("separation") >= 6, "a conversion facility reaches six chunks from its entrance");
        Set<Integer> salts = new HashSet<>();
        try (var files = Files.list(SETS)) {
            for (Path file : files.toList()) {
                assertTrue(salts.add(readFile(file).getJSONObject("placement").getInt("salt")), file + " reuses a salt");
            }
        }
    }

    @Test
    void poolsPlaceEveryTemplateAndOnlyPostsAreGuarded() throws IOException {
        for (String id : TEMPLATES.keySet()) {
            JSONArray elements = read("worldgen/template_pool/mondas/" + id).getJSONArray("elements");
            assertEquals(TEMPLATES.get(id).size(), elements.length(), id);
            for (int i = 0; i < elements.length(); i++) {
                JSONObject element = elements.getJSONObject(i).getJSONObject("element");
                TemplateLayout layout = TEMPLATES.get(id).get(i);
                assertEquals("dwm:" + layout.path(), element.getString("location"));
                assertEquals("rigid", element.getString("projection"));
                String processors = element.getString("processors");
                if (!processors.equals("minecraft:empty")) {
                    read("worldgen/processor_list/" + Identifier.parse(processors).getPath());
                }
                if (id.equals(HOMESTEAD)) {
                    assertFalse(element.has("garrison"), "homesteads have no guards");
                } else {
                    assertGarrison(layout, element);
                }
            }
        }
    }

    /** 3 to 6 CyberMondans, each on a floor with room to stand. */
    private static void assertGarrison(TemplateLayout layout, JSONObject element) {
        assertEquals("dwm:garrisoned_single_pool_element", element.getString("element_type"));
        List<GarrisonPost> posts = new ArrayList<>();
        for (Object json : element.getJSONArray("garrison")) {
            posts.add(GarrisonPost.CODEC.parse(JsonOps.INSTANCE, JsonParser.parseString(json.toString())).getOrThrow());
        }
        assertEquals(6, posts.size(), layout.path());
        assertEquals(3, posts.stream().filter(post -> post.chance() == 1.0F).count(), layout.path());
        assertEquals(6, posts.stream().map(GarrisonPost::pos).distinct().count(), layout.path());
        for (GarrisonPost post : posts) {
            assertEquals("dwm:cybermondan", post.entity().toString());
            assertEquals(DalekJob.NONE, post.job(), "jobs are for Daleks");
            BlockPos pos = post.pos();
            assertFalse(blockAt(layout, pos.below()).isAir(), layout.path() + " has no floor at " + pos);
            assertTrue(blockAt(layout, pos).isAir() && blockAt(layout, pos.above()).isAir(),
                    layout.path() + " has no room for a guard at " + pos);
        }
    }

    private static net.minecraft.world.level.block.state.BlockState blockAt(TemplateLayout layout, BlockPos pos) {
        char symbol = layout.layers().get(pos.getY()).get(pos.getZ()).charAt(pos.getX());
        return layout.legend().get(symbol).state();
    }

    @Test
    void everyTemplateHoldsOneLootChestAndNoMobs() {
        TEMPLATES.forEach((id, layouts) -> {
            for (TemplateLayout layout : layouts) {
                CompoundTag template = layout.toNbt();
                assertTrue(template.getListOrEmpty("entities").isEmpty(), layout.path() + " must not embed mobs");
                List<String> loot = template.getListOrEmpty("blocks").compoundStream()
                        .flatMap(block -> block.getCompound("nbt").stream())
                        .filter(nbt -> nbt.getStringOr("id", "").equals("minecraft:chest"))
                        .map(nbt -> nbt.getStringOr("LootTable", ""))
                        .toList();
                assertEquals(List.of(LOOT.get(id)), loot, layout.path());
            }
        });
    }

    /** World generation doesn't join them, so a loose post here is a loose post in the world. */
    @Test
    void fencesPanesBarsAndWallsAreJoinedUp() {
        TEMPLATES.values().stream().flatMap(List::stream).forEach(layout -> {
            for (Tag tag : layout.toNbt().getListOrEmpty("palette")) {
                CompoundTag state = (CompoundTag) tag;
                String name = state.getStringOr("Name", "");
                CompoundTag sides = state.getCompoundOrEmpty("Properties");
                if (name.matches(".*_(fence|pane|bars|wall)")) {
                    assertTrue(Stream.of("north", "east", "south", "west")
                                    .anyMatch(side -> !Set.of("false", "none").contains(sides.getStringOr(side, "none"))),
                            layout.path() + " has a loose " + name);
                }
            }
        });
    }

    @Test
    void lootTablesOnlyUseRegisteredItems() throws IOException {
        for (String table : LOOT.values()) {
            JSONObject json = read("loot_table/" + Identifier.parse(table).getPath());
            assertEquals("minecraft:chest", json.getString("type"));
            JSONArray entries = json.getJSONArray("pools").getJSONObject(0).getJSONArray("entries");
            assertFalse(entries.isEmpty());
            for (Object entry : entries) {
                String item = ((JSONObject) entry).getString("name");
                assertTrue(BuiltInRegistries.ITEM.containsKey(Identifier.parse(item)), "Unregistered loot item " + item);
                assertFalse(item.equals("dwm:heatroot"), "Heatroot comes from refuge farms first");
            }
        }
    }

    private static JSONObject read(String path) throws IOException {
        return readFile(DATA.resolve(path + ".json"));
    }

    private static JSONObject readFile(Path path) throws IOException {
        try (var reader = Files.newBufferedReader(path)) {
            return new JSONObject(new JSONTokener(reader));
        }
    }
}
