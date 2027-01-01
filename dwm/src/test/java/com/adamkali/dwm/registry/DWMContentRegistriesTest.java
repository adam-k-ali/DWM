package com.adamkali.dwm.registry;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.adamkali.dwm.MinecraftTestBootstrap;
import com.adamkali.dwm.block.DWMBlocks;
import com.adamkali.dwm.item.DWMItems;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.Compostable;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/** Guards that DWM's compost and strip wiring survives Minecraft's move to data-driven behaviour. */
class DWMContentRegistriesTest {
    @BeforeAll
    static void bootstrap() {
        MinecraftTestBootstrap.ensure();
        DWMBlocks.initialize();
    }

    @Test
    void blockItemsCarryTheirCompostTier() {
        assertEquals(ContextIntProviders.COMPOSTABLE_MEDIUM, layers(DWMBlocks.FLOWER_OF_REMEMBRANCE.asItem()));
        assertEquals(ContextIntProviders.COMPOSTABLE_LOW_MEDIUM, layers(DWMBlocks.SACCHARINE_CANE.asItem()));
        assertEquals(ContextIntProviders.COMPOSTABLE_LOW, layers(DWMBlocks.SCORCHBRIAR.asItem()));
    }

    @Test
    void seedAndFoodItemsCarryTheirCompostTier() {
        assertEquals(ContextIntProviders.COMPOSTABLE_LOW, layers(DWMItems.ASHWHEAT_SEEDS));
        assertEquals(ContextIntProviders.COMPOSTABLE_MEDIUM, layers(DWMItems.HEATROOT));
    }

    @Test
    void chancesMustMatchAVanillaTier() {
        assertThrows(IllegalArgumentException.class, () -> DWMContentRegistries.compostLayers(0.42F));
    }

    @Test
    void stripPairsAreRecordedForTheBlockTransformerDatagen() {
        assertEquals(DWMBlocks.STRIPPED_PETRIFIED_LOG, DWMContentRegistries.strippables().get(DWMBlocks.PETRIFIED_LOG));
        assertEquals(DWMBlocks.STRIPPED_PETRIFIED_WOOD, DWMContentRegistries.strippables().get(DWMBlocks.PETRIFIED_WOOD));
    }

    private static Object layers(Item item) {
        Compostable compostable = item.components().get(DataComponents.COMPOSTABLE);
        assertNotNull(compostable, () -> item + " should be compostable");
        return compostable.layers();
    }
}
