package com.adamkali.dwm.block;

import com.adamkali.dwm.MinecraftTestBootstrap;
import com.adamkali.dwm.block.plant.HeatrootBlock;
import com.adamkali.dwm.block.wood.DarkGrowingSaplingBlock;
import com.adamkali.dwm.item.DWMItems;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;
import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** DWM-084: Mondas plants, the Heatroot crop and where they generate. */
class MondasPlantsTest {
    private static final Path DATA = Path.of("src/main/generated/data");
    private static final Path ITEMS = Path.of("src/main/generated/assets/dwm/items");

    @BeforeAll
    static void bootstrap() {
        MinecraftTestBootstrap.ensure();
    }

    @Test
    void plantsAreRegisteredWithItems() {
        assertEquals(List.of("rimebloom", "frost_lichen", "ventcap"),
                DWMBlocks.MONDAS_PLANTS.stream().map(MondasPlantsTest::id).toList());
        for (Block plant : DWMBlocks.MONDAS_PLANTS) {
            assertEquals(plant, Block.byItem(plant.asItem()));
            assertTrue(Files.isRegularFile(ITEMS.resolve(id(plant) + ".json")), "item model for " + id(plant));
        }
        assertTrue(Files.isRegularFile(ITEMS.resolve("heatroot.json")), "item model for heatroot");
        assertEquals(10, DWMBlocks.VENTCAP.defaultBlockState().getLightEmission());
    }

    @Test
    void heatrootIsItsOwnSeed() {
        HeatrootBlock crop = assertInstanceOf(HeatrootBlock.class, DWMBlocks.HEATROOT);
        assertEquals(3, crop.getMaxAge());
        assertEquals(DWMItems.HEATROOT, crop.asItem());
    }

    @Test
    void onlyFrostwoodSaplingsIgnoreLight() {
        assertInstanceOf(DarkGrowingSaplingBlock.class, DWMBlocks.FROSTWOOD_SAPLING);
        assertFalse(DWMBlocks.ASH_SAPLING instanceof DarkGrowingSaplingBlock);
    }

    @Test
    void biomesGetOnlyTheirDocumentedPlants() throws IOException {
        Map<String, List<String>> expected = Map.of(
                "mondas_frost_plains", List.of("rimebloom_patch", "frost_lichen_patch"),
                "mondas_frostwood", List.of("frostwood_trees", "rimebloom_patch"),
                "mondas_machine_fields", List.of(),
                "mondas_thermal_caverns", List.of("ventcap_patch")
        );
        for (var entry : expected.entrySet()) {
            String biome = Files.readString(DATA.resolve("dwm/worldgen/biome/" + entry.getKey() + ".json"));
            for (String feature : List.of("frostwood_trees", "rimebloom_patch", "frost_lichen_patch", "ventcap_patch")) {
                assertEquals(entry.getValue().contains(feature), biome.contains("\"dwm:" + feature + "\""),
                        entry.getKey() + " / " + feature);
            }
            assertFalse(biome.contains("heatroot"), "Heatroot only comes from refuge farms");
        }
    }

    /** The biome check must run on the final position, or patches leak over biome borders. */
    @Test
    void patchesCheckTheBiomeLast() throws IOException {
        for (String patch : List.of("rimebloom_patch", "frost_lichen_patch", "ventcap_patch")) {
            JSONArray placement = json("dwm/worldgen/placed_feature/" + patch + ".json").getJSONArray("placement");
            assertEquals("minecraft:biome", placement.getJSONObject(placement.length() - 1).getString("type"), patch);
        }
    }

    @Test
    void tagsAndRecipeFollowContract() throws IOException {
        assertTrue(tag("small_flowers").contains("dwm:rimebloom"));
        assertTrue(tag("flowers").contains("dwm:rimebloom"));
        assertTrue(tag("flower_pots").contains("dwm:potted_rimebloom"));
        assertTrue(tag("crops").contains("dwm:heatroot"));
        JSONObject dye = json("dwm/recipe/light_blue_dye_from_rimebloom.json");
        assertEquals("minecraft:light_blue_dye", dye.getJSONObject("result").getString("id"));
        assertEquals(List.of("dwm:rimebloom"), dye.getJSONArray("ingredients").toList());
    }

    private static List<Object> tag(String name) throws IOException {
        return json("minecraft/tags/block/" + name + ".json").getJSONArray("values").toList();
    }

    private static JSONObject json(String path) throws IOException {
        return new JSONObject(Files.readString(DATA.resolve(path)));
    }

    private static String id(Block block) {
        return BuiltInRegistries.BLOCK.getKey(block).getPath();
    }
}
