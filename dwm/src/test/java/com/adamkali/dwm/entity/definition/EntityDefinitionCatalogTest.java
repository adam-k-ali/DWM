package com.adamkali.dwm.entity.definition;

import com.adamkali.dwm.DWMReference;
import com.adamkali.dwm.MinecraftTestBootstrap;
import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import net.minecraft.resources.Identifier;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EntityDefinitionCatalogTest {
    private static final Path DEFINITION_DIR = Path.of(
            "src/main/resources/data/" + DWMReference.MOD_ID + "/entity/definition"
    );

    private static Map<Identifier, EntityDefinition> definitions;

    @BeforeAll
    static void loadProductionDefinitions() throws IOException {
        MinecraftTestBootstrap.ensure();
        EntityDefinitions.initialize();
        definitions = loadAll();
    }

    @Test
    void productionFilesRoundTripThroughCodec() {
        definitions.forEach((id, decoded) -> {
            var encoded = EntityDefinition.CODEC.encodeStart(JsonOps.INSTANCE, decoded).getOrThrow();
            EntityDefinition roundTripped = EntityDefinition.CODEC.parse(JsonOps.INSTANCE, encoded).getOrThrow();
            assertEquals(decoded, roundTripped, id.toString());
        });
    }

    @Test
    void fileStemMatchesEntityId() {
        assertEquals(16, definitions.size());
        for (Map.Entry<Identifier, EntityDefinition> entry : definitions.entrySet()) {
            assertEquals(entry.getKey(), entry.getValue().entity());
        }
    }

    @Test
    void loaderExposesTheSameProductionDefinitions() {
        for (Identifier id : definitions.keySet()) {
            assertEquals(definitions.get(id), EntityDefinitions.get(id).orElseThrow());
        }
    }

    @Test
    void weepingAngelIsFastHardHittingAndOnlyActsWhenUnobserved() {
        EntityDefinition definition = definition("weeping_angel");
        assertEquals(EntityAttributeBase.MONSTER, definition.attributeBase());
        assertEquals(60.0, attribute(definition, "max_health"));
        assertEquals(0.45, attribute(definition, "movement_speed"));
        assertEquals(14.0, attribute(definition, "attack_damage"));
        assertEquals(List.of(
                EntityGoal.Kind.MELEE_ATTACK,
                EntityGoal.Kind.WATER_AVOIDING_RANDOM_STROLL
        ), kinds(definition.goals()));
        for (var binding : definition.goals()) {
            assertEquals(GoalCondition.Kind.UNOBSERVED, binding.canUse().orElseThrow().kind());
        }
    }

    @Test
    void broakirMatchesShippedStats() {
        EntityDefinition definition = definition("broakir");
        assertEquals(EntityAttributeBase.ANIMAL, definition.attributeBase());
        assertEquals(15.0, attribute(definition, "max_health"));
        assertEquals(0.25, attribute(definition, "movement_speed"));
        assertEquals(List.of(
                EntityGoal.Kind.FLOAT,
                EntityGoal.Kind.PANIC,
                EntityGoal.Kind.WATER_AVOIDING_RANDOM_STROLL,
                EntityGoal.Kind.LOOK_AT,
                EntityGoal.Kind.RANDOM_LOOK_AROUND
        ), kinds(definition.goals()));
        assertEquals(List.of(0, 1, 2, 3, 4), priorities(definition.goals()));
        assertTrue(definition.targets().isEmpty());
        EntityGoal.Panic panic = assertInstanceOf(EntityGoal.Panic.class, definition.goals().get(1).goal());
        assertEquals(1.25, panic.speed());
        EntityGoal.LookAt lookAt = assertInstanceOf(EntityGoal.LookAt.class, definition.goals().get(3).goal());
        assertEquals(id("minecraft", "player"), lookAt.target());
        assertEquals(6.0F, lookAt.lookDistance());
    }

    @Test
    void flutterwingMatchesShippedStats() {
        EntityDefinition definition = definition("flutterwing");
        assertEquals(EntityAttributeBase.ANIMAL, definition.attributeBase());
        assertEquals(10.0, attribute(definition, "max_health"));
        assertEquals(0.6, attribute(definition, "flying_speed"));
        assertEquals(0.3, attribute(definition, "movement_speed"));
        assertEquals(EntityGoal.Kind.WATER_AVOIDING_RANDOM_FLYING, definition.goals().get(2).goal().kind());
    }

    @Test
    void frostbackFleesCybermenFromPlayerSightRange() {
        EntityDefinition definition = definition("frostback");
        assertEquals(EntityAttributeBase.ANIMAL, definition.attributeBase());
        assertEquals(20.0, attribute(definition, "max_health"));
        assertEquals(0.2, attribute(definition, "movement_speed"));
        EntityGoal.AvoidEntity avoid = assertInstanceOf(EntityGoal.AvoidEntity.class, definition.goals().get(2).goal());
        assertEquals(id("dwm", "cybermen"), avoid.entities().location());
        assertEquals(24.0F, avoid.maxDistance());
        assertTrue(definition.targets().isEmpty());
    }

    @Test
    void lanternmothMatchesShippedStats() {
        EntityDefinition definition = definition("lanternmoth");
        assertEquals(EntityAttributeBase.MOB, definition.attributeBase());
        assertEquals(6.0, attribute(definition, "max_health"));
        assertEquals(0.5, attribute(definition, "flying_speed"));
        assertEquals(EntityGoal.Kind.WATER_AVOIDING_RANDOM_FLYING, definition.goals().get(2).goal().kind());
        assertTrue(definition.targets().isEmpty());
    }

    @Test
    void mewingDogMatchesShippedStatsAndTamedOverride() {
        EntityDefinition definition = definition("mewing_dog");
        assertEquals(EntityAttributeBase.ANIMAL, definition.attributeBase());
        assertEquals(8.0, attribute(definition, "max_health"));
        assertEquals(0.3, attribute(definition, "movement_speed"));
        assertEquals(2.0, attribute(definition, "attack_damage"));
        assertEquals(40.0, definition.attributeOverrides().get("tamed").get(id("minecraft", "max_health")));
        assertEquals(EntityGoal.Kind.TAMABLE_PANIC, definition.goals().get(1).goal().kind());
        assertEquals(EntityGoal.Kind.FOLLOW_OWNER, definition.goals().get(5).goal().kind());
        assertEquals(
                List.of(
                        EntityGoal.Kind.OWNER_HURT_BY_TARGET,
                        EntityGoal.Kind.OWNER_HURT_TARGET,
                        EntityGoal.Kind.HURT_BY_TARGET,
                        EntityGoal.Kind.NEAREST_ATTACKABLE_TARGET,
                        EntityGoal.Kind.RESET_UNIVERSAL_ANGER
                ),
                kinds(definition.targets())
        );
        EntityGoal.NearestAttackableTarget nearest =
                assertInstanceOf(EntityGoal.NearestAttackableTarget.class, definition.targets().get(3).goal());
        assertEquals(Optional.of(10), nearest.interval());
        assertEquals(Optional.of(false), nearest.mustReach());
        assertTrue(nearest.filter().isPresent());
        assertEquals(TargetFilter.Kind.IS_ANGRY_AT, nearest.filter().orElseThrow().kind());
    }

    @Test
    void timeLordMatchesShippedStats() {
        EntityDefinition definition = definition("time_lord");
        assertEquals(EntityAttributeBase.MOB, definition.attributeBase());
        assertEquals(20.0, attribute(definition, "max_health"));
        assertEquals(0.3, attribute(definition, "movement_speed"));
        EntityGoal.OpenDoor openDoor = assertInstanceOf(EntityGoal.OpenDoor.class, definition.goals().get(2).goal());
        assertTrue(openDoor.closeDoor());
    }

    @Test
    void thalMatchesShippedStats() {
        EntityDefinition definition = definition("thal");
        assertEquals(EntityAttributeBase.MOB, definition.attributeBase());
        assertEquals(20.0, attribute(definition, "max_health"));
        assertEquals(0.3, attribute(definition, "movement_speed"));
        assertEquals(List.of(
                EntityGoal.Kind.FLOAT,
                EntityGoal.Kind.AVOID_ENTITY,
                EntityGoal.Kind.PANIC,
                EntityGoal.Kind.RANGED_ATTACK,
                EntityGoal.Kind.OPEN_DOOR,
                EntityGoal.Kind.WATER_AVOIDING_RANDOM_STROLL,
                EntityGoal.Kind.LOOK_AT,
                EntityGoal.Kind.RANDOM_LOOK_AROUND
        ), kinds(definition.goals()));
        assertEquals(List.of(0, 1, 1, 2, 2, 3, 4, 5), priorities(definition.goals()));
        assertEquals(GoalCondition.Kind.NOT_ARMED, definition.goals().get(1).canUse().orElseThrow().kind());
        assertEquals(GoalCondition.Kind.ARMED, definition.goals().get(3).canUse().orElseThrow().kind());
        assertEquals(4, definition.targets().size());
        assertTrue(definition.targets().stream().allMatch(t -> t.canUse().isPresent()
                && t.canUse().get().kind() == GoalCondition.Kind.ARMED));
        EntityGoal.AvoidEntity avoid = assertInstanceOf(EntityGoal.AvoidEntity.class, definition.goals().get(1).goal());
        assertEquals(id(DWMReference.MOD_ID, "thal_fears"), avoid.entities().location());
        assertEquals(12.0F, avoid.maxDistance());
        assertEquals(1.0, avoid.walkSpeed());
        assertEquals(1.3, avoid.sprintSpeed());
    }

    @Test
    void armedConditionsParseAndRoundTrip() {
        for (String type : List.of("dwm:armed", "dwm:not_armed")) {
            var json = JsonParser.parseString("{ \"type\": \"" + type + "\" }");
            GoalCondition condition = GoalCondition.CODEC.parse(JsonOps.INSTANCE, json).getOrThrow();
            assertEquals(type, condition.kind().getSerializedName());
            var encoded = GoalCondition.CODEC.encodeStart(JsonOps.INSTANCE, condition).getOrThrow();
            assertEquals(condition, GoalCondition.CODEC.parse(JsonOps.INSTANCE, encoded).getOrThrow());
        }
    }

    @Test
    void avoidEntityGoalParsesTagAndRoundTrips() {
        var json = JsonParser.parseString("""
                { "type": "dwm:avoid_entity", "priority": 2, "entities": "#minecraft:skeletons",
                  "max_distance": 8.0, "walk_speed": 1.1, "sprint_speed": 1.4 }
                """);
        EntityGoalBinding binding = EntityGoalBinding.CODEC.parse(JsonOps.INSTANCE, json).getOrThrow();
        EntityGoal.AvoidEntity avoid = assertInstanceOf(EntityGoal.AvoidEntity.class, binding.goal());
        assertEquals(id("minecraft", "skeletons"), avoid.entities().location());
        assertEquals(2, binding.priority());
        var encoded = EntityGoalBinding.CODEC.encodeStart(JsonOps.INSTANCE, binding).getOrThrow();
        assertEquals(binding, EntityGoalBinding.CODEC.parse(JsonOps.INSTANCE, encoded).getOrThrow());
    }

    @Test
    void avoidEntityGoalRejectsNonTagEntities() {
        var json = JsonParser.parseString("""
                { "type": "dwm:avoid_entity", "priority": 2, "entities": "dwm:dalek",
                  "max_distance": 8.0, "walk_speed": 1.1, "sprint_speed": 1.4 }
                """);
        assertThrows(RuntimeException.class, () -> EntityGoalBinding.CODEC.parse(JsonOps.INSTANCE, json).getOrThrow());
    }

    @Test
    void dalekMatchesShippedStatsAndFlightCondition() {
        EntityDefinition definition = definition("dalek");
        assertEquals(EntityAttributeBase.MONSTER, definition.attributeBase());
        assertEquals(30.0, attribute(definition, "max_health"));
        assertEquals(0.23, attribute(definition, "movement_speed"));
        assertEquals(0.4, attribute(definition, "flying_speed"));
        assertEquals(24.0, attribute(definition, "follow_range"));
        assertEquals(4.0, attribute(definition, "attack_damage"));
        assertEquals(0.9, attribute(definition, "knockback_resistance"));
        assertEquals(6.0, attribute(definition, "armor"));
        assertEquals(EntityGoal.Kind.DALEK_FLIGHT, definition.goals().get(1).goal().kind());
        assertJobGoals(definition);
        assertTrue(definition.targets().stream().anyMatch(t -> t.goal().kind() == EntityGoal.Kind.DALEK_RAISE_ALARM));
        EntityGoalBinding stroll = definition.goals().get(7);
        assertEquals(EntityGoal.Kind.WATER_AVOIDING_RANDOM_STROLL, stroll.goal().kind());
        assertEquals(GoalCondition.Kind.NOT_FLYING, stroll.canUse().orElseThrow().kind());
        assertEquals(EntityGoal.Kind.DALEK_SHARE_TARGET, definition.targets().get(1).goal().kind());
        EntityGoal.DalekFlight flight = assertInstanceOf(EntityGoal.DalekFlight.class, definition.goals().get(1).goal());
        assertEquals(2.5, flight.flyYDelta());
        assertEquals(4.0, flight.minDistanceForMissingPath());
    }

    @Test
    void paradigmDalekIsTougherThanTheClassicDalek() {
        EntityDefinition definition = definition("paradigm_dalek");
        assertEquals(EntityAttributeBase.MONSTER, definition.attributeBase());
        assertEquals(50.0, attribute(definition, "max_health"));
        assertEquals(0.21, attribute(definition, "movement_speed"));
        assertEquals(0.4, attribute(definition, "flying_speed"));
        assertEquals(32.0, attribute(definition, "follow_range"));
        assertEquals(6.0, attribute(definition, "attack_damage"));
        assertEquals(1.0, attribute(definition, "knockback_resistance"));
        assertEquals(8.0, attribute(definition, "armor"));
        EntityDefinition classic = definition("dalek");
        for (String path : List.of("max_health", "attack_damage", "armor")) {
            assertTrue(attribute(definition, path) > attribute(classic, path), path);
        }
        assertEquals(EntityGoal.Kind.DALEK_FLIGHT, definition.goals().get(1).goal().kind());
        EntityGoal.RangedAttack ranged = assertInstanceOf(EntityGoal.RangedAttack.class, definition.goals().get(2).goal());
        assertEquals(20.0, ranged.attackRange());
        assertJobGoals(definition);
        assertEquals(EntityGoal.Kind.DALEK_SHARE_TARGET, definition.targets().get(1).goal().kind());
    }

    @Test
    void paradigmDalekInheritsTargetsAndBaseFromTheDalek() {
        EntityDefinition paradigm = definition("paradigm_dalek");
        EntityDefinition classic = definition("dalek");
        assertEquals(classic.targets(), paradigm.targets());
        assertEquals(classic.attributeBase(), paradigm.attributeBase());
        assertEquals(attribute(classic, "flying_speed"), attribute(paradigm, "flying_speed"));
    }

    @Test
    void cybusCybermanIsAHostileMeleeTrooper() {
        EntityDefinition definition = definition("cybus_cyberman");
        assertEquals(EntityAttributeBase.MONSTER, definition.attributeBase());
        assertEquals(30.0, attribute(definition, "max_health"));
        assertEquals(0.23, attribute(definition, "movement_speed"));
        assertEquals(6.0, attribute(definition, "attack_damage"));
        assertEquals(8.0, attribute(definition, "armor"));
        assertEquals(List.of(
                EntityGoal.Kind.FLOAT,
                EntityGoal.Kind.MELEE_ATTACK,
                EntityGoal.Kind.WATER_AVOIDING_RANDOM_STROLL,
                EntityGoal.Kind.LOOK_AT,
                EntityGoal.Kind.RANDOM_LOOK_AROUND
        ), kinds(definition.goals()));
        assertEquals(List.of(
                EntityGoal.Kind.HURT_BY_TARGET,
                EntityGoal.Kind.NEAREST_ATTACKABLE_TARGET
        ), kinds(definition.targets()));
    }

    @Test
    void cyberMondanAndWeaponsGradeInheritCybusWithTheirOwnStats() {
        EntityDefinition cybus = definition("cybus_cyberman");
        EntityDefinition mondan = definition("cybermondan");
        EntityDefinition weaponsGrade = definition("weapons_grade_cyberman");
        for (EntityDefinition child : List.of(mondan, weaponsGrade)) {
            assertEquals(cybus.attributeBase(), child.attributeBase());
        }
        assertEquals(cybus.goals(), weaponsGrade.goals());
        assertEquals(cybus.targets(), weaponsGrade.targets());
        assertEquals(24.0, attribute(mondan, "follow_range"));
        assertEquals(24.0, attribute(mondan, "max_health"));
        assertEquals(0.2, attribute(mondan, "movement_speed"));
        assertEquals(4.0, attribute(mondan, "armor"));
        assertEquals(0.8, attribute(mondan, "knockback_resistance"));
        assertTrue(attribute(mondan, "movement_speed") < attribute(cybus, "movement_speed"));
        assertEquals(32.0, attribute(weaponsGrade, "max_health"));
        assertEquals(0.28, attribute(weaponsGrade, "movement_speed"));
        assertEquals(32.0, attribute(weaponsGrade, "follow_range"));
        assertTrue(attribute(weaponsGrade, "movement_speed") > attribute(cybus, "movement_speed"));
    }

    @Test
    void cyberMondanAddsSquadGoalsToTheCybusAi() {
        EntityDefinition cybus = definition("cybus_cyberman");
        EntityDefinition mondan = definition("cybermondan");
        assertTrue(mondan.goals().containsAll(cybus.goals()));
        assertTrue(mondan.targets().containsAll(cybus.targets()));
        assertEquals(List.of(
                EntityGoal.Kind.FLOAT,
                EntityGoal.Kind.MELEE_ATTACK,
                EntityGoal.Kind.GUARD_POST,
                EntityGoal.Kind.SQUAD_MARCH,
                EntityGoal.Kind.SQUAD_FOLLOW,
                EntityGoal.Kind.WATER_AVOIDING_RANDOM_STROLL,
                EntityGoal.Kind.LOOK_AT,
                EntityGoal.Kind.RANDOM_LOOK_AROUND
        ), kinds(mondan.goals()));
        assertEquals(List.of(
                EntityGoal.Kind.HURT_BY_TARGET,
                EntityGoal.Kind.NEAREST_ATTACKABLE_TARGET,
                EntityGoal.Kind.SQUAD_ALERT,
                EntityGoal.Kind.NEAREST_ATTACKABLE_TARGET
        ), kinds(mondan.targets()));
    }

    @Test
    void cyberMondanHuntsPlayersThenMondasians() {
        EntityDefinition mondan = definition("cybermondan");
        assertEquals(definition("cybus_cyberman").targets(), mondan.targets().subList(0, 2));
        assertEquals(4, mondan.targets().size());
        EntityGoal.NearestAttackableTarget prey = assertInstanceOf(
                EntityGoal.NearestAttackableTarget.class, mondan.targets().get(3).goal());
        assertEquals(id(DWMReference.MOD_ID, "mondasian"), prey.target());
        assertEquals(4, mondan.targets().get(3).priority());
    }

    @Test
    void mondasianIsPeacefulAndFleesCybermen() {
        EntityDefinition definition = definition("mondasian");
        assertEquals(EntityAttributeBase.MOB, definition.attributeBase());
        assertTrue(definition.targets().isEmpty());
        assertFalse(kinds(definition.goals()).contains(EntityGoal.Kind.MELEE_ATTACK));
        EntityGoal.AvoidEntity avoid = assertInstanceOf(EntityGoal.AvoidEntity.class, definition.goals().get(1).goal());
        assertEquals(id(DWMReference.MOD_ID, "cybermen"), avoid.entities().location());
        assertTrue(attribute(definition, "movement_speed") > attribute(definition("cybermondan"), "movement_speed"));
    }

    @Test
    void cybermasterFightsAtRange() {
        EntityDefinition definition = definition("cybermaster");
        assertEquals(EntityAttributeBase.MONSTER, definition.attributeBase());
        assertEquals(30.0, attribute(definition, "max_health"));
        assertEquals(0.25, attribute(definition, "movement_speed"));
        assertEquals(5.0, attribute(definition, "attack_damage"));
        EntityGoal.RangedAttack ranged = assertInstanceOf(EntityGoal.RangedAttack.class, definition.goals().get(1).goal());
        assertEquals(16.0, ranged.attackRange());
        assertEquals(EntityGoal.Kind.NEAREST_ATTACKABLE_TARGET, definition.targets().get(1).goal().kind());
    }

    @Test
    void dalekMutantIsASmallMeleeCrawler() {
        EntityDefinition definition = definition("dalek_mutant");
        assertEquals(EntityAttributeBase.MONSTER, definition.attributeBase());
        assertEquals(10.0, attribute(definition, "max_health"));
        assertEquals(0.2, attribute(definition, "movement_speed"));
        assertEquals(16.0, attribute(definition, "follow_range"));
        assertEquals(3.0, attribute(definition, "attack_damage"));
        assertTrue(attribute(definition, "max_health") < attribute(definition("dalek"), "max_health"));
        assertEquals(
                List.of(
                        EntityGoal.Kind.FLOAT,
                        EntityGoal.Kind.LEAP_AT_TARGET,
                        EntityGoal.Kind.MELEE_ATTACK,
                        EntityGoal.Kind.WATER_AVOIDING_RANDOM_STROLL,
                        EntityGoal.Kind.LOOK_AT,
                        EntityGoal.Kind.RANDOM_LOOK_AROUND
                ),
                kinds(definition.goals())
        );
        assertEquals(
                List.of(EntityGoal.Kind.HURT_BY_TARGET, EntityGoal.Kind.NEAREST_ATTACKABLE_TARGET),
                kinds(definition.targets())
        );
    }

    @Test
    void unknownGoalTypeFailsToParse() {
        var json = JsonParser.parseString("""
                {
                  "entity": "dwm:broakir",
                  "attribute_base": "animal",
                  "attributes": { "minecraft:max_health": 15.0 },
                  "goals": [ { "type": "minecraft:does_not_exist", "priority": 0 } ]
                }
                """);
        assertThrows(RuntimeException.class, () -> EntityDefinition.CODEC.parse(JsonOps.INSTANCE, json).getOrThrow());
    }

    private static void assertJobGoals(EntityDefinition definition) {
        List<EntityGoalBinding> jobs = definition.goals().subList(3, 7);
        assertEquals(
                List.of(
                        EntityGoal.Kind.DALEK_HOLD_POST,
                        EntityGoal.Kind.DALEK_PATROL,
                        EntityGoal.Kind.DALEK_TEND_STATION,
                        EntityGoal.Kind.DALEK_COURIER),
                kinds(jobs));
        assertEquals(List.of(3, 3, 3, 3), priorities(jobs));
    }

    private static EntityDefinition definition(String path) {
        return definitions.get(id(DWMReference.MOD_ID, path));
    }

    private static double attribute(EntityDefinition definition, String path) {
        return definition.attributes().get(id("minecraft", path));
    }

    private static List<EntityGoal.Kind> kinds(List<EntityGoalBinding> bindings) {
        return bindings.stream().map(binding -> binding.goal().kind()).toList();
    }

    private static List<Integer> priorities(List<EntityGoalBinding> bindings) {
        return bindings.stream().map(EntityGoalBinding::priority).toList();
    }

    private static Map<Identifier, EntityDefinition> loadAll() throws IOException {
        java.util.HashMap<Identifier, com.google.gson.JsonObject> raw = new java.util.HashMap<>();
        try (var stream = Files.list(DEFINITION_DIR)) {
            for (Path path : stream.filter(file -> file.getFileName().toString().endsWith(".json")).toList()) {
                String stem = path.getFileName().toString().replace(".json", "");
                raw.put(id(DWMReference.MOD_ID, stem), JsonParser.parseString(Files.readString(path)).getAsJsonObject());
            }
        }
        java.util.HashMap<Identifier, EntityDefinition> map = new java.util.HashMap<>();
        EntityDefinitions.resolveParents(raw).forEach((key, json) ->
                map.put(key, EntityDefinition.CODEC.parse(JsonOps.INSTANCE, json).getOrThrow()));
        return Map.copyOf(map);
    }

    private static Identifier id(String namespace, String path) {
        return Identifier.fromNamespaceAndPath(namespace, path);
    }
}
