package com.adamkali.dwm.data;

import org.json.JSONObject;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertFalse;

/** Rescue rewards are only worth answering a distress call for while they cannot be crafted at home. */
class RescueRewardRecipeTest {
    private static final Set<String> REWARDS = Set.of(
            "dwm:artron_cell", "dwm:artron_capacitor", "dwm:satchel", "dwm:sonic_setting_survey");

    @Test
    void noRecipeProducesARescueReward() throws IOException {
        int checked = 0;
        for (String root : List.of("src/main/generated/data", "src/main/resources/data")) {
            try (Stream<Path> files = Files.walk(Path.of(root))) {
                for (Path file : files.filter(RescueRewardRecipeTest::isRecipe).toList()) {
                    checked++;
                    assertFalse(REWARDS.contains(resultOf(new JSONObject(Files.readString(file)))),
                            file + " makes a rescue reward craftable");
                }
            }
        }
        assertFalse(checked == 0, "Found no recipes to check");
    }

    private static boolean isRecipe(Path path) {
        return path.toString().endsWith(".json")
                && Stream.iterate(path, parent -> parent != null, Path::getParent)
                .anyMatch(parent -> parent.endsWith("recipe"));
    }

    private static String resultOf(JSONObject recipe) {
        Object result = recipe.opt("result");
        return result instanceof JSONObject stack ? stack.optString("id") : String.valueOf(result);
    }
}
