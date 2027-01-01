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
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.JigsawBlock;
import net.minecraft.world.level.block.state.BlockState;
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
import java.util.TreeMap;
import java.util.function.Function;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Resource contract of the conversion facility (DWM-089). */
class ConversionFacilityResourceTest {
    private static final Path DATA = Path.of("src/main/resources/data/dwm");
    private static final String POOLS = "worldgen/template_pool/mondas/conversion_facility";
    private static Map<String, TemplateLayout> layouts;

    /** One connector of a template: where it is, and the pool it opens onto (empty for the way in). */
    private record Connector(BlockPos pos, String orientation, String pool) {
    }

    @BeforeAll
    static void bootstrap() {
        MinecraftTestBootstrap.ensure();
        // Loading the registry classes registers DWM's blocks and items for the id lookups below.
        assertNotNull(DWMBlocks.STEEL_PLATING);
        assertNotNull(DWMItems.STEEL_SCRAP);
        layouts = ConversionFacilityTemplates.all().stream()
                .collect(Collectors.toMap(layout -> "dwm:" + layout.path(), Function.identity()));
    }

    @Test
    void generatesInMachineFieldsOnlyWithItsRoomsBuried() throws IOException {
        JSONObject structure = read("worldgen/structure/conversion_facility");
        assertEquals("dwm:level_site_jigsaw", structure.getString("type"));
        assertTrue(structure.getBoolean("buried_rooms"));
        assertEquals(3, structure.getInt("max_height_difference"), "the entrance steps reach three blocks down");
        assertEquals(-ConversionFacilityTemplates.DEPTH, structure.getJSONObject("start_height").getInt("absolute"));
        assertEquals("none", structure.getString("terrain_adaptation"), "a beard would hollow out the ground round the rooms");
        assertEquals("ignore_waterlogging", structure.getString("liquid_settings"));
        assertEquals("#dwm:has_structure/conversion_facility", structure.getString("biomes"));
        assertEquals(List.of("dwm:mondas_machine_fields"),
                read("tags/worldgen/biome/has_structure/conversion_facility").getJSONArray("values").toList());
    }

    @Test
    void everyRoomIsInAPoolAndEveryConnectorLeadsToARoom() throws IOException {
        Set<String> used = new HashSet<>();
        for (Map.Entry<String, JSONArray> pool : pools().entrySet()) {
            List<Integer> footprint = null;
            for (Object entry : pool.getValue()) {
                String location = ((JSONObject) entry).getJSONObject("element").getString("location");
                TemplateLayout layout = layouts.get(location);
                assertNotNull(layout, "unknown template " + location);
                assertTrue(used.add(location), location + " is in two pools");
                List<Integer> size = List.of(layout.sizeX(), layout.sizeZ());
                assertTrue(footprint == null || footprint.equals(size), pool.getKey() + " mixes footprints, so rooms could collide");
                footprint = size;

                List<Connector> connectors = connectors(layout);
                assertEquals(pool.getKey().equals("entrance") ? 0 : 1,
                        connectors.stream().filter(connector -> connector.pool().equals("minecraft:empty")).count(), location);
                for (Connector connector : connectors) {
                    if (!connector.pool().equals("minecraft:empty")) {
                        read("worldgen/template_pool/" + Identifier.parse(connector.pool()).getPath());
                    }
                    assertDoorway(layout, connector);
                }
            }
        }
        assertEquals(layouts.keySet(), used);
    }

    /** A connector sits in the floor at the edge of its room, under an opening three wide and three high. */
    private static void assertDoorway(TemplateLayout layout, Connector connector) {
        BlockPos pos = connector.pos();
        boolean northSouth = connector.orientation().startsWith("north") || connector.orientation().startsWith("south");
        assertTrue(pos.getX() == 0 || pos.getX() == layout.sizeX() - 1 || pos.getZ() == 0 || pos.getZ() == layout.sizeZ() - 1,
                layout.path() + " has a connector away from its edge");
        for (int side = -1; side <= 1; side++) {
            for (int y = 1; y <= 3; y++) {
                BlockPos cell = northSouth ? pos.offset(side, y, 0) : pos.offset(0, y, side);
                assertTrue(blockAt(layout, cell).isAir(), layout.path() + " blocks its doorway at " + cell);
            }
        }
    }

    /** Caves, water and lava can be right outside, so apart from its doorways a buried room has no gaps or bars. */
    @Test
    void buriedRoomsAreClosedShells() {
        layouts.values().stream().filter(layout -> !layout.path().equals(ConversionFacilityTemplates.ENTRANCE)).forEach(layout -> {
            Set<BlockPos> doorways = new HashSet<>();
            for (Connector connector : connectors(layout)) {
                for (BlockPos pos : BlockPos.betweenClosed(connector.pos().offset(-1, 1, -1), connector.pos().offset(1, 3, 1))) {
                    doorways.add(pos.immutable());
                }
            }
            for (BlockPos pos : BlockPos.betweenClosed(0, 0, 0, layout.sizeX() - 1, layout.sizeY() - 1, layout.sizeZ() - 1)) {
                boolean shell = pos.getX() == 0 || pos.getX() == layout.sizeX() - 1 || pos.getZ() == 0
                        || pos.getZ() == layout.sizeZ() - 1 || pos.getY() == 0 || pos.getY() == layout.sizeY() - 1;
                BlockState state = blockAt(layout, pos);
                if (shell && !doorways.contains(pos)) {
                    assertTrue(state.is(DWMBlocks.STEEL_PLATING) || state.is(DWMBlocks.STEEL_PILLAR)
                            || state.is(DWMBlocks.STEEL_LAMP) || state.is(DWMBlocks.STEEL_CONTROL_PANEL)
                            || state.is(DWMBlocks.STEEL_GRATING) || state.is(Blocks.JIGSAW),
                            layout.path() + " has a gap in its shell at " + pos + ": " + state);
                }
            }
        });
    }

    @Test
    void guardsStandOnAFloorWithRoomToMove() throws IOException {
        for (Map.Entry<String, JSONArray> pool : pools().entrySet()) {
            for (Object entry : pool.getValue()) {
                JSONObject element = ((JSONObject) entry).getJSONObject("element");
                assertEquals("dwm:garrisoned_single_pool_element", element.getString("element_type"));
                assertEquals("rigid", element.getString("projection"));
                TemplateLayout layout = layouts.get(element.getString("location"));
                List<BlockPos> taken = new ArrayList<>();
                for (Object json : element.getJSONArray("garrison")) {
                    GarrisonPost post = GarrisonPost.CODEC
                            .parse(JsonOps.INSTANCE, JsonParser.parseString(json.toString())).getOrThrow();
                    assertEquals("dwm:cybermondan", post.entity().toString());
                    assertEquals(DalekJob.NONE, post.job(), "jobs are for Daleks");
                    BlockPos pos = post.pos();
                    assertFalse(taken.contains(pos), layout.path());
                    taken.add(pos);
                    assertFalse(blockAt(layout, pos.below()).isAir(), layout.path() + " has no floor at " + pos);
                    assertTrue(blockAt(layout, pos).isAir() && blockAt(layout, pos.above()).isAir(),
                            layout.path() + " has no room for a guard at " + pos);
                }
                assertFalse(taken.isEmpty(), layout.path() + " is unguarded");
            }
        }
    }

    @Test
    void chestsUseTheFacilityLootAndOnlyTheVaultHoldsTheBest() throws IOException {
        for (TemplateLayout layout : layouts.values()) {
            CompoundTag template = layout.toNbt();
            assertTrue(template.getListOrEmpty("entities").isEmpty(), layout.path() + " must not embed mobs");
            long vaults = loot(template).stream().filter(ConversionFacilityTemplates.VAULT_LOOT::equals).count();
            assertEquals(layout.path().equals(ConversionFacilityTemplates.CONTROL_ROOM) ? 1 : 0, vaults, layout.path());
            assertTrue(loot(template).stream().allMatch(
                    Set.of(ConversionFacilityTemplates.LOOT, ConversionFacilityTemplates.VAULT_LOOT)::contains), layout.path());
        }
        for (String table : List.of(ConversionFacilityTemplates.LOOT, ConversionFacilityTemplates.VAULT_LOOT)) {
            JSONObject json = read("loot_table/" + Identifier.parse(table).getPath());
            assertEquals("minecraft:chest", json.getString("type"));
            for (Object pool : json.getJSONArray("pools")) {
                for (Object entry : ((JSONObject) pool).getJSONArray("entries")) {
                    String item = ((JSONObject) entry).getString("name");
                    assertTrue(BuiltInRegistries.ITEM.containsKey(Identifier.parse(item)), "Unregistered loot item " + item);
                }
            }
        }
    }

    private static List<String> loot(CompoundTag template) {
        return template.getListOrEmpty("blocks").compoundStream()
                .flatMap(block -> block.getCompound("nbt").stream())
                .filter(nbt -> nbt.getStringOr("id", "").equals("minecraft:chest"))
                .map(nbt -> nbt.getStringOr("LootTable", ""))
                .toList();
    }

    private static List<Connector> connectors(TemplateLayout layout) {
        List<Connector> connectors = new ArrayList<>();
        for (BlockPos pos : BlockPos.betweenClosed(0, 0, 0, layout.sizeX() - 1, layout.sizeY() - 1, layout.sizeZ() - 1)) {
            TemplateLayout.Cell cell = layout.legend().get(symbol(layout, pos));
            if (cell != null && cell.state().is(Blocks.JIGSAW)) {
                connectors.add(new Connector(pos.immutable(),
                        cell.state().getValue(JigsawBlock.ORIENTATION).getSerializedName(),
                        cell.nbt().getStringOr("pool", "")));
            }
        }
        return connectors;
    }

    private static char symbol(TemplateLayout layout, BlockPos pos) {
        return layout.layers().get(pos.getY()).get(pos.getZ()).charAt(pos.getX());
    }

    private static BlockState blockAt(TemplateLayout layout, BlockPos pos) {
        TemplateLayout.Cell cell = layout.legend().get(symbol(layout, pos));
        return cell == null ? Blocks.AIR.defaultBlockState() : cell.state();
    }

    /** Pool elements by pool name. */
    private static Map<String, JSONArray> pools() throws IOException {
        Map<String, JSONArray> pools = new TreeMap<>();
        try (var files = Files.list(DATA.resolve(POOLS))) {
            for (Path file : files.toList()) {
                String name = file.getFileName().toString().replace(".json", "");
                pools.put(name, read(POOLS + "/" + name).getJSONArray("elements"));
            }
        }
        return pools;
    }

    private static JSONObject read(String path) throws IOException {
        try (var reader = Files.newBufferedReader(DATA.resolve(path + ".json"))) {
            return new JSONObject(new JSONTokener(reader));
        }
    }
}
