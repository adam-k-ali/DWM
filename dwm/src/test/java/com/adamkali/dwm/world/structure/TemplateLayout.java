package com.adamkali.dwm.world.structure;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CrossCollisionBlock;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.WallSide;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * A structure template authored as character-grid layers, so worldgen pieces can be reviewed and
 * regenerated without an in-game structure block.
 *
 * <p>Layers run bottom-up (y = 0 first). Each layer lists rows north to south (z), and each row
 * lists cells west to east (x). A space is structure void (the cell is left out, so terrain stays);
 * every other character must be in the legend, including air for cells that should be carved.
 *
 * <p>World generation places templates without shape updates, so fences, panes, bars and walls stay single posts
 * unless the template already has them joined up. {@code joined} works those connections out.
 */
public record TemplateLayout(String path, List<List<String>> layers, Map<Character, Cell> legend, boolean joined) {
    /** Template paths live under {@code data/dwm/structure/}. */
    public static final Path STRUCTURE_ROOT = Path.of("src/main/resources/data/dwm/structure");

    private static final Map<Direction, EnumProperty<WallSide>> WALL_SIDES = Map.of(
            Direction.NORTH, WallBlock.NORTH, Direction.EAST, WallBlock.EAST,
            Direction.SOUTH, WallBlock.SOUTH, Direction.WEST, WallBlock.WEST);

    public record Cell(BlockState state, CompoundTag nbt) {
    }

    public int sizeX() {
        return layers.getFirst().getFirst().length();
    }

    public int sizeY() {
        return layers.size();
    }

    public int sizeZ() {
        return layers.getFirst().size();
    }

    public Path file() {
        return STRUCTURE_ROOT.resolve(path + ".nbt");
    }

    /**
     * Builds the template NBT in vanilla's canonical form by round-tripping the raw layout through
     * {@link StructureTemplate#load} and {@link StructureTemplate#save}, so the output matches what a
     * structure block would save.
     */
    public CompoundTag toNbt() {
        Map<BlockState, Integer> palette = new LinkedHashMap<>();
        ListTag blocks = new ListTag();
        for (int y = 0; y < sizeY(); y++) {
            List<String> rows = layers.get(y);
            for (int z = 0; z < sizeZ(); z++) {
                String row = rows.get(z);
                for (int x = 0; x < sizeX(); x++) {
                    char symbol = row.charAt(x);
                    if (symbol == ' ') {
                        continue;
                    }
                    Cell cell = legend.get(symbol);
                    if (cell == null) {
                        throw new IllegalStateException(path + ": no legend entry for '" + symbol + "' at " + x + "," + y + "," + z);
                    }
                    CompoundTag block = new CompoundTag();
                    block.put("pos", intList(x, y, z));
                    block.putInt("state", palette.computeIfAbsent(joined ? joinedState(x, y, z) : cell.state(), state -> palette.size()));
                    if (cell.nbt() != null) {
                        block.put("nbt", cell.nbt().copy());
                    }
                    blocks.add(block);
                }
            }
        }

        ListTag paletteTag = new ListTag();
        palette.keySet().forEach(state -> paletteTag.add(NbtUtils.writeBlockState(state)));

        CompoundTag raw = new CompoundTag();
        raw.put("size", intList(sizeX(), sizeY(), sizeZ()));
        raw.put("palette", paletteTag);
        raw.put("blocks", blocks);
        raw.put("entities", new ListTag());

        StructureTemplate template = new StructureTemplate();
        template.load(BuiltInRegistries.BLOCK, raw);
        return template.save(new CompoundTag());
    }

    private BlockState joinedState(int x, int y, int z) {
        BlockState state = stateAt(x, y, z);
        if (state.getBlock() instanceof CrossCollisionBlock) {
            for (Direction side : Direction.Plane.HORIZONTAL) {
                state = state.setValue(PipeBlock.PROPERTY_BY_DIRECTION.get(side), joins(x, y, z, side));
            }
        } else if (state.getBlock() instanceof WallBlock) {
            boolean northSouth = joins(x, y, z, Direction.NORTH) && joins(x, y, z, Direction.SOUTH);
            boolean eastWest = joins(x, y, z, Direction.EAST) && joins(x, y, z, Direction.WEST);
            state = state.setValue(WallBlock.UP, northSouth == eastWest);
            for (Direction side : Direction.Plane.HORIZONTAL) {
                state = state.setValue(WALL_SIDES.get(side), joins(x, y, z, side) ? WallSide.LOW : WallSide.NONE);
            }
        }
        return state;
    }

    /** Joins the same kind of block and full blocks, as vanilla does. */
    private boolean joins(int x, int y, int z, Direction side) {
        BlockState neighbour = stateAt(x + side.getStepX(), y, z + side.getStepZ());
        return neighbour.is(stateAt(x, y, z).getBlock())
                || neighbour.isFaceSturdy(EmptyBlockGetter.INSTANCE, BlockPos.ZERO, side.getOpposite());
    }

    /** Air outside the template and where it leaves the terrain alone. */
    private BlockState stateAt(int x, int y, int z) {
        if (x < 0 || z < 0 || x >= sizeX() || z >= sizeZ() || layers.get(y).get(z).charAt(x) == ' ') {
            return Blocks.AIR.defaultBlockState();
        }
        return legend.get(layers.get(y).get(z).charAt(x)).state();
    }

    private static ListTag intList(int... values) {
        ListTag list = new ListTag();
        for (int value : values) {
            list.add(IntTag.valueOf(value));
        }
        return list;
    }

    public static Builder builder(String path) {
        return new Builder(path);
    }

    public static final class Builder {
        private final String path;
        private final Map<Character, Cell> legend = new LinkedHashMap<>();
        private final List<List<String>> layers = new ArrayList<>();

        private boolean joined;

        private Builder(String path) {
            this.path = path;
        }

        public Builder legend(char symbol, BlockState state) {
            return legend(symbol, state, null);
        }

        public Builder legend(char symbol, BlockState state, CompoundTag nbt) {
            if (symbol == ' ' || legend.putIfAbsent(symbol, new Cell(state, nbt)) != null) {
                throw new IllegalArgumentException(path + ": legend symbol '" + symbol + "' is reserved or reused");
            }
            return this;
        }

        /** Joins fences, panes, bars and walls to their neighbours; see {@link TemplateLayout}. */
        public Builder joined() {
            joined = true;
            return this;
        }

        public Builder layer(String... rows) {
            layers.add(List.of(rows));
            return this;
        }

        public TemplateLayout build() {
            if (layers.isEmpty()) {
                throw new IllegalStateException(path + ": template has no layers");
            }
            int width = layers.getFirst().getFirst().length();
            int depth = layers.getFirst().size();
            for (int y = 0; y < layers.size(); y++) {
                List<String> rows = layers.get(y);
                if (rows.size() != depth) {
                    throw new IllegalStateException(path + ": layer " + y + " has " + rows.size() + " rows, expected " + depth);
                }
                for (int z = 0; z < depth; z++) {
                    if (rows.get(z).length() != width) {
                        throw new IllegalStateException(path + ": layer " + y + " row " + z + " has width " + rows.get(z).length() + ", expected " + width);
                    }
                }
            }
            return new TemplateLayout(path, List.copyOf(layers), Map.copyOf(legend), joined);
        }
    }
}
