package com.adamkali.dwm.block;

import com.adamkali.dwm.MinecraftTestBootstrap;
import com.adamkali.dwm.block.wood.WoodFamilyBlocks;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;
import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** DWM-081: Mondas ground and the Frostwood family. */
class MondasNaturalBlocksTest {
    private static final Path DATA = Path.of("src/main/generated/data");
    private static final Path CLIENT_ASSETS = Path.of("src/client/resources/assets/dwm");

    @BeforeAll
    static void bootstrap() {
        MinecraftTestBootstrap.ensure();
    }

    @Test
    void frostwoodHasEveryAshMemberExceptLeaves() {
        Set<String> expected = DWMBlocks.ASH_WOOD_FAMILY.stream()
                .filter(block -> block != DWMBlocks.ASH_LEAVES)
                .map(block -> id(block).replace("ash", "frostwood"))
                .collect(Collectors.toSet());
        Set<String> actual = DWMBlocks.FROSTWOOD_WOOD_FAMILY.stream()
                .map(MondasNaturalBlocksTest::id)
                .collect(Collectors.toSet());

        assertEquals(expected, actual);
        assertNull(DWMBlocks.FROSTWOOD.blocks().leaves());
        assertFalse(BuiltInRegistries.BLOCK.keySet().stream().anyMatch(key -> key.getPath().equals("frostwood_leaves")));
    }

    @Test
    void everyWoodMemberIsPresentExceptOptionalLeaves() throws Exception {
        for (var component : WoodFamilyBlocks.class.getRecordComponents()) {
            Object block = component.getAccessor().invoke(DWMBlocks.FROSTWOOD.blocks());
            assertEquals(component.getName().equals("leaves"), block == null, component.getName());
        }
    }

    @Test
    void frostwoodRecipesCopyAsh() throws IOException {
        assertFilesMirrorAsh(DATA.resolve("dwm/recipe"), 14, Set.of());
    }

    @Test
    void frostwoodLootCopiesAshExceptLogsDropSaplings() throws IOException {
        Path loot = DATA.resolve("dwm/loot_table/blocks");
        assertFilesMirrorAsh(loot, 16, Set.of("ash_log.json"));
        String log = Files.readString(loot.resolve("frostwood_log.json"));
        assertTrue(log.contains("\"dwm:frostwood_log\"") && log.contains("\"dwm:frostwood_sapling\""));
    }

    @Test
    void groundBlocksAreMineableAndCountAsDirt() throws IOException {
        List<Object> dirt = tag("minecraft/tags/block/dirt.json");
        for (Block block : DWMBlocks.MONDAS_GROUND) {
            assertTrue(dirt.contains("dwm:" + id(block)), "minecraft:dirt should contain " + id(block));
        }
        List<Object> shovel = tag("minecraft/tags/block/mineable/shovel.json");
        assertTrue(shovel.contains("dwm:permafrost"));
        assertTrue(shovel.contains("dwm:frozen_permafrost"));
        assertTrue(tag("minecraft/tags/block/mineable/hoe.json").contains("dwm:thermal_moss"));
    }

    @Test
    void frozenPermafrostDropsPermafrostWithoutSilkTouch() throws IOException {
        String loot = Files.readString(DATA.resolve("dwm/loot_table/blocks/frozen_permafrost.json"));
        assertTrue(loot.contains("minecraft:tool/can_silk_touch"));
        assertTrue(loot.contains("\"dwm:permafrost\""));
        assertTrue(loot.contains("\"dwm:frozen_permafrost\""));
    }

    /** Natural ground must not visibly repeat: 2-3 textures per block, each in all four turns. */
    @Test
    void groundBlockstatesMixTexturesAndTurns() throws IOException {
        for (Block block : DWMBlocks.MONDAS_GROUND) {
            JSONArray variants = new JSONObject(
                    Files.readString(CLIENT_ASSETS.resolve("blockstates/" + id(block) + ".json")))
                    .getJSONObject("variants").getJSONArray("");
            Set<String> models = new HashSet<>();
            Set<String> turned = new HashSet<>();
            for (int i = 0; i < variants.length(); i++) {
                JSONObject variant = variants.getJSONObject(i);
                models.add(variant.getString("model"));
                turned.add(variant.getString("model") + "@" + variant.optInt("y", 0));
            }
            assertTrue(models.size() >= 2 && models.size() <= 3, id(block) + " models: " + models);
            assertEquals(models.size() * 4, turned.size(), id(block) + " should use every turn of every model");
        }
    }

    private static void assertFilesMirrorAsh(Path directory, int expectedCount, Set<String> except) throws IOException {
        List<Path> ashFiles;
        try (Stream<Path> files = Files.list(directory)) {
            ashFiles = files.filter(file -> {
                String name = file.getFileName().toString();
                return name.matches("(stripped_|potted_)?ash_.*\\.json") && !name.equals("ash_leaves.json")
                        && !except.contains(name);
            }).toList();
        }
        assertEquals(expectedCount, ashFiles.size(), "Ash files in " + directory);
        for (Path ash : ashFiles) {
            Path frostwood = directory.resolve(ash.getFileName().toString().replace("ash_", "frostwood_"));
            assertTrue(Files.isRegularFile(frostwood), "Missing " + frostwood);
            JSONObject expected = new JSONObject(Files.readString(ash).replace("ash_", "frostwood_"));
            assertTrue(expected.similar(new JSONObject(Files.readString(frostwood))), frostwood + " differs from " + ash);
        }
    }

    private static List<Object> tag(String path) throws IOException {
        return new JSONObject(Files.readString(DATA.resolve(path))).getJSONArray("values").toList();
    }

    private static String id(Block block) {
        return BuiltInRegistries.BLOCK.getKey(block).getPath();
    }
}
