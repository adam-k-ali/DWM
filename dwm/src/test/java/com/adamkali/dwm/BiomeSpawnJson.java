package com.adamkali.dwm;

import org.json.JSONArray;
import org.json.JSONObject;

/**
 * Reads mob spawns from a generated biome JSON.
 *
 * <p>Since 26.3 a biome's spawns are the {@code minecraft:gameplay/natural_mob_spawns} environment attribute,
 * which keeps {@code spawns_by_category} and {@code spawn_costs} under its {@code argument}, and a spawn's
 * {@code count} is an int provider (an object such as {@code minecraft:uniform}) rather than min/max fields.
 */
public final class BiomeSpawnJson {
    private static final String ATTRIBUTE = "minecraft:gameplay/natural_mob_spawns";

    private BiomeSpawnJson() {
    }

    private static JSONObject argument(JSONObject biome) {
        return biome.getJSONObject("attributes").getJSONObject(ATTRIBUTE).getJSONObject("argument");
    }

    /** The spawn lists keyed by mob category; categories with no spawns are absent. */
    public static JSONObject byCategory(JSONObject biome) {
        return argument(biome).getJSONObject("spawns_by_category");
    }

    /** The spawns for one category, empty when the biome lists none. */
    public static JSONArray spawns(JSONObject biome, String category) {
        JSONObject all = byCategory(biome);
        return all.has(category) ? all.getJSONArray(category) : new JSONArray();
    }

    public static JSONObject costs(JSONObject biome) {
        return argument(biome).getJSONObject("spawn_costs");
    }

    public static int minCount(JSONObject spawn) {
        return bound(spawn, "min_inclusive");
    }

    public static int maxCount(JSONObject spawn) {
        return bound(spawn, "max_inclusive");
    }

    private static int bound(JSONObject spawn, String key) {
        Object count = spawn.get("count");
        return count instanceof JSONObject provider ? provider.getInt(key) : spawn.getInt("count");
    }
}
