package com.adamkali.dwm.entity;

import com.adamkali.dwm.MinecraftTestBootstrap;
import com.adamkali.dwm.item.DWMItems;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.MobCategory;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.EnumMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MondasianEntityTest {
    private static final Path ASSETS = Path.of("src/client/resources/assets/dwm");

    @BeforeAll
    static void bootstrap() {
        MinecraftTestBootstrap.ensure();
        if (DWMEntityTypes.MONDASIAN == null) {
            DWMEntityTypes.initialize();
        }
        if (DWMItems.MONDASIAN_SPAWN_EGG == null) {
            DWMItems.initialize();
        }
    }

    @Test
    void entityAndSpawnEggAreRegistered() {
        assertEquals(MondasianEntity.ID, BuiltInRegistries.ENTITY_TYPE.getKey(DWMEntityTypes.MONDASIAN));
        assertEquals(MobCategory.CREATURE, DWMEntityTypes.MONDASIAN.getCategory());
        assertEquals(Identifier.fromNamespaceAndPath("dwm", "mondasian_spawn_egg"),
                BuiltInRegistries.ITEM.getKey(DWMItems.MONDASIAN_SPAWN_EGG));
        assertTrue(Files.isRegularFile(ASSETS.resolve("textures/item/mondasian_spawn_egg.png")));
        assertTrue(Files.isRegularFile(Path.of("src/main/generated/assets/dwm/items/mondasian_spawn_egg.json")),
                "pruneDatagenItemModels must keep the spawn egg");
    }

    @Test
    void everyVariantHasASkinAndRoundTrips() throws Exception {
        for (MondasianVariant variant : MondasianVariant.values()) {
            var skin = ImageIO.read(ASSETS.resolve(variant.textureLocation().getPath()).toFile());
            assertEquals(128, skin.getWidth());
            assertEquals(32, skin.getHeight());
            assertEquals(variant, MondasianVariant.byId(variant.getSerializedName()));
            assertEquals(variant, MondasianVariant.byOrdinal(variant.ordinal()));
        }
        assertEquals(MondasianVariant.FARMER, MondasianVariant.byId("unknown"));
        assertEquals(MondasianVariant.FARMER, MondasianVariant.byOrdinal(-1));
        assertEquals(MondasianVariant.FARMER, MondasianVariant.byOrdinal(3));
    }

    @Test
    void partConvertedSurvivorsAreTheRarest() {
        Map<MondasianVariant, Integer> counts = new EnumMap<>(MondasianVariant.class);
        RandomSource random = RandomSource.create(88L);
        for (int i = 0; i < 5000; i++) {
            counts.merge(MondasianVariant.getRandom(random), 1, Integer::sum);
        }
        assertEquals(1000, counts.get(MondasianVariant.PART_CONVERTED), 150);
        assertEquals(2000, counts.get(MondasianVariant.FARMER), 200);
        assertEquals(2000, counts.get(MondasianVariant.ELDER), 200);
    }

    @Test
    void onlyAmbientSpawnsNeedARefuge() {
        for (EntitySpawnReason reason : EntitySpawnReason.values()) {
            boolean ambient = reason == EntitySpawnReason.NATURAL || reason == EntitySpawnReason.CHUNK_GENERATION;
            assertEquals(!ambient, MondasianSpawnRules.allowsSpawn(reason, false), reason.name());
            assertTrue(MondasianSpawnRules.allowsSpawn(reason, true), reason.name());
        }
    }
}
