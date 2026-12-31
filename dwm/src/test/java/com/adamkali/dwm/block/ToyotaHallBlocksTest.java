package com.adamkali.dwm.block;

import com.adamkali.dwm.MinecraftTestBootstrap;
import com.adamkali.dwm.block.ToyotaHallFrameBlock.Part;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.CollisionContext;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

/** The Toyota hallway blocks: angled walls (four rows), half frames (twelve parts) and the bulkhead. */
class ToyotaHallBlocksTest {
    private static final Path ASSETS = Path.of("src/client/resources/assets/dwm");
    private static Map<String, Block> blocks;

    @BeforeAll
    static void bootstrap() {
        MinecraftTestBootstrap.ensure();
        blocks = Map.of(
                "toyota_hall_door_frame", DWMBlocks.TOYOTA_HALL_DOOR_FRAME,
                "toyota_hall_rib", DWMBlocks.TOYOTA_HALL_RIB,
                "toyota_hall_wall", DWMBlocks.TOYOTA_HALL_WALL,
                "toyota_hall_wall_lamp", DWMBlocks.TOYOTA_HALL_WALL_LAMP,
                "toyota_hall_corner", DWMBlocks.TOYOTA_HALL_CORNER,
                "toyota_hall_wall_pipes", DWMBlocks.TOYOTA_HALL_WALL_PIPES,
                "toyota_hall_bulkhead", DWMBlocks.TOYOTA_HALL_BULKHEAD);
    }

    @Test
    void onlyTheLampRowsAreLit() {
        for (int row = 0; row < 4; row++) {
            assertEquals(row % 2 == 1 ? 14 : 0,
                    DWMBlocks.TOYOTA_HALL_WALL_LAMP.defaultBlockState().setValue(ToyotaHallWallBlock.ROW, row).getLightEmission(), "row " + row);
            assertEquals(0, DWMBlocks.TOYOTA_HALL_WALL.defaultBlockState().setValue(ToyotaHallWallBlock.ROW, row).getLightEmission());
        }
    }

    @Test
    void wallRowsCountUpThenStartAgain() {
        assertEquals(List.of(1, 2, 3, 0), Stream.of(0, 1, 2, 3).map(ToyotaHallWallBlock::nextRow).toList());
    }

    @Test
    void framePartsFollowTheFrameAroundThem() {
        assertEquals(Part.LEFT_0, ToyotaHallFrameBlock.partFor((across, up) -> null, false));
        assertEquals(Part.RIGHT_0, ToyotaHallFrameBlock.partFor((across, up) -> null, true));
        assertEquals(Part.LEFT_2, partBeside(0, -1, Part.LEFT_1));
        assertEquals(Part.RIGHT_3, partBeside(0, -1, Part.RIGHT_2));
        assertEquals(Part.LEFT_0, partBeside(0, -1, Part.LEFT_3), "a finished jamb is not continued");
        assertEquals(Part.HEADER_0, partBeside(-1, -1, Part.LEFT_3));
        assertEquals(Part.HEADER_3, partBeside(1, -1, Part.RIGHT_3));
        assertEquals(Part.HEADER_2, partBeside(-1, 0, Part.HEADER_1));
        assertEquals(Part.HEADER_1, partBeside(1, 0, Part.HEADER_2));
        assertEquals(Part.RIGHT_0, partBeside(-5, 0, Part.LEFT_0), "across a 4-wide opening");
        assertEquals(Part.LEFT_0, partBeside(5, 0, Part.RIGHT_0));
    }

    private static Part partBeside(int x, int y, Part part) {
        return ToyotaHallFrameBlock.partFor((across, up) -> across == x && up == y ? part : null, false);
    }

    @Test
    void mirroringSwapsTheSidesOfAFrame() {
        BlockState left = DWMBlocks.TOYOTA_HALL_RIB.defaultBlockState().setValue(ToyotaHallFrameBlock.PART, Part.LEFT_2);
        assertEquals(Part.RIGHT_2, left.mirror(Mirror.FRONT_BACK).getValue(ToyotaHallFrameBlock.PART));
        assertEquals(Part.RIGHT_2, left.mirror(Mirror.LEFT_RIGHT).getValue(ToyotaHallFrameBlock.PART));
        assertEquals(left, left.mirror(Mirror.NONE));
        BlockState header = left.setValue(ToyotaHallFrameBlock.PART, Part.HEADER_0);
        assertEquals(Part.HEADER_3, header.mirror(Mirror.FRONT_BACK).getValue(ToyotaHallFrameBlock.PART));
    }

    @Test
    void jambsReachIntoTheOpeningFromTheirOwnSide() {
        // Facing north the viewer's left is west, so a left jamb reaches east of its block and hugs the north side.
        AABB left = shape(Direction.NORTH, Part.LEFT_0);
        assertEquals(0, left.minX, 1e-6);
        assertTrue(left.maxX > 1, "reaches into the opening: " + left);
        AABB right = shape(Direction.NORTH, Part.RIGHT_0);
        assertTrue(right.minX < 0 && right.maxX < 1.0001, "mirrored: " + right);
        // Facing east, left is north, so it reaches south.
        AABB east = shape(Direction.EAST, Part.LEFT_0);
        assertEquals(0, east.minZ, 1e-6);
        assertTrue(east.maxZ > 1, "turned: " + east);
    }

    @Test
    void theOpeningStaysWideAndTallEnoughToWalkThrough() {
        for (Part part : Part.values()) {
            AABB box = shape(Direction.NORTH, part);
            if (part.isHeader()) {
                assertTrue(box.minY >= -1, part + " hangs below the shoulder: " + box);
            } else {
                // Each jamb reaches at most one block into the four-wide opening, leaving two clear.
                assertTrue(box.getXsize() <= 2, part + ": " + box);
            }
        }
    }

    private static AABB shape(Direction facing, Part part) {
        return DWMBlocks.TOYOTA_HALL_DOOR_FRAME.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, facing)
                .setValue(ToyotaHallFrameBlock.PART, part)
                .getShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO, CollisionContext.empty()).bounds();
    }

    @Test
    void cornerPostStandsInTheCornerLookedAt() {
        // Looking north-west (between yaw 90, west, and 180, north) from the crossing puts up its north-west post.
        assertEquals(Direction.SOUTH, ToyotaHallCornerBlock.facingForYaw(135));
        assertEquals(Direction.WEST, ToyotaHallCornerBlock.facingForYaw(-135), "north-east");
        assertEquals(Direction.NORTH, ToyotaHallCornerBlock.facingForYaw(-45), "south-east");
        assertEquals(Direction.EAST, ToyotaHallCornerBlock.facingForYaw(45), "south-west");

        // The north-west post's ribs reach east and south, into the crossing.
        BlockState northWest = DWMBlocks.TOYOTA_HALL_CORNER.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, Direction.SOUTH);
        AABB box = northWest.getShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO, CollisionContext.empty()).bounds();
        assertTrue(box.minX > -1e-6 && box.minZ > -1e-6 && box.maxX > 1 && box.maxZ > 1, box.toString());
        assertEquals(Direction.WEST, northWest.mirror(Mirror.FRONT_BACK).getValue(HorizontalDirectionalBlock.FACING));
        assertEquals(Direction.EAST, northWest.mirror(Mirror.LEFT_RIGHT).getValue(HorizontalDirectionalBlock.FACING));
        assertEquals(14, northWest.setValue(ToyotaHallWallBlock.ROW, 1).getLightEmission());
    }

    @Test
    void bulkheadCanPlugACorridorDoorway() {
        assertTrue(DWMBlocks.TOYOTA_HALL_BULKHEAD.defaultBlockState().isCollisionShapeFullBlock(EmptyBlockGetter.INSTANCE, BlockPos.ZERO));
    }

    @Test
    void pipesReachOnlyAcrossTheGapBesideAFrame() {
        BlockState pipes = DWMBlocks.TOYOTA_HALL_WALL_PIPES.defaultBlockState();
        BlockState rib = DWMBlocks.TOYOTA_HALL_RIB.defaultBlockState();
        BlockState far = rib.setValue(HorizontalDirectionalBlock.FACING, Direction.WEST);
        BlockState near = rib.setValue(HorizontalDirectionalBlock.FACING, Direction.EAST);
        assertTrue(ToyotaHallPipeWallBlock.connect(pipes, Direction.WEST, far).getValue(ToyotaHallPipeWallBlock.LEFT));
        assertFalse(ToyotaHallPipeWallBlock.connect(pipes, Direction.WEST, near).getValue(ToyotaHallPipeWallBlock.LEFT), "frame already touches");
        assertTrue(ToyotaHallPipeWallBlock.connect(pipes, Direction.EAST, near).getValue(ToyotaHallPipeWallBlock.RIGHT));
        assertEquals(pipes, ToyotaHallPipeWallBlock.connect(pipes, Direction.UP, far));
    }

    @Test
    void everyStateHasAModel() throws IOException {
        for (var entry : blocks.entrySet()) {
            JsonObject json = read(ASSETS.resolve("blockstates/" + entry.getKey() + ".json"));
            for (BlockState state : entry.getValue().getStateDefinition().getPossibleStates()) {
                int applied = 0;
                if (json.has("variants")) {
                    for (var variant : json.getAsJsonObject("variants").entrySet()) {
                        boolean matches = Stream.of(variant.getKey().split(",")).allMatch(pair -> matches(state, pair.split("=")[0], pair.split("=")[1]));
                        applied += matches ? checkModel(variant.getValue()) : 0;
                    }
                    assertEquals(1, applied, state.toString());
                } else {
                    for (JsonElement part : json.getAsJsonArray("multipart")) {
                        boolean matches = part.getAsJsonObject().getAsJsonObject("when").entrySet().stream()
                                .allMatch(when -> matches(state, when.getKey(), when.getValue().getAsString()));
                        applied += matches ? checkModel(part.getAsJsonObject().get("apply")) : 0;
                    }
                    assertTrue(applied >= 1, state.toString());
                }
            }
        }
    }

    private static boolean matches(BlockState state, String name, String value) {
        Property<?> property = state.getBlock().getStateDefinition().getProperty(name);
        assertNotNull(property, state + " has no " + name);
        return valueName(state, property).equals(value);
    }

    private static <T extends Comparable<T>> String valueName(BlockState state, Property<T> property) {
        return property.getName(state.getValue(property));
    }

    private static int checkModel(JsonElement variant) {
        String model = variant.getAsJsonObject().get("model").getAsString();
        assertTrue(Files.isRegularFile(ASSETS.resolve("models/" + model.substring("dwm:".length()) + ".json")), model);
        return 1;
    }

    /** Minecraft rejects elements outside -16..32, and UVs outside the sprite would show a neighbouring texture. */
    @Test
    void modelsStayInsideTheFormatsLimits() throws IOException {
        int checked = 0;
        try (Stream<Path> files = Files.list(ASSETS.resolve("models/block"))) {
            for (Path file : files.filter(f -> f.getFileName().toString().startsWith("toyota_hall_")).toList()) {
                JsonObject model = read(file);
                for (JsonElement texture : model.getAsJsonObject("textures").asMap().values()) {
                    String path = texture.getAsString().substring("dwm:".length());
                    assertTrue(Files.isRegularFile(ASSETS.resolve("textures/" + path + ".png")), file + ": " + path);
                }
                for (JsonElement element : model.getAsJsonArray("elements")) {
                    for (String corner : List.of("from", "to")) {
                        for (JsonElement v : element.getAsJsonObject().getAsJsonArray(corner)) {
                            assertTrue(v.getAsFloat() >= -16 && v.getAsFloat() <= 32, file + " " + element);
                        }
                    }
                    for (JsonElement face : element.getAsJsonObject().getAsJsonObject("faces").asMap().values()) {
                        for (JsonElement v : face.getAsJsonObject().getAsJsonArray("uv")) {
                            assertTrue(v.getAsFloat() >= 0 && v.getAsFloat() <= 16, file + " " + element);
                        }
                    }
                }
                checked++;
            }
        }
        assertTrue(checked > 40, "models found: " + checked);
    }

    @Test
    void everyBlockHasAnItem() throws IOException {
        for (String id : Stream.concat(blocks.keySet().stream(), Stream.of("toyota_hall_ceiling")).toList()) {
            String model = read(ASSETS.resolve("items/" + id + ".json")).getAsJsonObject("model").get("model").getAsString();
            Path file = Path.of("models", model.substring("dwm:".length()) + ".json");
            assertTrue(Files.isRegularFile(ASSETS.resolve(file)), id + ": " + model);
        }
    }

    private static JsonObject read(Path path) throws IOException {
        return JsonParser.parseString(Files.readString(path)).getAsJsonObject();
    }
}
