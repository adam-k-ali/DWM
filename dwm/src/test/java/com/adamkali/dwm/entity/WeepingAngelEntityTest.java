package com.adamkali.dwm.entity;

import com.adamkali.dwm.MinecraftTestBootstrap;
import com.adamkali.dwm.item.DWMItems;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.DefaultAttributes;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WeepingAngelEntityTest {
    @BeforeAll
    static void bootstrap() {
        MinecraftTestBootstrap.ensure();
        if (DWMEntityTypes.WEEPING_ANGEL == null) {
            DWMEntityTypes.initialize();
        }
        if (DWMItems.WEEPING_ANGEL_SPAWN_EGG == null) {
            DWMItems.initialize();
        }
    }

    @Test
    void entityTypeIsRegisteredAsMonster() {
        assertNotNull(DWMEntityTypes.WEEPING_ANGEL);
        assertEquals(MobCategory.MONSTER, DWMEntityTypes.WEEPING_ANGEL.getCategory());
        assertEquals(
                Identifier.fromNamespaceAndPath("dwm", "weeping_angel"),
                BuiltInRegistries.ENTITY_TYPE.getKey(DWMEntityTypes.WEEPING_ANGEL)
        );
    }

    @Test
    void attributesComeFromTheDefinition() {
        assertTrue(DefaultAttributes.hasSupplier(DWMEntityTypes.WEEPING_ANGEL));
        var supplier = DefaultAttributes.getSupplier(DWMEntityTypes.WEEPING_ANGEL);
        assertEquals(60.0, supplier.getValue(Attributes.MAX_HEALTH), 0.001);
        assertEquals(0.45, supplier.getValue(Attributes.MOVEMENT_SPEED), 0.001);
        assertEquals(14.0, supplier.getValue(Attributes.ATTACK_DAMAGE), 0.001);
        assertEquals(1.0, supplier.getValue(Attributes.KNOCKBACK_RESISTANCE), 0.001);
    }

    @Test
    void spawnEggIsRegistered() {
        assertNotNull(DWMItems.WEEPING_ANGEL_SPAWN_EGG);
        assertEquals(
                Identifier.fromNamespaceAndPath("dwm", "weeping_angel_spawn_egg"),
                BuiltInRegistries.ITEM.getKey(DWMItems.WEEPING_ANGEL_SPAWN_EGG)
        );
    }

    @Test
    void variantIdsRoundTrip() {
        for (WeepingAngelVariant variant : WeepingAngelVariant.values()) {
            assertEquals(variant, WeepingAngelVariant.byId(variant.getSerializedName()));
            assertEquals(variant, WeepingAngelVariant.byOrdinal(variant.ordinal()));
        }
    }

    @Test
    void unknownVariantFallsBackToLimestone() {
        assertEquals(WeepingAngelVariant.LIMESTONE, WeepingAngelVariant.byId("granite"));
        assertEquals(WeepingAngelVariant.LIMESTONE, WeepingAngelVariant.byOrdinal(-1));
        assertEquals(WeepingAngelVariant.LIMESTONE, WeepingAngelVariant.byOrdinal(99));
    }

    @Test
    void textureLocationsMatchTheVariantName() {
        for (WeepingAngelVariant variant : WeepingAngelVariant.values()) {
            assertEquals(
                    Identifier.fromNamespaceAndPath(
                            "dwm", "textures/entity/weeping_angel/" + variant.getSerializedName() + ".png"),
                    variant.textureLocation()
            );
        }
    }

    @Test
    void randomVariantReachesEveryLook() {
        Set<WeepingAngelVariant> seen = new HashSet<>();
        RandomSource random = RandomSource.create(377L);
        for (int i = 0; i < 200; i++) {
            seen.add(WeepingAngelVariant.getRandom(random));
        }
        assertEquals(Set.of(WeepingAngelVariant.values()), seen);
    }
}
