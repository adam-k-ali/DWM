package com.adamkali.dwm.block;

import com.adamkali.dwm.block.plant.VentcapBlock;
import net.minecraft.core.Direction;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

public class DWMBlockSettings {
    /** Dynamic shape: it depends on the shell variant, facing and doors. {@code forceSolidOn} keeps water out. */
    public static final BlockBehaviour.Properties TARDIS_BLOCK = BlockBehaviour.Properties.of().strength(-1.0F, 3600000.8F)
            .noOcclusion().dynamicShape().forceSolidOn().noTerrainParticles();
    public static final BlockBehaviour.Properties TARDIS_SHELL_PART = BlockBehaviour.Properties.of().strength(-1.0F, 3600000.8F)
            .noOcclusion().dynamicShape().forceSolidOn().noLootTable().pushReaction(PushReaction.IMMOVEABLE).noTerrainParticles()
            .isSuffocating((state, level, pos) -> false).isViewBlocking((state, level, pos, nearPlane) -> false);
    public static final BlockBehaviour.Properties TARDIS_INTERIOR_DOOR = BlockBehaviour.Properties.of().strength(-1.0F, 3600000.8F).noOcclusion();
    public static final BlockBehaviour.Properties FIRST_DOCTOR_CONSOLE = BlockBehaviour.Properties.of()
            .strength(-1.0F, 3600000.8F)
            .noOcclusion()
            .lightLevel(state -> 15);
    /** Fresh properties for the Series 7 console (a shared instance would be mutated by {@code setId}). */
    public static BlockBehaviour.Properties series7Console() {
        return BlockBehaviour.Properties.of()
                .strength(-1.0F, 3600000.8F)
                .noOcclusion()
                .lightLevel(state -> Series7ConsoleBlock.LIGHT_LEVEL);
    }
    public static final BlockBehaviour.Properties BUTTON_SETTINGS = BlockBehaviour.Properties.of().strength(0.5F).sound(SoundType.STONE).noCollision();

    /** Breakable interior decor props (chairs, column, globe, scanners). */
    public static final BlockBehaviour.Properties TARDIS_DECOR_SETTINGS =
            BlockBehaviour.Properties.of().strength(2.0F, 3.0F).sound(SoundType.METAL).noOcclusion();

    /** Fresh properties for the chalkboard and easel (wood and slate, no occlusion). */
    public static BlockBehaviour.Properties chalkboard() {
        return BlockBehaviour.Properties.of()
                .strength(1.0F, 2.0F)
                .sound(SoundType.WOOD)
                .noOcclusion();
    }

    /** Fresh properties for the Toyota railing: thin silver bars (a shared instance would be mutated by {@code setId}). */
    public static BlockBehaviour.Properties toyotaRailing() {
        return BlockBehaviour.Properties.of()
                .strength(2.0F, 3.0F)
                .sound(SoundType.METAL)
                .noOcclusion();
    }

    /** Fresh properties for a Toyota interior decor block (a shared instance would be mutated by {@code setId}). */
    public static BlockBehaviour.Properties toyotaDecor(int lightLevel) {
        return BlockBehaviour.Properties.of()
                .strength(2.0F, 3.0F)
                .sound(SoundType.METAL)
                .noOcclusion()
                .lightLevel(state -> lightLevel);
    }

    /** Fresh properties for ceiling vent (avoids shared setId mutation; emits light). */
    public static BlockBehaviour.Properties tardisCeilingVent() {
        return BlockBehaviour.Properties.of()
                .strength(2.0F, 3.0F)
                .sound(SoundType.METAL)
                .noOcclusion()
                .lightLevel(state -> 12);
    }

    public static final BlockBehaviour.Properties CITADEL = BlockBehaviour.Properties.of()
            .mapColor(MapColor.STONE)
            .instrument(NoteBlockInstrument.BASEDRUM)
            .requiresCorrectToolForDrops()
            .strength(1.5F, 6.0F)
            .sound(SoundType.STONE);

    public static final BlockBehaviour.Properties CITADEL_GLASS = BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_BLACK)
            .instrument(NoteBlockInstrument.HAT)
            .strength(0.3F)
            .sound(SoundType.GLASS)
            .noOcclusion()
            .isValidSpawn((state, world, pos, type) -> false)
            .isRedstoneConductor((state, world, pos) -> false)
            .isSuffocating((state, world, pos) -> false)
            .isViewBlocking((state, world, pos, nearPlane) -> false);

    public static final MapColor ASH_PLANKS_COLOR = MapColor.TERRACOTTA_WHITE;
    public static final MapColor ASH_BARK_COLOR = MapColor.TERRACOTTA_GRAY;
    public static final MapColor DARK_ASH_PLANKS_COLOR = MapColor.TERRACOTTA_BROWN;
    public static final MapColor DARK_ASH_BARK_COLOR = MapColor.TERRACOTTA_GRAY;

    /** Fresh properties for each Gallifrey cross flower (avoids shared setId mutation). */
    public static BlockBehaviour.Properties gallifreyCrossPlant() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.PLANT)
                .noCollision()
                .instabreak()
                .sound(SoundType.GRASS)
                .offsetType(BlockBehaviour.OffsetType.XZ)
                .pushReaction(PushReaction.POPPED);
    }

    public static BlockBehaviour.Properties gallifreyPottedPlant() {
        return BlockBehaviour.Properties.of()
                .instabreak()
                .noOcclusion()
                .pushReaction(PushReaction.POPPED);
    }

    public static BlockBehaviour.Properties saccharineCane() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.PLANT)
                .noCollision()
                .instabreak()
                .sound(SoundType.GRASS)
                .pushReaction(PushReaction.POPPED);
    }

    /** Fresh properties for Skaro ground plants (scorchbriar, Varga). */
    public static BlockBehaviour.Properties skaroPlant() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.COLOR_BROWN)
                .noCollision()
                .instabreak()
                .sound(SoundType.GRASS)
                .offsetType(BlockBehaviour.OffsetType.XZ)
                .pushReaction(PushReaction.POPPED);
    }

    /** Gravelight: dim glow (light 3), no ambient radiation logic. */
    public static BlockBehaviour.Properties gravelightFungus() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.COLOR_GREEN)
                .noCollision()
                .instabreak()
                .sound(SoundType.FUNGUS)
                .lightLevel(state -> 3)
                .offsetType(BlockBehaviour.OffsetType.XZ)
                .pushReaction(PushReaction.POPPED);
    }

    public static BlockBehaviour.Properties wraithreed() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.COLOR_GREEN)
                .noCollision()
                .instabreak()
                .sound(SoundType.GRASS)
                .pushReaction(PushReaction.POPPED);
    }

    public static BlockBehaviour.Properties ashwheat() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.PLANT)
                .noCollision()
                .randomTicks()
                .instabreak()
                .sound(SoundType.CROP)
                .pushReaction(PushReaction.POPPED);
    }

    /** Fresh properties for Mondas surface plants (rimebloom, frost lichen). */
    public static BlockBehaviour.Properties mondasPlant() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.ICE)
                .noCollision()
                .instabreak()
                .sound(SoundType.GRASS)
                .pushReaction(PushReaction.POPPED);
    }

    public static BlockBehaviour.Properties ventcap() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.COLOR_ORANGE)
                .noCollision()
                .instabreak()
                .sound(SoundType.FUNGUS)
                .lightLevel(state -> VentcapBlock.LIGHT_LEVEL)
                .offsetType(BlockBehaviour.OffsetType.XZ)
                .pushReaction(PushReaction.POPPED);
    }

    public static BlockBehaviour.Properties heatroot() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.COLOR_ORANGE)
                .noCollision()
                .randomTicks()
                .instabreak()
                .sound(SoundType.CROP)
                .pushReaction(PushReaction.POPPED);
    }

    /** Fresh properties for azbantium ore/block (harder than obsidian; avoids shared setId mutation). */
    public static BlockBehaviour.Properties azbantium() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.COLOR_LIGHT_BLUE)
                .instrument(NoteBlockInstrument.BASEDRUM)
                .requiresCorrectToolForDrops()
                .strength(55.0F, 1200.0F)
                .sound(SoundType.METAL);
    }

    /** Fresh properties for Gallifrey-stone vanilla ores (vanilla ore hardness; avoids shared setId mutation). */
    public static BlockBehaviour.Properties gallifreyVanillaOre() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.TERRACOTTA_ORANGE)
                .instrument(NoteBlockInstrument.BASEDRUM)
                .requiresCorrectToolForDrops()
                .strength(3.0F)
                .sound(SoundType.STONE);
    }

    /** Skaro dalekanium ore in vanilla stone (iron hardness; avoids shared setId mutation). */
    public static BlockBehaviour.Properties dalekaniumOre() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.COLOR_LIGHT_GRAY)
                .instrument(NoteBlockInstrument.BASEDRUM)
                .requiresCorrectToolForDrops()
                .strength(3.0F)
                .sound(SoundType.STONE);
    }

    /** Alloy Dalekanium architecture solids (panel, riveted wall, …). */
    public static BlockBehaviour.Properties dalekaniumMetal(MapColor mapColor) {
        return BlockBehaviour.Properties.of()
                .mapColor(mapColor)
                .instrument(NoteBlockInstrument.IRON_XYLOPHONE)
                .requiresCorrectToolForDrops()
                .strength(4.0F, 10.0F)
                .sound(SoundType.METAL);
    }

    /** See-through steel floor: water, light and sight pass like a copper grate, and mobs cannot spawn on it. */
    public static BlockBehaviour.Properties steelGrating(Block plating) {
        return BlockBehaviour.Properties.ofLegacyCopy(plating)
                .noOcclusion()
                .isValidSpawn((state, world, pos, type) -> false)
                .isRedstoneConductor((state, world, pos) -> false)
                .isSuffocating((state, world, pos) -> false)
                .isViewBlocking((state, world, pos, nearPlane) -> false);
    }

    /** Same as the vanilla iron door, which drops without the right tool. */
    public static BlockBehaviour.Properties steelDoor() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .strength(5.0F)
                .noOcclusion()
                .pushReaction(PushReaction.POPPED);
    }

    /** Steel cabinet lit from its ceiling, so only the upper half gives light. */
    public static BlockBehaviour.Properties conversionChamber(Block plating) {
        return BlockBehaviour.Properties.ofLegacyCopy(plating)
                .noOcclusion()
                .lightLevel(ConversionChamberBlock::lightLevel)
                .pushReaction(PushReaction.POPPED);
    }

    public static BlockBehaviour.Properties ashLog(MapColor topMapColor, MapColor sideMapColor) {
        return BlockBehaviour.Properties.of()
                .mapColor(state -> state.hasProperty(net.minecraft.world.level.block.RotatedPillarBlock.AXIS)
                        && state.getValue(net.minecraft.world.level.block.RotatedPillarBlock.AXIS) == Direction.Axis.Y
                        ? topMapColor
                        : sideMapColor)
                .instrument(NoteBlockInstrument.BASS)
                .strength(2.0F)
                .sound(SoundType.WOOD)
                .ignitedByLava();
    }

    public static final MapColor PETRIFIED_PLANKS_COLOR = MapColor.COLOR_GRAY;
    public static final MapColor PETRIFIED_BARK_COLOR = MapColor.TERRACOTTA_GRAY;

    /** Mineralized Skaro petrified wood — pickaxe, nonflammable (no {@code ignitedByLava}). */
    public static BlockBehaviour.Properties petrified() {
        return BlockBehaviour.Properties.of()
                .mapColor(PETRIFIED_PLANKS_COLOR)
                .instrument(NoteBlockInstrument.BASEDRUM)
                .requiresCorrectToolForDrops()
                .strength(2.0F, 6.0F)
                .sound(SoundType.BASALT);
    }

    /** Axis-aware petrified log/wood properties (nonflammable, pickaxe). */
    public static BlockBehaviour.Properties petrifiedLog(MapColor topMapColor, MapColor sideMapColor) {
        return BlockBehaviour.Properties.of()
                .mapColor(state -> state.hasProperty(net.minecraft.world.level.block.RotatedPillarBlock.AXIS)
                        && state.getValue(net.minecraft.world.level.block.RotatedPillarBlock.AXIS) == Direction.Axis.Y
                        ? topMapColor
                        : sideMapColor)
                .instrument(NoteBlockInstrument.BASEDRUM)
                .requiresCorrectToolForDrops()
                .strength(2.0F, 6.0F)
                .sound(SoundType.BASALT);
    }
}
