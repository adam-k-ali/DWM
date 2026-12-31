package com.adamkali.dwm.block;

import com.adamkali.dwm.block.definition.BlockDefinitions;
import com.adamkali.dwm.item.DWMCreativeTabs;

import com.adamkali.dwm.block.plant.WraithreedBlock;
import com.adamkali.dwm.block.plant.SaccharineCaneBlock;
import com.adamkali.dwm.block.plant.SkaroPlantBlock;
import com.adamkali.dwm.block.plant.AshwheatBlock;
import com.adamkali.dwm.block.plant.FrostLichenBlock;
import com.adamkali.dwm.block.plant.HeatrootBlock;
import com.adamkali.dwm.block.plant.VargaPlantBlock;
import com.adamkali.dwm.block.plant.VentcapBlock;
import com.adamkali.dwm.block.wood.RegisteredWoodFamily;
import com.adamkali.dwm.block.wood.WoodFamilyDefinition;
import com.adamkali.dwm.block.wood.WoodFamilyFeature;
import com.adamkali.dwm.block.wood.WoodFamilyRegistrar;
import com.adamkali.dwm.item.DWMItemTags;
import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.registry.CompostableRegistry;
import net.fabricmc.fabric.api.registry.StrippableBlockRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ColorRGBA;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.level.block.ColoredFallingBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FlowerBlock;
import net.minecraft.world.level.block.FlowerPotBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.TransparentBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.WaterloggedTransparentBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.material.MapColor;
import java.util.EnumSet;
import java.util.List;
import java.util.function.Function;

public class DWMBlocks {
    public static final Block BLACK_ROUNDEL_A = BlockDefinitions.register("black_roundel_a");
    public static final Block BLUE_ROUNDEL_A = BlockDefinitions.register("blue_roundel_a");
    public static final Block BROWN_ROUNDEL_A = BlockDefinitions.register("brown_roundel_a");
    public static final Block CYAN_ROUNDEL_A = BlockDefinitions.register("cyan_roundel_a");
    public static final Block GREEN_ROUNDEL_A = BlockDefinitions.register("green_roundel_a");
    public static final Block LIGHT_BLUE_ROUNDEL_A = BlockDefinitions.register("light_blue_roundel_a");
    public static final Block LIGHT_GRAY_ROUNDEL_A = BlockDefinitions.register("light_gray_roundel_a");
    public static final Block LIME_ROUNDEL_A = BlockDefinitions.register("lime_roundel_a");
    public static final Block MAGENTA_ROUNDEL_A = BlockDefinitions.register("magenta_roundel_a");
    public static final Block ORANGE_ROUNDEL_A = BlockDefinitions.register("orange_roundel_a");
    public static final Block PINK_ROUNDEL_A = BlockDefinitions.register("pink_roundel_a");
    public static final Block RED_ROUNDEL_A = BlockDefinitions.register("red_roundel_a");
    public static final Block WHITE_ROUNDEL_A = BlockDefinitions.register("white_roundel_a");
    public static final Block YELLOW_ROUNDEL_A = BlockDefinitions.register("yellow_roundel_a");
    public static final Block GRAY_ROUNDEL_A = BlockDefinitions.register("gray_roundel_a");
    public static final Block PURPLE_ROUNDEL_A = BlockDefinitions.register("purple_roundel_a");
    public static final Block TEAL_ROUNDEL_A = BlockDefinitions.register("teal_roundel_a");

    public static final Block BLACK_ROUNDEL_B = BlockDefinitions.register("black_roundel_b");
    public static final Block BLUE_ROUNDEL_B = BlockDefinitions.register("blue_roundel_b");
    public static final Block BROWN_ROUNDEL_B = BlockDefinitions.register("brown_roundel_b");
    public static final Block CYAN_ROUNDEL_B = BlockDefinitions.register("cyan_roundel_b");
    public static final Block GREEN_ROUNDEL_B = BlockDefinitions.register("green_roundel_b");
    public static final Block LIGHT_BLUE_ROUNDEL_B = BlockDefinitions.register("light_blue_roundel_b");
    public static final Block LIGHT_GRAY_ROUNDEL_B = BlockDefinitions.register("light_gray_roundel_b");
    public static final Block LIME_ROUNDEL_B = BlockDefinitions.register("lime_roundel_b");
    public static final Block MAGENTA_ROUNDEL_B = BlockDefinitions.register("magenta_roundel_b");
    public static final Block ORANGE_ROUNDEL_B = BlockDefinitions.register("orange_roundel_b");
    public static final Block PINK_ROUNDEL_B = BlockDefinitions.register("pink_roundel_b");
    public static final Block RED_ROUNDEL_B = BlockDefinitions.register("red_roundel_b");
    public static final Block WHITE_ROUNDEL_B = BlockDefinitions.register("white_roundel_b");
    public static final Block YELLOW_ROUNDEL_B = BlockDefinitions.register("yellow_roundel_b");
    public static final Block GRAY_ROUNDEL_B = BlockDefinitions.register("gray_roundel_b");
    public static final Block PURPLE_ROUNDEL_B = BlockDefinitions.register("purple_roundel_b");
    public static final Block TEAL_ROUNDEL_B = BlockDefinitions.register("teal_roundel_b");

    public static final Block BLACK_BIG_ROUNDEL_A = BlockDefinitions.register("black_big_roundel_a");
    public static final Block BLUE_BIG_ROUNDEL_A = BlockDefinitions.register("blue_big_roundel_a");
    public static final Block BROWN_BIG_ROUNDEL_A = BlockDefinitions.register("brown_big_roundel_a");
    public static final Block CYAN_BIG_ROUNDEL_A = BlockDefinitions.register("cyan_big_roundel_a");
    public static final Block GREEN_BIG_ROUNDEL_A = BlockDefinitions.register("green_big_roundel_a");
    public static final Block LIGHT_BLUE_BIG_ROUNDEL_A = BlockDefinitions.register("light_blue_big_roundel_a");
    public static final Block LIGHT_GRAY_BIG_ROUNDEL_A = BlockDefinitions.register("light_gray_big_roundel_a");
    public static final Block LIME_BIG_ROUNDEL_A = BlockDefinitions.register("lime_big_roundel_a");
    public static final Block MAGENTA_BIG_ROUNDEL_A = BlockDefinitions.register("magenta_big_roundel_a");
    public static final Block ORANGE_BIG_ROUNDEL_A = BlockDefinitions.register("orange_big_roundel_a");
    public static final Block PINK_BIG_ROUNDEL_A = BlockDefinitions.register("pink_big_roundel_a");
    public static final Block RED_BIG_ROUNDEL_A = BlockDefinitions.register("red_big_roundel_a");
    public static final Block WHITE_BIG_ROUNDEL_A = BlockDefinitions.register("white_big_roundel_a");
    public static final Block YELLOW_BIG_ROUNDEL_A = BlockDefinitions.register("yellow_big_roundel_a");
    public static final Block GRAY_BIG_ROUNDEL_A = BlockDefinitions.register("gray_big_roundel_a");
    public static final Block PURPLE_BIG_ROUNDEL_A = BlockDefinitions.register("purple_big_roundel_a");
    public static final Block TEAL_BIG_ROUNDEL_A = BlockDefinitions.register("teal_big_roundel_a");

    public static final Block BLACK_BIG_ROUNDEL_B = BlockDefinitions.register("black_big_roundel_b");
    public static final Block BLUE_BIG_ROUNDEL_B = BlockDefinitions.register("blue_big_roundel_b");
    public static final Block BROWN_BIG_ROUNDEL_B = BlockDefinitions.register("brown_big_roundel_b");
    public static final Block CYAN_BIG_ROUNDEL_B = BlockDefinitions.register("cyan_big_roundel_b");
    public static final Block GREEN_BIG_ROUNDEL_B = BlockDefinitions.register("green_big_roundel_b");
    public static final Block LIGHT_BLUE_BIG_ROUNDEL_B = BlockDefinitions.register("light_blue_big_roundel_b");
    public static final Block LIGHT_GRAY_BIG_ROUNDEL_B = BlockDefinitions.register("light_gray_big_roundel_b");
    public static final Block LIME_BIG_ROUNDEL_B = BlockDefinitions.register("lime_big_roundel_b");
    public static final Block MAGENTA_BIG_ROUNDEL_B = BlockDefinitions.register("magenta_big_roundel_b");
    public static final Block ORANGE_BIG_ROUNDEL_B = BlockDefinitions.register("orange_big_roundel_b");
    public static final Block PINK_BIG_ROUNDEL_B = BlockDefinitions.register("pink_big_roundel_b");
    public static final Block RED_BIG_ROUNDEL_B = BlockDefinitions.register("red_big_roundel_b");
    public static final Block WHITE_BIG_ROUNDEL_B = BlockDefinitions.register("white_big_roundel_b");
    public static final Block YELLOW_BIG_ROUNDEL_B = BlockDefinitions.register("yellow_big_roundel_b");
    public static final Block GRAY_BIG_ROUNDEL_B = BlockDefinitions.register("gray_big_roundel_b");
    public static final Block PURPLE_BIG_ROUNDEL_B = BlockDefinitions.register("purple_big_roundel_b");
    public static final Block TEAL_BIG_ROUNDEL_B = BlockDefinitions.register("teal_big_roundel_b");

    public static final Block BLACK_TARDIS_WALL = BlockDefinitions.register("black_tardis_wall");
    public static final Block BLUE_TARDIS_WALL = BlockDefinitions.register("blue_tardis_wall");
    public static final Block BROWN_TARDIS_WALL = BlockDefinitions.register("brown_tardis_wall");
    public static final Block CYAN_TARDIS_WALL = BlockDefinitions.register("cyan_tardis_wall");
    public static final Block GREEN_TARDIS_WALL = BlockDefinitions.register("green_tardis_wall");
    public static final Block LIGHT_BLUE_TARDIS_WALL = BlockDefinitions.register("light_blue_tardis_wall");
    public static final Block LIGHT_GRAY_TARDIS_WALL = BlockDefinitions.register("light_gray_tardis_wall");
    public static final Block LIME_TARDIS_WALL = BlockDefinitions.register("lime_tardis_wall");
    public static final Block MAGENTA_TARDIS_WALL = BlockDefinitions.register("magenta_tardis_wall");
    public static final Block ORANGE_TARDIS_WALL = BlockDefinitions.register("orange_tardis_wall");
    public static final Block PINK_TARDIS_WALL = BlockDefinitions.register("pink_tardis_wall");
    public static final Block RED_TARDIS_WALL = BlockDefinitions.register("red_tardis_wall");
    public static final Block WHITE_TARDIS_WALL = BlockDefinitions.register("white_tardis_wall");
    public static final Block YELLOW_TARDIS_WALL = BlockDefinitions.register("yellow_tardis_wall");
    public static final Block GRAY_TARDIS_WALL = BlockDefinitions.register("gray_tardis_wall");
    public static final Block PURPLE_TARDIS_WALL = BlockDefinitions.register("purple_tardis_wall");
    public static final Block TEAL_TARDIS_WALL = BlockDefinitions.register("teal_tardis_wall");

    public static final Block TOYOTA_WALL_PANEL = BlockDefinitions.register("toyota_wall_panel");
    public static final Block TOYOTA_COPPER_TRIM = BlockDefinitions.register("toyota_copper_trim");
    public static final Block TOYOTA_FLOOR_PLATE = BlockDefinitions.register("toyota_floor_plate");
    public static final Block TOYOTA_FLOOR_PLATE_STAIRS = BlockDefinitions.register("toyota_floor_plate_stairs");
    public static final Block TOYOTA_FLOOR_PLATE_SLAB = BlockDefinitions.register("toyota_floor_plate_slab");
    public static final Block TOYOTA_FLOOR_GRILLE = BlockDefinitions.register("toyota_floor_grille");
    public static final Block TOYOTA_CIRCUIT_PANEL_STRAIGHT = register(
            ToyotaCircuitPanelBlock::new, DWMBlockSettings.toyotaDecor(0), "toyota_circuit_panel_straight");
    public static final Block TOYOTA_CIRCUIT_PANEL_CORNER = register(
            ToyotaCircuitPanelBlock::new, DWMBlockSettings.toyotaDecor(0), "toyota_circuit_panel_corner");
    public static final Block TOYOTA_CIRCUIT_PANEL_TEE = register(
            ToyotaCircuitPanelBlock::new, DWMBlockSettings.toyotaDecor(0), "toyota_circuit_panel_tee");
    public static final Block TOYOTA_CIRCUIT_PANEL_END = register(
            ToyotaCircuitPanelBlock::new, DWMBlockSettings.toyotaDecor(0), "toyota_circuit_panel_end");
    public static final Block TOYOTA_ROUNDEL = register(
            settings -> new TardisDecorBlock(settings, Shapes.block()),
            DWMBlockSettings.toyotaDecor(0), "toyota_roundel");
    public static final Block TOYOTA_RING_LIGHT = register(
            settings -> new TardisDecorBlock(settings, Shapes.block()),
            DWMBlockSettings.toyotaDecor(10), "toyota_ring_light");
    public static final Block TOYOTA_LED_STRIP = register(
            settings -> new TardisDecorBlock(settings, Shapes.block()),
            DWMBlockSettings.toyotaDecor(6), "toyota_led_strip");

    public static final Block BLACK_CHRONOPLASM_POWDER = BlockDefinitions.register("black_chronoplasm_powder");
    public static final Block BLUE_CHRONOPLASM_POWDER = BlockDefinitions.register("blue_chronoplasm_powder");
    public static final Block BROWN_CHRONOPLASM_POWDER = BlockDefinitions.register("brown_chronoplasm_powder");
    public static final Block CYAN_CHRONOPLASM_POWDER = BlockDefinitions.register("cyan_chronoplasm_powder");
    public static final Block GREEN_CHRONOPLASM_POWDER = BlockDefinitions.register("green_chronoplasm_powder");
    public static final Block LIGHT_BLUE_CHRONOPLASM_POWDER = BlockDefinitions.register("light_blue_chronoplasm_powder");
    public static final Block LIGHT_GRAY_CHRONOPLASM_POWDER = BlockDefinitions.register("light_gray_chronoplasm_powder");
    public static final Block LIME_CHRONOPLASM_POWDER = BlockDefinitions.register("lime_chronoplasm_powder");
    public static final Block MAGENTA_CHRONOPLASM_POWDER = BlockDefinitions.register("magenta_chronoplasm_powder");
    public static final Block ORANGE_CHRONOPLASM_POWDER = BlockDefinitions.register("orange_chronoplasm_powder");
    public static final Block PINK_CHRONOPLASM_POWDER = BlockDefinitions.register("pink_chronoplasm_powder");
    public static final Block RED_CHRONOPLASM_POWDER = BlockDefinitions.register("red_chronoplasm_powder");
    public static final Block WHITE_CHRONOPLASM_POWDER = BlockDefinitions.register("white_chronoplasm_powder");
    public static final Block YELLOW_CHRONOPLASM_POWDER = BlockDefinitions.register("yellow_chronoplasm_powder");
    public static final Block GRAY_CHRONOPLASM_POWDER = BlockDefinitions.register("gray_chronoplasm_powder");
    public static final Block PURPLE_CHRONOPLASM_POWDER = BlockDefinitions.register("purple_chronoplasm_powder");
    public static final Block TEAL_CHRONOPLASM_POWDER = BlockDefinitions.register("teal_chronoplasm_powder");

    public static final Block TARDIS_BLOCK = register(TardisBlock::new, DWMBlockSettings.TARDIS_BLOCK, "tardis_block");
    public static final Block TARDIS_SHELL_PART = registerWithoutItem(
            TardisShellPartBlock::new, DWMBlockSettings.TARDIS_SHELL_PART, "tardis_shell_part");

    public static final Block TARDIS_INTERIOR_DOOR = register(TardisInteriorDoorBlock::new, DWMBlockSettings.TARDIS_INTERIOR_DOOR, "tardis_interior_door");

    public static final Block SERIES_7_INTERIOR_DOOR = register(Series7InteriorDoorBlock::new, DWMBlockSettings.TARDIS_INTERIOR_DOOR, "series_7_interior_door");

    public static final Block FIRST_DOCTOR_CONSOLE = register(FirstDoctorConsoleBlock::new, DWMBlockSettings.FIRST_DOCTOR_CONSOLE, "first_doctor_console");

    public static final Block SERIES_7_CONSOLE = register(Series7ConsoleBlock::new, DWMBlockSettings.series7Console(), "series_7_console");

    public static final Block TARDIS_DOOR_BUTTON = register(TardisButtonBlock::new, DWMBlockSettings.BUTTON_SETTINGS, "tardis_door_button");

    public static final Block TARDIS_CHAIR_SMALL = register(
            settings -> new TardisChairBlock(settings, TardisDecorShapes.SMALL_CHAIR, TardisDecorShapes.SMALL_CHAIR_SEAT_Y),
            DWMBlockSettings.TARDIS_DECOR_SETTINGS,
            "tardis_chair_small");
    public static final Block TARDIS_CHAIR_LARGE = register(
            settings -> new TardisChairBlock(settings, TardisDecorShapes.LARGE_CHAIR, TardisDecorShapes.LARGE_CHAIR_SEAT_Y),
            DWMBlockSettings.TARDIS_DECOR_SETTINGS,
            "tardis_chair_large");
    public static final Block DECORATIONAL_COLUMN = register(
            settings -> new TardisDecorBlock(settings, TardisDecorShapes.COLUMN),
            DWMBlockSettings.TARDIS_DECOR_SETTINGS,
            "decorational_column");
    public static final Block TARDIS_CEILING_VENT = register(
            settings -> new TardisDecorBlock(settings, TardisDecorShapes.CEILING_VENT),
            DWMBlockSettings.tardisCeilingVent(),
            "tardis_ceiling_vent");
    public static final Block TARDIS_GLOBE = register(
            TardisGlobeBlock::new,
            DWMBlockSettings.TARDIS_DECOR_SETTINGS,
            "tardis_globe");
    public static final Block TOYOTA_CHALKBOARD = register(
            ToyotaChalkboardBlock::new,
            DWMBlockSettings.chalkboard(),
            "toyota_chalkboard");
    public static final Block TOYOTA_CHALKBOARD_EASEL = register(
            ToyotaChalkboardEaselBlock::new,
            DWMBlockSettings.chalkboard(),
            "toyota_chalkboard_easel");
    public static final Block TARDIS_COMPACT_SCANNER = register(
            settings -> new TardisMonitorBlock(settings, TardisDecorShapes.COMPACT_SCANNER),
            DWMBlockSettings.TARDIS_DECOR_SETTINGS,
            "tardis_compact_scanner");
    public static final Block TOYOTA_RAILING = register(
            ToyotaRailingBlock::new, DWMBlockSettings.toyotaRailing(), "toyota_railing");
    public static final Block TARDIS_FULL_SCANNER = register(
            settings -> new TardisMonitorBlock(settings, TardisDecorShapes.FULL_SCANNER_NORTH),
            DWMBlockSettings.TARDIS_DECOR_SETTINGS,
            "tardis_full_scanner");
    // Series 7 set redesign: arch ribs, door frame, seating.
    public static final Block TOYOTA_ARCH_RIB = register(
            settings -> new TardisDecorBlock(settings, ToyotaDecorShapes.ARCH_RIB),
            DWMBlockSettings.toyotaDecor(0), "toyota_arch_rib");
    public static final Block TOYOTA_ARCH_RIB_TOP = register(
            settings -> new TardisDecorBlock(settings, ToyotaDecorShapes.ARCH_RIB_TOP),
            DWMBlockSettings.toyotaDecor(0), "toyota_arch_rib_top");
    public static final Block TOYOTA_DOOR_FRAME = register(
            settings -> new TardisDecorBlock(settings, ToyotaDecorShapes.DOOR_FRAME),
            DWMBlockSettings.toyotaDecor(0), "toyota_door_frame");
    public static final Block TOYOTA_BENCH = register(
            settings -> new TardisChairBlock(settings, ToyotaDecorShapes.BENCH, ToyotaDecorShapes.BENCH_SEAT_Y),
            DWMBlockSettings.toyotaDecor(0), "toyota_bench");
    // Series 7 hallways: doorway frame and rib, angled walls, ceiling and the panel that seals a doorway. The floor is TOYOTA_FLOOR_PLATE.
    public static final Block TOYOTA_HALL_DOOR_FRAME = register(
            settings -> new ToyotaHallFrameBlock(settings, ToyotaHallShapes.DOOR_FRAME_FRONT),
            DWMBlockSettings.toyotaDecor(0), "toyota_hall_door_frame");
    public static final Block TOYOTA_HALL_RIB = register(
            settings -> new ToyotaHallFrameBlock(settings, ToyotaHallShapes.RIB_FRONT),
            DWMBlockSettings.toyotaDecor(0), "toyota_hall_rib");
    public static final Block TOYOTA_HALL_WALL = register(
            ToyotaHallWallBlock::new, DWMBlockSettings.toyotaDecor(0), "toyota_hall_wall");
    public static final Block TOYOTA_HALL_WALL_LAMP = register(
            ToyotaHallWallBlock::new, DWMBlockSettings.toyotaDecor(0).lightLevel(ToyotaHallWallBlock::lampLight), "toyota_hall_wall_lamp");
    public static final Block TOYOTA_HALL_WALL_PIPES = register(
            ToyotaHallPipeWallBlock::new, DWMBlockSettings.toyotaDecor(0), "toyota_hall_wall_pipes");
    /** The post where two hallways meet: a wall and rib for each, with lamps. */
    public static final Block TOYOTA_HALL_CORNER = register(
            ToyotaHallCornerBlock::new, DWMBlockSettings.toyotaDecor(0).lightLevel(ToyotaHallWallBlock::lampLight), "toyota_hall_corner");
    /** A 5 px deep panel, but a full block to collide with: corridor doorway plugs have to be full cubes. */
    public static final Block TOYOTA_HALL_BULKHEAD = register(
            settings -> new TardisDecorBlock(settings, Shapes.block()),
            DWMBlockSettings.toyotaDecor(0), "toyota_hall_bulkhead");
    public static final Block TOYOTA_HALL_CEILING = BlockDefinitions.register("toyota_hall_ceiling");

    public static final Block TIME_ROTOR_COLUMN = register(
            TimeRotorColumnBlock::new,
            DWMBlockSettings.toyotaDecor(TimeRotorColumnBlock.LIGHT_LEVEL),
            "time_rotor_column");

    public static final Block TIME_ROTOR_CROWN = register(
            TimeRotorCrownBlock::new,
            DWMBlockSettings.toyotaDecor(TimeRotorCrownBlock.LIGHT_LEVEL),
            "time_rotor_crown");

    public static final Block GALLIFREY_STONE = BlockDefinitions.register("gallifrey_stone");
    public static final Block GALLIFREY_STONE_BRICKS = BlockDefinitions.register("gallifrey_stone_bricks");
    public static final Block CHISELED_GALLIFREY_STONE_BRICKS = BlockDefinitions.register("chiseled_gallifrey_stone_bricks");
    public static final Block CRACKED_GALLIFREY_STONE_BRICKS = BlockDefinitions.register("cracked_gallifrey_stone_bricks");
    public static final Block MOSSY_GALLIFREY_STONE_BRICKS = BlockDefinitions.register("mossy_gallifrey_stone_bricks");
    public static final Block GALLIFREY_COBBLESTONE = BlockDefinitions.register("gallifrey_cobblestone");
    public static final Block GALLIFREY_COBBLESTONE_STAIRS = BlockDefinitions.register("gallifrey_cobblestone_stairs");
    public static final Block GALLIFREY_COBBLESTONE_SLAB = BlockDefinitions.register("gallifrey_cobblestone_slab");
    public static final Block GALLIFREY_COBBLESTONE_WALL = BlockDefinitions.register("gallifrey_cobblestone_wall");
    public static final Block GALLIFREY_MOSSY_COBBLESTONE = BlockDefinitions.register("gallifrey_mossy_cobblestone");
    public static final Block GALLIFREY_MOSSY_COBBLESTONE_STAIRS = BlockDefinitions.register("gallifrey_mossy_cobblestone_stairs");
    public static final Block GALLIFREY_MOSSY_COBBLESTONE_SLAB = BlockDefinitions.register("gallifrey_mossy_cobblestone_slab");
    public static final Block GALLIFREY_MOSSY_COBBLESTONE_WALL = BlockDefinitions.register("gallifrey_mossy_cobblestone_wall");
    public static final Block GALLIFREY_STONE_BRICK_STAIRS = BlockDefinitions.register("gallifrey_stone_brick_stairs");
    public static final Block GALLIFREY_STONE_BRICK_SLAB = BlockDefinitions.register("gallifrey_stone_brick_slab");
    public static final Block GALLIFREY_STONE_BRICK_WALL = BlockDefinitions.register("gallifrey_stone_brick_wall");
    public static final Block MOSSY_GALLIFREY_STONE_BRICK_STAIRS = BlockDefinitions.register("mossy_gallifrey_stone_brick_stairs");
    public static final Block MOSSY_GALLIFREY_STONE_BRICK_SLAB = BlockDefinitions.register("mossy_gallifrey_stone_brick_slab");
    public static final Block MOSSY_GALLIFREY_STONE_BRICK_WALL = BlockDefinitions.register("mossy_gallifrey_stone_brick_wall");
    public static final Block GALLIFREY_SMOOTH_STONE = BlockDefinitions.register("gallifrey_smooth_stone");
    public static final Block GALLIFREY_SMOOTH_STONE_SLAB = BlockDefinitions.register("gallifrey_smooth_stone_slab");
    public static final Block GALLIFREY_SANDSTONE = BlockDefinitions.register("gallifrey_sandstone");
    public static final Block GALLIFREY_CUT_SANDSTONE = BlockDefinitions.register("gallifrey_cut_sandstone");
    public static final Block GALLIFREY_CHISELED_SANDSTONE = BlockDefinitions.register("gallifrey_chiseled_sandstone");
    public static final Block GALLIFREY_SAND = BlockDefinitions.register("gallifrey_sand");
    public static final Block GALLIFREY_DIRT = BlockDefinitions.register("gallifrey_dirt");
    public static final Block GALLIFREY_COARSE_DIRT = BlockDefinitions.register("gallifrey_coarse_dirt");
    public static final Block GALLIFREY_GRASS_BLOCK = BlockDefinitions.register("gallifrey_grass_block");

    public static final Block ORANGE_SAND = BlockDefinitions.register("orange_sand");
    public static final Block ORANGE_SANDSTONE = BlockDefinitions.register("orange_sandstone");
    public static final Block ORANGE_SANDSTONE_STAIRS = BlockDefinitions.register("orange_sandstone_stairs");
    public static final Block ORANGE_SANDSTONE_SLAB = BlockDefinitions.register("orange_sandstone_slab");
    public static final Block ORANGE_SANDSTONE_WALL = BlockDefinitions.register("orange_sandstone_wall");
    public static final Block CUT_ORANGE_SANDSTONE = BlockDefinitions.register("cut_orange_sandstone");
    public static final Block CUT_ORANGE_SANDSTONE_SLAB = BlockDefinitions.register("cut_orange_sandstone_slab");
    public static final Block CHISELED_ORANGE_SANDSTONE = BlockDefinitions.register("chiseled_orange_sandstone");
    public static final Block SMOOTH_ORANGE_SANDSTONE = BlockDefinitions.register("smooth_orange_sandstone");
    public static final Block SMOOTH_ORANGE_SANDSTONE_STAIRS = BlockDefinitions.register("smooth_orange_sandstone_stairs");
    public static final Block SMOOTH_ORANGE_SANDSTONE_SLAB = BlockDefinitions.register("smooth_orange_sandstone_slab");

    /** Mondas ground. Blockstates pick from several textures and turns so large areas show no repeat. */
    public static final Block PERMAFROST = BlockDefinitions.register("permafrost");
    /** The Mondas grass equivalent: drops permafrost unless mined with Silk Touch. */
    public static final Block FROZEN_PERMAFROST = BlockDefinitions.register("frozen_permafrost");
    public static final Block THERMAL_MOSS = BlockDefinitions.register("thermal_moss");

    /** Skaro petrified wood — mineralized trunks (nonflammable, pickaxe). */
    public static final Block PETRIFIED_LOG = register(
            RotatedPillarBlock::new,
            DWMBlockSettings.petrifiedLog(DWMBlockSettings.PETRIFIED_PLANKS_COLOR, DWMBlockSettings.PETRIFIED_BARK_COLOR),
            "petrified_log"
    );
    public static final Block PETRIFIED_WOOD = register(
            RotatedPillarBlock::new,
            DWMBlockSettings.petrifiedLog(DWMBlockSettings.PETRIFIED_BARK_COLOR, DWMBlockSettings.PETRIFIED_BARK_COLOR),
            "petrified_wood"
    );
    public static final Block STRIPPED_PETRIFIED_LOG = register(
            RotatedPillarBlock::new,
            DWMBlockSettings.petrifiedLog(DWMBlockSettings.PETRIFIED_PLANKS_COLOR, DWMBlockSettings.PETRIFIED_PLANKS_COLOR),
            "stripped_petrified_log"
    );
    public static final Block STRIPPED_PETRIFIED_WOOD = register(
            RotatedPillarBlock::new,
            DWMBlockSettings.petrifiedLog(DWMBlockSettings.PETRIFIED_PLANKS_COLOR, DWMBlockSettings.PETRIFIED_PLANKS_COLOR),
            "stripped_petrified_wood"
    );
    public static final Block PETRIFIED_PLANKS = register(Block::new, DWMBlockSettings.petrified(), "petrified_planks");
    public static final Block PETRIFIED_STAIRS = BlockDefinitions.register("petrified_stairs");
    public static final Block PETRIFIED_SLAB = BlockDefinitions.register("petrified_slab");
    public static final Block PETRIFIED_WALL = BlockDefinitions.register("petrified_wall");

    public static final Block CITADEL_WALL = register(Block::new, DWMBlockSettings.CITADEL, "citadel_wall");
    public static final Block CITADEL_PANEL = register(Block::new, DWMBlockSettings.CITADEL, "citadel_panel");
    public static final Block CITADEL_TILE = register(Block::new, DWMBlockSettings.CITADEL, "citadel_tile");
    public static final Block CITADEL_GLASS = register(TransparentBlock::new, DWMBlockSettings.CITADEL_GLASS, "citadel_glass");

    public static final Block AZBANTIUM_ORE = register(Block::new, DWMBlockSettings.azbantium(), "azbantium_ore");
    public static final Block AZBANTIUM_BLOCK = register(Block::new, DWMBlockSettings.azbantium(), "azbantium_block");

    public static final Block ZEITON_ORE = register(Block::new, DWMBlockSettings.gallifreyVanillaOre(), "zeiton_ore");

    public static final Block DALEKANIUM_ORE = register(Block::new, DWMBlockSettings.dalekaniumOre(), "dalekanium_ore");

    public static final Block SILVER_DALEKANIUM_PANEL = register(
            Block::new,
            DWMBlockSettings.dalekaniumMetal(MapColor.COLOR_LIGHT_GRAY),
            "silver_dalekanium_panel"
    );
    public static final Block SILVER_DALEKANIUM_RIVETED_WALL = register(
            Block::new,
            DWMBlockSettings.dalekaniumMetal(MapColor.COLOR_LIGHT_GRAY),
            "silver_dalekanium_riveted_wall"
    );
    public static final Block BRONZE_DALEKANIUM_PANEL = register(
            Block::new,
            DWMBlockSettings.dalekaniumMetal(MapColor.COLOR_ORANGE),
            "bronze_dalekanium_panel"
    );
    public static final Block BRONZE_DALEKANIUM_RIVETED_WALL = register(
            Block::new,
            DWMBlockSettings.dalekaniumMetal(MapColor.COLOR_ORANGE),
            "bronze_dalekanium_riveted_wall"
    );

    /** Steel architecture. Every other steel block copies the plating's hardness, tool and sound. */
    public static final Block STEEL_PLATING = BlockDefinitions.register("steel_plating");
    public static final Block STEEL_PLATING_STAIRS = BlockDefinitions.register("steel_plating_stairs");
    public static final Block STEEL_PLATING_SLAB = BlockDefinitions.register("steel_plating_slab");
    public static final Block STEEL_PLATING_WALL = BlockDefinitions.register("steel_plating_wall");
    public static final Block STEEL_CONTROL_PANEL = BlockDefinitions.register("steel_control_panel");
    public static final Block STEEL_GRATING = register(
            WaterloggedTransparentBlock::new,
            DWMBlockSettings.steelGrating(STEEL_PLATING),
            "steel_grating"
    );
    public static final Block STEEL_PILLAR = register(
            RotatedPillarBlock::new,
            BlockBehaviour.Properties.ofLegacyCopy(STEEL_PLATING),
            "steel_pillar"
    );
    public static final Block STEEL_LAMP = register(
            RotatedPillarBlock::new,
            BlockBehaviour.Properties.ofLegacyCopy(STEEL_PLATING).lightLevel(state -> 14),
            "steel_lamp"
    );
    /** Behaves like the iron door: it opens with redstone, not by hand. */
    public static final Block STEEL_DOOR = register(
            settings -> new DoorBlock(BlockSetType.IRON, settings),
            DWMBlockSettings.steelDoor(),
            "steel_door"
    );
    public static final Block CONVERSION_CHAMBER = register(
            ConversionChamberBlock::new,
            DWMBlockSettings.conversionChamber(STEEL_PLATING),
            "conversion_chamber"
    );

    public static final Block GALLIFREY_COAL_ORE = register(Block::new, DWMBlockSettings.gallifreyVanillaOre(), "gallifrey_coal_ore");
    public static final Block GALLIFREY_IRON_ORE = register(Block::new, DWMBlockSettings.gallifreyVanillaOre(), "gallifrey_iron_ore");
    public static final Block GALLIFREY_GOLD_ORE = register(Block::new, DWMBlockSettings.gallifreyVanillaOre(), "gallifrey_gold_ore");
    public static final Block GALLIFREY_DIAMOND_ORE = register(Block::new, DWMBlockSettings.gallifreyVanillaOre(), "gallifrey_diamond_ore");

    public static final Block FLOWER_OF_REMEMBRANCE = register(
            props -> new FlowerBlock(MobEffects.SATURATION, 0.35F, props),
            DWMBlockSettings.gallifreyCrossPlant(),
            "flower_of_remembrance"
    );
    public static final Block POTTED_FLOWER_OF_REMEMBRANCE = registerWithoutItem(
            props -> new FlowerPotBlock(FLOWER_OF_REMEMBRANCE, props),
            DWMBlockSettings.gallifreyPottedPlant(),
            "potted_flower_of_remembrance"
    );
    public static final Block MOONLIGHT_BLOOM = register(
            props -> new FlowerBlock(MobEffects.NIGHT_VISION, 5.0F, props),
            DWMBlockSettings.gallifreyCrossPlant(),
            "moonlight_bloom"
    );
    public static final Block POTTED_MOONLIGHT_BLOOM = registerWithoutItem(
            props -> new FlowerPotBlock(MOONLIGHT_BLOOM, props),
            DWMBlockSettings.gallifreyPottedPlant(),
            "potted_moonlight_bloom"
    );
    public static final Block SACCHARINE_CANE = register(
            SaccharineCaneBlock::new,
            DWMBlockSettings.saccharineCane(),
            "saccharine_cane"
    );

    public static final Block VARGA_PLANT = register(
            VargaPlantBlock::new, DWMBlockSettings.skaroPlant(), "varga_plant");
    public static final Block GRAVELIGHT_FUNGUS = register(
            SkaroPlantBlock::new, DWMBlockSettings.gravelightFungus(), "gravelight_fungus");
    public static final Block SCORCHBRIAR = register(
            SkaroPlantBlock::new, DWMBlockSettings.skaroPlant(), "scorchbriar");
    public static final Block WRAITHREED = register(
            WraithreedBlock::new, DWMBlockSettings.wraithreed(), "wraithreed");
    /** Ashwheat: no BlockItem; planted via {@code DWMItems.ASHWHEAT_SEEDS}. */
    public static final Block ASHWHEAT = registerWithoutItem(
            AshwheatBlock::new, DWMBlockSettings.ashwheat(), "ashwheat");

    public static final Block RIMEBLOOM = register(
            props -> new FlowerBlock(MobEffects.FIRE_RESISTANCE, 3.0F, props),
            DWMBlockSettings.mondasPlant().offsetType(BlockBehaviour.OffsetType.XZ),
            "rimebloom");
    public static final Block POTTED_RIMEBLOOM = registerWithoutItem(
            props -> new FlowerPotBlock(RIMEBLOOM, props),
            DWMBlockSettings.gallifreyPottedPlant(),
            "potted_rimebloom");
    public static final Block FROST_LICHEN = register(
            FrostLichenBlock::new, DWMBlockSettings.mondasPlant(), "frost_lichen");
    public static final Block VENTCAP = register(
            VentcapBlock::new, DWMBlockSettings.ventcap(), "ventcap");
    /** Heatroot: no BlockItem of its own; {@code DWMItems.HEATROOT} is both the food and the seed. */
    public static final Block HEATROOT = registerWithoutItem(
            HeatrootBlock::new, DWMBlockSettings.heatroot(), "heatroot");

    public static final RegisteredWoodFamily ASH = WoodFamilyRegistrar.registerBlocks(
            new WoodFamilyDefinition(
                    "ash",
                    "Ash",
                    DWMBlockSettings.ASH_PLANKS_COLOR,
                    DWMBlockSettings.ASH_BARK_COLOR,
                    DWMWoodTypes.ASH,
                    DWMWoodTypes.ASH_SET,
                    DWMSaplingGenerators.ASH,
                    DWMBlockTags.ASH_LOGS,
                    DWMItemTags.ASH_LOGS,
                    EnumSet.of(
                            WoodFamilyFeature.DOOR,
                            WoodFamilyFeature.CUSTOM_DOOR_MODEL,
                            WoodFamilyFeature.TRAPDOOR,
                            WoodFamilyFeature.CUSTOM_TRAPDOOR_MODEL
                    )
            )
    );
    public static final Block ASH_PLANKS = ASH.blocks().planks();
    public static final Block ASH_LOG = ASH.blocks().log();
    public static final Block ASH_WOOD = ASH.blocks().wood();
    public static final Block STRIPPED_ASH_LOG = ASH.blocks().strippedLog();
    public static final Block STRIPPED_ASH_WOOD = ASH.blocks().strippedWood();
    public static final Block ASH_LEAVES = ASH.blocks().leaves();
    public static final Block ASH_SAPLING = ASH.blocks().sapling();
    public static final Block POTTED_ASH_SAPLING = ASH.blocks().pottedSapling();
    public static final Block ASH_STAIRS = ASH.blocks().stairs();
    public static final Block ASH_SLAB = ASH.blocks().slab();
    public static final Block ASH_FENCE = ASH.blocks().fence();
    public static final Block ASH_FENCE_GATE = ASH.blocks().fenceGate();
    public static final Block ASH_BUTTON = ASH.blocks().button();
    public static final Block ASH_PRESSURE_PLATE = ASH.blocks().pressurePlate();
    public static final Block ASH_DOOR = ASH.requireDoor();
    public static final Block ASH_TRAPDOOR = ASH.requireTrapdoor();
    public static final Block ASH_SIGN = ASH.blocks().sign();
    public static final Block ASH_WALL_SIGN = ASH.blocks().wallSign();
    public static final Block ASH_HANGING_SIGN = ASH.blocks().hangingSign();
    public static final Block ASH_WALL_HANGING_SIGN = ASH.blocks().wallHangingSign();

    public static final RegisteredWoodFamily DARK_ASH = WoodFamilyRegistrar.registerBlocks(
            new WoodFamilyDefinition(
                    "dark_ash",
                    "Dark Ash",
                    DWMBlockSettings.DARK_ASH_PLANKS_COLOR,
                    DWMBlockSettings.DARK_ASH_BARK_COLOR,
                    DWMWoodTypes.DARK_ASH,
                    DWMWoodTypes.DARK_ASH_SET,
                    DWMSaplingGenerators.DARK_ASH,
                    DWMBlockTags.DARK_ASH_LOGS,
                    DWMItemTags.DARK_ASH_LOGS,
                    EnumSet.of(
                            WoodFamilyFeature.DOOR,
                            WoodFamilyFeature.CUSTOM_DOOR_MODEL,
                            WoodFamilyFeature.TRAPDOOR,
                            WoodFamilyFeature.CUSTOM_TRAPDOOR_MODEL
                    )
            )
    );
    public static final Block DARK_ASH_PLANKS = DARK_ASH.blocks().planks();
    public static final Block DARK_ASH_LOG = DARK_ASH.blocks().log();
    public static final Block DARK_ASH_WOOD = DARK_ASH.blocks().wood();
    public static final Block STRIPPED_DARK_ASH_LOG = DARK_ASH.blocks().strippedLog();
    public static final Block STRIPPED_DARK_ASH_WOOD = DARK_ASH.blocks().strippedWood();
    public static final Block DARK_ASH_LEAVES = DARK_ASH.blocks().leaves();
    public static final Block DARK_ASH_SAPLING = DARK_ASH.blocks().sapling();
    public static final Block POTTED_DARK_ASH_SAPLING = DARK_ASH.blocks().pottedSapling();
    public static final Block DARK_ASH_STAIRS = DARK_ASH.blocks().stairs();
    public static final Block DARK_ASH_SLAB = DARK_ASH.blocks().slab();
    public static final Block DARK_ASH_FENCE = DARK_ASH.blocks().fence();
    public static final Block DARK_ASH_FENCE_GATE = DARK_ASH.blocks().fenceGate();
    public static final Block DARK_ASH_BUTTON = DARK_ASH.blocks().button();
    public static final Block DARK_ASH_PRESSURE_PLATE = DARK_ASH.blocks().pressurePlate();
    public static final Block DARK_ASH_DOOR = DARK_ASH.requireDoor();
    public static final Block DARK_ASH_TRAPDOOR = DARK_ASH.requireTrapdoor();
    public static final Block DARK_ASH_SIGN = DARK_ASH.blocks().sign();
    public static final Block DARK_ASH_WALL_SIGN = DARK_ASH.blocks().wallSign();
    public static final Block DARK_ASH_HANGING_SIGN = DARK_ASH.blocks().hangingSign();
    public static final Block DARK_ASH_WALL_HANGING_SIGN = DARK_ASH.blocks().wallHangingSign();

    public static final RegisteredWoodFamily CARDINAL = WoodFamilyRegistrar.registerBlocks(
            new WoodFamilyDefinition(
                    "cardinal",
                    "Cardinal",
                    MapColor.TERRACOTTA_RED,
                    MapColor.TERRACOTTA_GRAY,
                    DWMWoodTypes.CARDINAL,
                    DWMWoodTypes.CARDINAL_SET,
                    DWMSaplingGenerators.CARDINAL,
                    DWMBlockTags.CARDINAL_LOGS,
                    DWMItemTags.CARDINAL_LOGS,
                    EnumSet.of(
                            WoodFamilyFeature.TALL_DOOR,
                            WoodFamilyFeature.CUSTOM_DOOR_MODEL,
                            WoodFamilyFeature.TRAPDOOR,
                            WoodFamilyFeature.CUSTOM_TRAPDOOR_MODEL
                    )
            )
    );
    public static final Block CARDINAL_PLANKS = CARDINAL.blocks().planks();
    public static final Block CARDINAL_LOG = CARDINAL.blocks().log();
    public static final Block CARDINAL_WOOD = CARDINAL.blocks().wood();
    public static final Block STRIPPED_CARDINAL_LOG = CARDINAL.blocks().strippedLog();
    public static final Block STRIPPED_CARDINAL_WOOD = CARDINAL.blocks().strippedWood();
    public static final Block CARDINAL_LEAVES = CARDINAL.blocks().leaves();
    public static final Block CARDINAL_SAPLING = CARDINAL.blocks().sapling();
    public static final Block POTTED_CARDINAL_SAPLING = CARDINAL.blocks().pottedSapling();
    public static final Block CARDINAL_STAIRS = CARDINAL.blocks().stairs();
    public static final Block CARDINAL_SLAB = CARDINAL.blocks().slab();
    public static final Block CARDINAL_FENCE = CARDINAL.blocks().fence();
    public static final Block CARDINAL_FENCE_GATE = CARDINAL.blocks().fenceGate();
    public static final Block CARDINAL_BUTTON = CARDINAL.blocks().button();
    public static final Block CARDINAL_PRESSURE_PLATE = CARDINAL.blocks().pressurePlate();
    public static final Block CARDINAL_DOOR = CARDINAL.requireDoor();
    public static final Block CARDINAL_TRAPDOOR = CARDINAL.requireTrapdoor();
    public static final Block CARDINAL_SIGN = CARDINAL.blocks().sign();
    public static final Block CARDINAL_WALL_SIGN = CARDINAL.blocks().wallSign();
    public static final Block CARDINAL_HANGING_SIGN = CARDINAL.blocks().hangingSign();
    public static final Block CARDINAL_WALL_HANGING_SIGN = CARDINAL.blocks().wallHangingSign();

    /** Mondas wood. Its trees are bare, so the family has no leaves block. */
    public static final RegisteredWoodFamily FROSTWOOD = WoodFamilyRegistrar.registerBlocks(
            new WoodFamilyDefinition(
                    "frostwood",
                    "Frostwood",
                    MapColor.COLOR_LIGHT_BLUE,
                    MapColor.COLOR_LIGHT_GRAY,
                    DWMWoodTypes.FROSTWOOD,
                    DWMWoodTypes.FROSTWOOD_SET,
                    DWMSaplingGenerators.FROSTWOOD,
                    DWMBlockTags.FROSTWOOD_LOGS,
                    DWMItemTags.FROSTWOOD_LOGS,
                    EnumSet.of(
                            WoodFamilyFeature.DOOR,
                            WoodFamilyFeature.TRAPDOOR,
                            WoodFamilyFeature.LEAFLESS,
                            WoodFamilyFeature.DARK_GROWING_SAPLING
                    )
            )
    );
    public static final Block FROSTWOOD_PLANKS = FROSTWOOD.blocks().planks();
    public static final Block FROSTWOOD_LOG = FROSTWOOD.blocks().log();
    public static final Block FROSTWOOD_WOOD = FROSTWOOD.blocks().wood();
    public static final Block STRIPPED_FROSTWOOD_LOG = FROSTWOOD.blocks().strippedLog();
    public static final Block STRIPPED_FROSTWOOD_WOOD = FROSTWOOD.blocks().strippedWood();
    public static final Block FROSTWOOD_SAPLING = FROSTWOOD.blocks().sapling();
    public static final Block POTTED_FROSTWOOD_SAPLING = FROSTWOOD.blocks().pottedSapling();
    public static final Block FROSTWOOD_STAIRS = FROSTWOOD.blocks().stairs();
    public static final Block FROSTWOOD_SLAB = FROSTWOOD.blocks().slab();
    public static final Block FROSTWOOD_FENCE = FROSTWOOD.blocks().fence();
    public static final Block FROSTWOOD_FENCE_GATE = FROSTWOOD.blocks().fenceGate();
    public static final Block FROSTWOOD_BUTTON = FROSTWOOD.blocks().button();
    public static final Block FROSTWOOD_PRESSURE_PLATE = FROSTWOOD.blocks().pressurePlate();
    public static final Block FROSTWOOD_DOOR = FROSTWOOD.requireDoor();
    public static final Block FROSTWOOD_TRAPDOOR = FROSTWOOD.requireTrapdoor();
    public static final Block FROSTWOOD_SIGN = FROSTWOOD.blocks().sign();
    public static final Block FROSTWOOD_WALL_SIGN = FROSTWOOD.blocks().wallSign();
    public static final Block FROSTWOOD_HANGING_SIGN = FROSTWOOD.blocks().hangingSign();
    public static final Block FROSTWOOD_WALL_HANGING_SIGN = FROSTWOOD.blocks().wallHangingSign();

    public static final List<RegisteredWoodFamily> WOOD_FAMILIES = List.of(ASH, DARK_ASH, CARDINAL, FROSTWOOD);

    public static final List<Block> ASH_LOGS = ASH.logs();
    public static final List<Block> ASH_WOOD_BUILDING_BLOCKS = ASH.buildingBlocks();
    public static final List<Block> ASH_WOOD_FAMILY = ASH.familyBlocks();
    public static final List<Block> DARK_ASH_LOGS = DARK_ASH.logs();
    public static final List<Block> DARK_ASH_WOOD_BUILDING_BLOCKS = DARK_ASH.buildingBlocks();
    public static final List<Block> DARK_ASH_WOOD_FAMILY = DARK_ASH.familyBlocks();
    public static final List<Block> CARDINAL_LOGS = CARDINAL.logs();
    public static final List<Block> CARDINAL_WOOD_BUILDING_BLOCKS = CARDINAL.buildingBlocks();
    public static final List<Block> CARDINAL_WOOD_FAMILY = CARDINAL.familyBlocks();
    public static final List<Block> FROSTWOOD_LOGS = FROSTWOOD.logs();
    public static final List<Block> FROSTWOOD_WOOD_BUILDING_BLOCKS = FROSTWOOD.buildingBlocks();
    public static final List<Block> FROSTWOOD_WOOD_FAMILY = FROSTWOOD.familyBlocks();

    /** Building / stone-like Gallifrey blocks (excludes dirt/sand terrain). */
    public static final List<Block> GALLIFREY_STONE_BUILDING_BLOCKS = List.of(
            GALLIFREY_STONE,
            GALLIFREY_STONE_BRICKS,
            GALLIFREY_STONE_BRICK_STAIRS,
            GALLIFREY_STONE_BRICK_SLAB,
            GALLIFREY_STONE_BRICK_WALL,
            CHISELED_GALLIFREY_STONE_BRICKS,
            CRACKED_GALLIFREY_STONE_BRICKS,
            MOSSY_GALLIFREY_STONE_BRICKS,
            MOSSY_GALLIFREY_STONE_BRICK_STAIRS,
            MOSSY_GALLIFREY_STONE_BRICK_SLAB,
            MOSSY_GALLIFREY_STONE_BRICK_WALL,
            GALLIFREY_COBBLESTONE,
            GALLIFREY_COBBLESTONE_STAIRS,
            GALLIFREY_COBBLESTONE_SLAB,
            GALLIFREY_COBBLESTONE_WALL,
            GALLIFREY_MOSSY_COBBLESTONE,
            GALLIFREY_MOSSY_COBBLESTONE_STAIRS,
            GALLIFREY_MOSSY_COBBLESTONE_SLAB,
            GALLIFREY_MOSSY_COBBLESTONE_WALL,
            GALLIFREY_SMOOTH_STONE,
            GALLIFREY_SMOOTH_STONE_SLAB,
            GALLIFREY_SANDSTONE,
            GALLIFREY_CUT_SANDSTONE,
            GALLIFREY_CHISELED_SANDSTONE
    );

    public static final List<Block> GALLIFREY_STONE_SLABS = List.of(
            GALLIFREY_COBBLESTONE_SLAB,
            GALLIFREY_MOSSY_COBBLESTONE_SLAB,
            GALLIFREY_STONE_BRICK_SLAB,
            MOSSY_GALLIFREY_STONE_BRICK_SLAB,
            GALLIFREY_SMOOTH_STONE_SLAB
    );

    /** Full Gallifrey stone-family set including terrain blocks. */
    public static final List<Block> GALLIFREY_STONE_FAMILY = List.of(
            GALLIFREY_STONE,
            GALLIFREY_STONE_BRICKS,
            GALLIFREY_STONE_BRICK_STAIRS,
            GALLIFREY_STONE_BRICK_SLAB,
            GALLIFREY_STONE_BRICK_WALL,
            CHISELED_GALLIFREY_STONE_BRICKS,
            CRACKED_GALLIFREY_STONE_BRICKS,
            MOSSY_GALLIFREY_STONE_BRICKS,
            MOSSY_GALLIFREY_STONE_BRICK_STAIRS,
            MOSSY_GALLIFREY_STONE_BRICK_SLAB,
            MOSSY_GALLIFREY_STONE_BRICK_WALL,
            GALLIFREY_COBBLESTONE,
            GALLIFREY_COBBLESTONE_STAIRS,
            GALLIFREY_COBBLESTONE_SLAB,
            GALLIFREY_COBBLESTONE_WALL,
            GALLIFREY_MOSSY_COBBLESTONE,
            GALLIFREY_MOSSY_COBBLESTONE_STAIRS,
            GALLIFREY_MOSSY_COBBLESTONE_SLAB,
            GALLIFREY_MOSSY_COBBLESTONE_WALL,
            GALLIFREY_SMOOTH_STONE,
            GALLIFREY_SMOOTH_STONE_SLAB,
            GALLIFREY_SANDSTONE,
            GALLIFREY_CUT_SANDSTONE,
            GALLIFREY_CHISELED_SANDSTONE,
            GALLIFREY_SAND,
            GALLIFREY_DIRT,
            GALLIFREY_COARSE_DIRT,
            GALLIFREY_GRASS_BLOCK
    );

    /** Orange sandstone building set (excludes falling sand). */
    public static final List<Block> ORANGE_SAND_BUILDING_BLOCKS = List.of(
            ORANGE_SANDSTONE,
            ORANGE_SANDSTONE_STAIRS,
            ORANGE_SANDSTONE_SLAB,
            ORANGE_SANDSTONE_WALL,
            CUT_ORANGE_SANDSTONE,
            CUT_ORANGE_SANDSTONE_SLAB,
            CHISELED_ORANGE_SANDSTONE,
            SMOOTH_ORANGE_SANDSTONE,
            SMOOTH_ORANGE_SANDSTONE_STAIRS,
            SMOOTH_ORANGE_SANDSTONE_SLAB
    );

    /** Full orange sand family including terrain sand. */
    public static final List<Block> ORANGE_SAND_FAMILY = List.of(
            ORANGE_SAND,
            ORANGE_SANDSTONE,
            ORANGE_SANDSTONE_STAIRS,
            ORANGE_SANDSTONE_SLAB,
            ORANGE_SANDSTONE_WALL,
            CUT_ORANGE_SANDSTONE,
            CUT_ORANGE_SANDSTONE_SLAB,
            CHISELED_ORANGE_SANDSTONE,
            SMOOTH_ORANGE_SANDSTONE,
            SMOOTH_ORANGE_SANDSTONE_STAIRS,
            SMOOTH_ORANGE_SANDSTONE_SLAB
    );

    /** Mondas natural ground, surface first. */
    public static final List<Block> MONDAS_GROUND = List.of(
            FROZEN_PERMAFROST,
            PERMAFROST,
            THERMAL_MOSS
    );

    /** Natural-tab petrified trunks (axis pillars). */
    public static final List<Block> PETRIFIED_NATURAL_BLOCKS = List.of(
            PETRIFIED_LOG,
            PETRIFIED_WOOD
    );

    /** Building-tab petrified set (excludes natural trunks). */
    public static final List<Block> PETRIFIED_BUILDING_BLOCKS = List.of(
            STRIPPED_PETRIFIED_LOG,
            STRIPPED_PETRIFIED_WOOD,
            PETRIFIED_PLANKS,
            PETRIFIED_STAIRS,
            PETRIFIED_SLAB,
            PETRIFIED_WALL
    );

    /** Full Skaro petrified family. */
    public static final List<Block> PETRIFIED_FAMILY = List.of(
            PETRIFIED_LOG,
            PETRIFIED_WOOD,
            STRIPPED_PETRIFIED_LOG,
            STRIPPED_PETRIFIED_WOOD,
            PETRIFIED_PLANKS,
            PETRIFIED_STAIRS,
            PETRIFIED_SLAB,
            PETRIFIED_WALL
    );

    /** Citadel decorative solids (excludes glass). */
    public static final List<Block> CITADEL_BUILDING_BLOCKS = List.of(
            CITADEL_WALL,
            CITADEL_PANEL,
            CITADEL_TILE
    );

    /** Full citadel set including glass. */
    public static final List<Block> CITADEL_FAMILY = List.of(
            CITADEL_WALL,
            CITADEL_PANEL,
            CITADEL_TILE,
            CITADEL_GLASS
    );

    public static final List<Block> AZBANTIUM_BLOCKS = List.of(
            AZBANTIUM_ORE,
            AZBANTIUM_BLOCK
    );

    /** Silver Dalekanium architecture (panel slice; grows with DWM-065). */
    public static final List<Block> SILVER_DALEKANIUM_ARCHITECTURE = List.of(
            SILVER_DALEKANIUM_PANEL,
            SILVER_DALEKANIUM_RIVETED_WALL
    );

    /** Bronze Dalekanium architecture (panel slice; grows with DWM-065). */
    public static final List<Block> BRONZE_DALEKANIUM_ARCHITECTURE = List.of(
            BRONZE_DALEKANIUM_PANEL,
            BRONZE_DALEKANIUM_RIVETED_WALL
    );

    /** Union of silver + bronze Dalekanium architecture (structure tag). */
    public static final List<Block> DALEKANIUM_ARCHITECTURE = List.of(
            SILVER_DALEKANIUM_PANEL,
            SILVER_DALEKANIUM_RIVETED_WALL,
            BRONZE_DALEKANIUM_PANEL,
            BRONZE_DALEKANIUM_RIVETED_WALL
    );

    /** Steel building blocks, in creative-tab order. The conversion chamber is separate. */
    public static final List<Block> STEEL_BUILDING_BLOCKS = List.of(
            STEEL_PLATING,
            STEEL_PLATING_STAIRS,
            STEEL_PLATING_SLAB,
            STEEL_PLATING_WALL,
            STEEL_CONTROL_PANEL,
            STEEL_GRATING,
            STEEL_PILLAR,
            STEEL_LAMP,
            STEEL_DOOR
    );

    /** Gallifrey-stone-textured ores that drop vanilla coal / raw iron / raw gold / diamond. */
    public static final List<Block> GALLIFREY_VANILLA_ORES = List.of(
            GALLIFREY_COAL_ORE,
            GALLIFREY_IRON_ORE,
            GALLIFREY_GOLD_ORE,
            GALLIFREY_DIAMOND_ORE
    );

    /** Placeable Gallifrey decorative plants (items). */
    public static final List<Block> GALLIFREY_PLANTS = List.of(
            FLOWER_OF_REMEMBRANCE,
            MOONLIGHT_BLOOM,
            SACCHARINE_CANE
    );

    /** Placeable Skaro plants (items); the Ashwheat is planted via its seeds. */
    public static final List<Block> SKARO_PLANTS = List.of(
            VARGA_PLANT,
            GRAVELIGHT_FUNGUS,
            SCORCHBRIAR,
            WRAITHREED
    );

    /** Placeable Mondas plants (items); Heatroot is planted via its root. */
    public static final List<Block> MONDAS_PLANTS = List.of(
            RIMEBLOOM,
            FROST_LICHEN,
            VENTCAP
    );

    /** Cross flowers that have potted variants. */
    public static final List<Block> GALLIFREY_CROSS_PLANTS = List.of(
            FLOWER_OF_REMEMBRANCE,
            MOONLIGHT_BLOOM
    );

    /** Potted Gallifrey flowers (no BlockItem). */
    public static final List<Block> GALLIFREY_POTTED_PLANTS = List.of(
            POTTED_FLOWER_OF_REMEMBRANCE,
            POTTED_MOONLIGHT_BLOOM
    );

    public static void initialize() {
        DWMWoodTypes.initialize();
        BlockDefinitions.registerUnclaimed();

        CompostableRegistry.INSTANCE.add(FLOWER_OF_REMEMBRANCE.asItem(), 0.65F);
        CompostableRegistry.INSTANCE.add(MOONLIGHT_BLOOM.asItem(), 0.65F);
        CompostableRegistry.INSTANCE.add(SACCHARINE_CANE.asItem(), 0.50F);
        CompostableRegistry.INSTANCE.add(SCORCHBRIAR.asItem(), 0.30F);
        CompostableRegistry.INSTANCE.add(GRAVELIGHT_FUNGUS.asItem(), 0.50F);
        CompostableRegistry.INSTANCE.add(WRAITHREED.asItem(), 0.50F);
        CompostableRegistry.INSTANCE.add(com.adamkali.dwm.item.DWMItems.ASHWHEAT_SEEDS, 0.30F);
        CompostableRegistry.INSTANCE.add(RIMEBLOOM.asItem(), 0.65F);
        CompostableRegistry.INSTANCE.add(FROST_LICHEN.asItem(), 0.50F);
        CompostableRegistry.INSTANCE.add(VENTCAP.asItem(), 0.65F);
        CompostableRegistry.INSTANCE.add(com.adamkali.dwm.item.DWMItems.HEATROOT, 0.65F);

        PlayerBlockBreakEvents.BEFORE.register((world, player, pos, state, blockEntity) ->
                !FirstDoctorConsoleBlock.isPlayerBreakDenied(state));

        AttackBlockCallback.EVENT.register((player, world, hand, pos, direction) -> {
            if (FirstDoctorConsoleBlock.isPlayerBreakDenied(world.getBlockState(pos))) {
                return InteractionResult.FAIL;
            }
            return InteractionResult.PASS;
        });

        for (RegisteredWoodFamily family : WOOD_FAMILIES) {
            WoodFamilyRegistrar.wireRuntime(family);
        }

        StrippableBlockRegistry.register(PETRIFIED_LOG, STRIPPED_PETRIFIED_LOG);
        StrippableBlockRegistry.register(PETRIFIED_WOOD, STRIPPED_PETRIFIED_WOOD);

        CreativeModeTabEvents.modifyOutputEvent(DWMCreativeTabs.BUILDING_BLOCKS).register(content -> {
            content.accept(BLACK_ROUNDEL_A);
            content.accept(BLUE_ROUNDEL_A);
            content.accept(BROWN_ROUNDEL_A);
            content.accept(CYAN_ROUNDEL_A);
            content.accept(GREEN_ROUNDEL_A);
            content.accept(LIGHT_BLUE_ROUNDEL_A);
            content.accept(LIGHT_GRAY_ROUNDEL_A);
            content.accept(LIME_ROUNDEL_A);
            content.accept(MAGENTA_ROUNDEL_A);
            content.accept(ORANGE_ROUNDEL_A);
            content.accept(PINK_ROUNDEL_A);
            content.accept(RED_ROUNDEL_A);
            content.accept(WHITE_ROUNDEL_A);
            content.accept(YELLOW_ROUNDEL_A);
            content.accept(GRAY_ROUNDEL_A);
            content.accept(PURPLE_ROUNDEL_A);
            content.accept(TEAL_ROUNDEL_A);

            content.accept(BLACK_ROUNDEL_B);
            content.accept(BLUE_ROUNDEL_B);
            content.accept(BROWN_ROUNDEL_B);
            content.accept(CYAN_ROUNDEL_B);
            content.accept(GREEN_ROUNDEL_B);
            content.accept(LIGHT_BLUE_ROUNDEL_B);
            content.accept(LIGHT_GRAY_ROUNDEL_B);
            content.accept(LIME_ROUNDEL_B);
            content.accept(MAGENTA_ROUNDEL_B);
            content.accept(ORANGE_ROUNDEL_B);
            content.accept(PINK_ROUNDEL_B);
            content.accept(RED_ROUNDEL_B);
            content.accept(WHITE_ROUNDEL_B);
            content.accept(YELLOW_ROUNDEL_B);
            content.accept(GRAY_ROUNDEL_B);
            content.accept(PURPLE_ROUNDEL_B);
            content.accept(TEAL_ROUNDEL_B);

            content.accept(BLACK_BIG_ROUNDEL_A);
            content.accept(BLUE_BIG_ROUNDEL_A);
            content.accept(BROWN_BIG_ROUNDEL_A);
            content.accept(CYAN_BIG_ROUNDEL_A);
            content.accept(GREEN_BIG_ROUNDEL_A);
            content.accept(LIGHT_BLUE_BIG_ROUNDEL_A);
            content.accept(LIGHT_GRAY_BIG_ROUNDEL_A);
            content.accept(LIME_BIG_ROUNDEL_A);
            content.accept(MAGENTA_BIG_ROUNDEL_A);
            content.accept(ORANGE_BIG_ROUNDEL_A);
            content.accept(PINK_BIG_ROUNDEL_A);
            content.accept(RED_BIG_ROUNDEL_A);
            content.accept(WHITE_BIG_ROUNDEL_A);
            content.accept(YELLOW_BIG_ROUNDEL_A);
            content.accept(GRAY_BIG_ROUNDEL_A);
            content.accept(PURPLE_BIG_ROUNDEL_A);
            content.accept(TEAL_BIG_ROUNDEL_A);

            content.accept(BLACK_BIG_ROUNDEL_B);
            content.accept(BLUE_BIG_ROUNDEL_B);
            content.accept(BROWN_BIG_ROUNDEL_B);
            content.accept(CYAN_BIG_ROUNDEL_B);
            content.accept(GREEN_BIG_ROUNDEL_B);
            content.accept(LIGHT_BLUE_BIG_ROUNDEL_B);
            content.accept(LIGHT_GRAY_BIG_ROUNDEL_B);
            content.accept(LIME_BIG_ROUNDEL_B);
            content.accept(MAGENTA_BIG_ROUNDEL_B);
            content.accept(ORANGE_BIG_ROUNDEL_B);
            content.accept(PINK_BIG_ROUNDEL_B);
            content.accept(RED_BIG_ROUNDEL_B);
            content.accept(WHITE_BIG_ROUNDEL_B);
            content.accept(YELLOW_BIG_ROUNDEL_B);
            content.accept(GRAY_BIG_ROUNDEL_B);
            content.accept(PURPLE_BIG_ROUNDEL_B);
            content.accept(TEAL_BIG_ROUNDEL_B);

            content.accept(BLACK_TARDIS_WALL);
            content.accept(BLUE_TARDIS_WALL);
            content.accept(BROWN_TARDIS_WALL);
            content.accept(CYAN_TARDIS_WALL);
            content.accept(GREEN_TARDIS_WALL);
            content.accept(LIGHT_BLUE_TARDIS_WALL);
            content.accept(LIGHT_GRAY_TARDIS_WALL);
            content.accept(LIME_TARDIS_WALL);
            content.accept(MAGENTA_TARDIS_WALL);
            content.accept(ORANGE_TARDIS_WALL);
            content.accept(PINK_TARDIS_WALL);
            content.accept(RED_TARDIS_WALL);
            content.accept(WHITE_TARDIS_WALL);
            content.accept(YELLOW_TARDIS_WALL);
            content.accept(GRAY_TARDIS_WALL);
            content.accept(PURPLE_TARDIS_WALL);
            content.accept(TEAL_TARDIS_WALL);

            content.accept(TOYOTA_WALL_PANEL);
            content.accept(TOYOTA_COPPER_TRIM);
            content.accept(TOYOTA_FLOOR_PLATE);
            content.accept(TOYOTA_FLOOR_PLATE_STAIRS);
            content.accept(TOYOTA_FLOOR_PLATE_SLAB);
            content.accept(TOYOTA_FLOOR_GRILLE);
            content.accept(TOYOTA_CIRCUIT_PANEL_STRAIGHT);
            content.accept(TOYOTA_CIRCUIT_PANEL_CORNER);
            content.accept(TOYOTA_CIRCUIT_PANEL_TEE);
            content.accept(TOYOTA_CIRCUIT_PANEL_END);
            content.accept(TOYOTA_ROUNDEL);
            content.accept(TOYOTA_RING_LIGHT);
            content.accept(TOYOTA_LED_STRIP);

            content.accept(BLACK_CHRONOPLASM_POWDER);
            content.accept(BLUE_CHRONOPLASM_POWDER);
            content.accept(BROWN_CHRONOPLASM_POWDER);
            content.accept(CYAN_CHRONOPLASM_POWDER);
            content.accept(GREEN_CHRONOPLASM_POWDER);
            content.accept(LIGHT_BLUE_CHRONOPLASM_POWDER);
            content.accept(LIGHT_GRAY_CHRONOPLASM_POWDER);
            content.accept(LIME_CHRONOPLASM_POWDER);
            content.accept(MAGENTA_CHRONOPLASM_POWDER);
            content.accept(ORANGE_CHRONOPLASM_POWDER);
            content.accept(PINK_CHRONOPLASM_POWDER);
            content.accept(RED_CHRONOPLASM_POWDER);
            content.accept(WHITE_CHRONOPLASM_POWDER);
            content.accept(YELLOW_CHRONOPLASM_POWDER);
            content.accept(GRAY_CHRONOPLASM_POWDER);
            content.accept(PURPLE_CHRONOPLASM_POWDER);
            content.accept(TEAL_CHRONOPLASM_POWDER);

            content.accept(TARDIS_CHAIR_SMALL);
            content.accept(TARDIS_CHAIR_LARGE);
            content.accept(DECORATIONAL_COLUMN);
            content.accept(TARDIS_CEILING_VENT);
            content.accept(TARDIS_GLOBE);
            content.accept(TOYOTA_CHALKBOARD);
            content.accept(TOYOTA_CHALKBOARD_EASEL);
            content.accept(TARDIS_COMPACT_SCANNER);
            content.accept(TARDIS_FULL_SCANNER);
            content.accept(TOYOTA_RAILING);
            content.accept(TIME_ROTOR_COLUMN);
            content.accept(TIME_ROTOR_CROWN);
            content.accept(TOYOTA_ARCH_RIB);
            content.accept(TOYOTA_ARCH_RIB_TOP);
            content.accept(TOYOTA_DOOR_FRAME);
            content.accept(TOYOTA_BENCH);
            content.accept(TOYOTA_HALL_DOOR_FRAME);
            content.accept(TOYOTA_HALL_RIB);
            content.accept(TOYOTA_HALL_WALL);
            content.accept(TOYOTA_HALL_WALL_LAMP);
            content.accept(TOYOTA_HALL_WALL_PIPES);
            content.accept(TOYOTA_HALL_CORNER);
            content.accept(TOYOTA_HALL_BULKHEAD);
            content.accept(TOYOTA_HALL_CEILING);

            for (Block block : GALLIFREY_STONE_BUILDING_BLOCKS) {
                content.accept(block);
            }

            for (Block block : ORANGE_SAND_BUILDING_BLOCKS) {
                content.accept(block);
            }

            for (Block block : PETRIFIED_BUILDING_BLOCKS) {
                content.accept(block);
            }

            for (Block block : CITADEL_FAMILY) {
                content.accept(block);
            }

            for (Block block : DALEKANIUM_ARCHITECTURE) {
                content.accept(block);
            }

            for (Block block : STEEL_BUILDING_BLOCKS) {
                content.accept(block);
            }

            content.accept(AZBANTIUM_BLOCK);

            for (RegisteredWoodFamily family : WOOD_FAMILIES) {
                for (Block block : family.buildingBlocks()) {
                    content.accept(block);
                }
            }
        });

        CreativeModeTabEvents.modifyOutputEvent(DWMCreativeTabs.NATURAL_BLOCKS).register(content -> {
            content.accept(GALLIFREY_GRASS_BLOCK);
            content.accept(GALLIFREY_DIRT);
            content.accept(GALLIFREY_COARSE_DIRT);
            content.accept(GALLIFREY_SAND);
            content.accept(ORANGE_SAND);
            content.accept(GALLIFREY_COBBLESTONE);
            content.accept(GALLIFREY_MOSSY_COBBLESTONE);
            content.accept(GALLIFREY_STONE);
            for (Block block : MONDAS_GROUND) {
                content.accept(block);
            }
            for (Block block : PETRIFIED_NATURAL_BLOCKS) {
                content.accept(block);
            }
            content.accept(AZBANTIUM_ORE);
            content.accept(ZEITON_ORE);
            content.accept(DALEKANIUM_ORE);
            for (Block ore : GALLIFREY_VANILLA_ORES) {
                content.accept(ore);
            }
            for (RegisteredWoodFamily family : WOOD_FAMILIES) {
                content.accept(family.blocks().log());
                if (family.blocks().leaves() != null) {
                    content.accept(family.blocks().leaves());
                }
                content.accept(family.blocks().sapling());
            }
            for (Block plant : GALLIFREY_PLANTS) {
                content.accept(plant);
            }
            for (Block plant : SKARO_PLANTS) {
                content.accept(plant);
            }
            content.accept(com.adamkali.dwm.item.DWMItems.ASHWHEAT_SEEDS);
            for (Block plant : MONDAS_PLANTS) {
                content.accept(plant);
            }
            content.accept(com.adamkali.dwm.item.DWMItems.HEATROOT);
        });

        CreativeModeTabEvents.modifyOutputEvent(DWMCreativeTabs.REDSTONE_BLOCKS).register(content -> {
            content.accept(TARDIS_DOOR_BUTTON);
            content.accept(STEEL_DOOR);
            for (RegisteredWoodFamily family : WOOD_FAMILIES) {
                content.accept(family.blocks().button());
                content.accept(family.blocks().pressurePlate());
                if (family.trapdoorOrNull() != null) {
                    content.accept(family.requireTrapdoor());
                }
                if (family.doorOrNull() != null) {
                    content.accept(family.requireDoor());
                }
            }
        });

        CreativeModeTabEvents.modifyOutputEvent(DWMCreativeTabs.FUNCTIONAL_BLOCKS).register(content -> {
            content.accept(TARDIS_BLOCK);
            content.accept(FIRST_DOCTOR_CONSOLE);
            content.accept(SERIES_7_CONSOLE);
            content.accept(STEEL_LAMP);
            content.accept(CONVERSION_CHAMBER);
        });
    }

    public static Block registerBlock(Function<BlockBehaviour.Properties, Block> factory, BlockBehaviour.Properties settings, String id) {
        return register(factory, settings, id);
    }

    public static Block registerBlockWithoutItem(Function<BlockBehaviour.Properties, Block> factory, BlockBehaviour.Properties settings, String id) {
        return registerWithoutItem(factory, settings, id);
    }

    private static Block registerStairs(Block base, String id) {
        return register(
                settings -> new StairBlock(base.defaultBlockState(), settings),
                BlockBehaviour.Properties.ofLegacyCopy(base),
                id
        );
    }

    private static Block registerSlab(Block base, String id) {
        return register(SlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(base), id);
    }

    private static Block registerWall(Block base, String id) {
        return register(WallBlock::new, BlockBehaviour.Properties.ofLegacyCopy(base), id);
    }

    private static Block register(Function<BlockBehaviour.Properties, Block> factory, BlockBehaviour.Properties settings, String id) {
        Identifier blockID = Identifier.fromNamespaceAndPath("dwm", id);
        ResourceKey<Block> blockKey = ResourceKey.create(Registries.BLOCK, blockID);
        Block block = factory.apply(settings.setId(blockKey));

        registerBlockItem(blockID, block);

        return Registry.register(BuiltInRegistries.BLOCK, blockID, block);
    }

    private static Block registerWithoutItem(Function<BlockBehaviour.Properties, Block> factory, BlockBehaviour.Properties settings, String id) {
        Identifier blockID = Identifier.fromNamespaceAndPath("dwm", id);
        ResourceKey<Block> blockKey = ResourceKey.create(Registries.BLOCK, blockID);
        Block block = factory.apply(settings.setId(blockKey));
        return Registry.register(BuiltInRegistries.BLOCK, blockID, block);
    }

    private static void registerBlockItem(Identifier blockID, Block block) {
        ResourceKey<Item> itemKey = ResourceKey.create(Registries.ITEM, blockID);
        BlockItem blockItem = new BlockItem(block, new Item.Properties().setId(itemKey));
        Registry.register(BuiltInRegistries.ITEM, itemKey, blockItem);
    }
}
