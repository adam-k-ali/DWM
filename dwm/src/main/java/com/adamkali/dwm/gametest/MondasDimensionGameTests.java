package com.adamkali.dwm.gametest;

import com.adamkali.dwm.tardis.logic.BiomeSelectorLogic;
import com.adamkali.dwm.world.DWMBiomeKeys;
import com.adamkali.dwm.world.DWMBiomeTags;
import com.adamkali.dwm.world.DWMChunkGeneratorSettings;
import com.adamkali.dwm.world.MondasDimensions;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.QuartPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.RandomState;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * The GameTest server ignores datapack dimensions, so these tests decode {@code dimension/mondas.json} against
 * the live registries and sample its generator. {@code MondasDimensionClientGameTest} visits the real world.
 */
public class MondasDimensionGameTests {
    private static final List<ResourceKey<Biome>> SURFACE = List.of(
            DWMBiomeKeys.MONDAS_FROST_PLAINS,
            DWMBiomeKeys.MONDAS_FROSTWOOD,
            DWMBiomeKeys.MONDAS_MACHINE_FIELDS
    );
    private static final long SEED = 12345L;

    @GameTest(structure = "fabric-gametest-api-v1:empty")
    public void mondasBiomeTagsMatchContract(GameTestHelper context) {
        Registry<Biome> biomes = context.getLevel().registryAccess().lookupOrThrow(Registries.BIOME);
        Set<ResourceKey<Biome>> all = new HashSet<>(SURFACE);
        all.add(DWMBiomeKeys.MONDAS_THERMAL_CAVERNS);
        Set<ResourceKey<Biome>> tagged = new HashSet<>();
        for (Holder<Biome> holder : biomes.getTagOrEmpty(DWMBiomeTags.IS_MONDAS)) {
            holder.unwrapKey().ifPresent(tagged::add);
        }
        check(tagged.equals(all), "#dwm:is_mondas lists " + tagged);

        List<ResourceKey<Biome>> dial = BiomeSelectorLogic.biomesForDimension(
                biomes, MondasDimensions.DIMENSION_ID.toString());
        check(dial.size() == 3 && dial.containsAll(SURFACE), "the biome dial lists " + dial);
        context.succeed();
    }

    @GameTest(structure = "fabric-gametest-api-v1:empty")
    public void mondasSkyIsAlwaysDark(GameTestHelper context) {
        DimensionType type = stem(context).type().value();
        check(type.hasSkyLight() && type.hasFixedTime(), "Mondas needs sky light and a fixed time");
        check(type.timelines().size() == 0, "a timeline would bring back the day cycle");
        var attributes = type.attributes();
        check(attributes.applyModifier(EnvironmentAttributes.STAR_BRIGHTNESS, 0.0F) == 1.0F, "stars are not at full brightness");
        check(attributes.applyModifier(EnvironmentAttributes.SUN_ANGLE, 0.0F) == 180.0F, "the sun is not under the ground");
        check(attributes.applyModifier(EnvironmentAttributes.MOON_ANGLE, 0.0F) == 180.0F, "the moon is not under the ground");
        check(attributes.applyModifier(EnvironmentAttributes.SKY_LIGHT_LEVEL, 15.0F) == 4.0F, "sky light is not at night level");
        context.succeed();
    }

    /**
     * Samples a 16 km square: every biome exists, plains lead, and the caverns stay underground. A cave can open
     * to the sky deep enough to show cavern floor at the bottom of the pit, so a stray column is allowed.
     */
    @GameTest(structure = "fabric-gametest-api-v1:empty", maxTicks = 400)
    public void mondasBiomesGenerateWhereTheyShould(GameTestHelper context) {
        NoiseBasedChunkGenerator generator = (NoiseBasedChunkGenerator) stem(context).generator();
        check(generator.stable(DWMChunkGeneratorSettings.MONDAS), "dimension/mondas.json must use noise settings dwm:mondas");
        RandomState random = RandomState.create(
                context.getLevel().registryAccess().lookupOrThrow(Registries.NOISE),
                SEED,
                generator.generatorSettings().value()
        );
        LevelHeightAccessor height = LevelHeightAccessor.create(-64, 384);

        Map<ResourceKey<Biome>, Integer> surface = new HashMap<>();
        int cavernColumns = 0;
        int columns = 0;
        for (int x = -8192; x < 8192; x += 512) {
            for (int z = -8192; z < 8192; z += 512) {
                columns++;
                int top = generator.getBaseHeight(x, z, Heightmap.Types.OCEAN_FLOOR_WG, height, random);
                ResourceKey<Biome> atSurface = biomeAt(generator, random, x, top, z);
                surface.merge(atSurface, 1, Integer::sum);
                boolean cavern = false;
                for (int y = -56; y < top; y += 8) {
                    cavern |= biomeAt(generator, random, x, y, z).equals(DWMBiomeKeys.MONDAS_THERMAL_CAVERNS);
                }
                cavernColumns += cavern ? 1 : 0;
            }
        }
        int exposed = surface.getOrDefault(DWMBiomeKeys.MONDAS_THERMAL_CAVERNS, 0);
        check(exposed <= columns / 200, "caverns reach the surface in " + exposed + " of " + columns + " columns");
        for (ResourceKey<Biome> biome : SURFACE) {
            check(surface.getOrDefault(biome, 0) >= columns / 20, biome.identifier() + " is too rare: " + surface);
        }
        int plains = surface.get(DWMBiomeKeys.MONDAS_FROST_PLAINS);
        check(surface.values().stream().allMatch(count -> count <= plains), "Frost Plains must be the most common: " + surface);
        check(cavernColumns >= columns / 5, "only " + cavernColumns + " of " + columns + " columns hold caverns");
        context.succeed();
    }

    private static ResourceKey<Biome> biomeAt(NoiseBasedChunkGenerator generator, RandomState random, int x, int y, int z) {
        return generator.getBiomeSource().createUncachedResolver(random).getNoiseBiome(
                QuartPos.fromBlock(x), QuartPos.fromBlock(y), QuartPos.fromBlock(z)
        ).unwrapKey().orElseThrow();
    }

    private static LevelStem stem(GameTestHelper context) {
        HolderLookup.Provider registries = context.getLevel().registryAccess();
        try (Reader reader = new InputStreamReader(
                MondasDimensionGameTests.class.getResourceAsStream("/data/dwm/dimension/mondas.json"), StandardCharsets.UTF_8)) {
            JsonElement json = JsonParser.parseReader(reader);
            return LevelStem.CODEC.parse(RegistryOps.create(JsonOps.INSTANCE, registries), json).getOrThrow();
        } catch (IOException e) {
            throw new AssertionError("Could not read dimension/mondas.json", e);
        }
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
