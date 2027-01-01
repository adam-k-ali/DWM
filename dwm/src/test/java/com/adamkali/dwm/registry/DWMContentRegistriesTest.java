package com.adamkali.dwm.registry;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.adamkali.dwm.MinecraftTestBootstrap;
import com.adamkali.dwm.block.DWMBlocks;
import java.lang.reflect.Field;
import java.util.Map;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ComposterBlock;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/**
 * Guards that DWM's strip/compost wiring reaches the vanilla maps, independent of which mechanism
 * {@link DWMContentRegistries} uses (Fabric registries today, vanilla data on later versions).
 */
class DWMContentRegistriesTest {
    @BeforeAll
    static void bootstrap() {
        MinecraftTestBootstrap.ensure();
        DWMBlocks.initialize();
    }

    @Test
    void compostableRegistersChanceWithVanillaComposter() {
        assertEquals(0.65F, ComposterBlock.COMPOSTABLES.getFloat(DWMBlocks.FLOWER_OF_REMEMBRANCE.asItem()));
        assertEquals(0.30F, ComposterBlock.COMPOSTABLES.getFloat(DWMBlocks.SCORCHBRIAR.asItem()));
    }

    @Test
    void strippableRegistersPetrifiedLogsWithVanillaAxe() throws ReflectiveOperationException {
        Map<Block, Block> strippables = strippables();
        assertSame(DWMBlocks.STRIPPED_PETRIFIED_LOG, strippables.get(DWMBlocks.PETRIFIED_LOG));
        assertSame(DWMBlocks.STRIPPED_PETRIFIED_WOOD, strippables.get(DWMBlocks.PETRIFIED_WOOD));
        assertTrue(strippables.containsKey(Blocks.OAK_LOG), "vanilla entries must survive DWM registration");
    }

    @SuppressWarnings("unchecked")
    private static Map<Block, Block> strippables() throws ReflectiveOperationException {
        Field field = AxeItem.class.getDeclaredField("STRIPPABLES");
        field.setAccessible(true);
        return (Map<Block, Block>) field.get(null);
    }
}
