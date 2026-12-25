package com.adamkali.dwm.gametest;

import com.adamkali.dwm.DWMReference;
import com.adamkali.dwm.block.ConversionChamberBlock;
import com.adamkali.dwm.block.DWMBlocks;
import com.adamkali.dwm.item.DWMItems;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Steel building blocks: recipes, tool rules, the redstone door and the two-block conversion chamber. */
public class SteelBlocksGameTests {
    private static final BlockPos FLOOR = new BlockPos(2, 1, 2);
    private static final BlockPos LOWER = FLOOR.above();
    private static final BlockPos UPPER = LOWER.above();

    @GameTest(structure = "fabric-gametest-api-v1:empty")
    public void steelRecipesCraft(GameTestHelper context) {
        Item ingot = DWMItems.STEEL_INGOT;
        Item scrap = DWMItems.STEEL_SCRAP;
        Item component = DWMItems.CYBER_COMPONENT;
        Block plating = DWMBlocks.STEEL_PLATING;

        assertCrafts(context, "steel_ingot_from_steel_scrap", grid(2, 2, scrap, scrap, scrap, scrap), ingot, 1);
        assertCrafts(context, "steel_plating", grid(2, 2, ingot, ingot, ingot, ingot), plating.asItem(), 8);
        assertCrafts(context, "steel_door", grid(2, 3, ingot, ingot, ingot, ingot, ingot, ingot),
                DWMBlocks.STEEL_DOOR.asItem(), 3);
        assertCrafts(context, "steel_control_panel", grid(3, 3,
                plating, plating, plating,
                plating, Items.REDSTONE, plating,
                plating, plating, plating), DWMBlocks.STEEL_CONTROL_PANEL.asItem(), 8);
        assertCrafts(context, "steel_grating", grid(3, 3,
                Items.AIR, plating, Items.AIR,
                plating, Items.AIR, plating,
                Items.AIR, plating, Items.AIR), DWMBlocks.STEEL_GRATING.asItem(), 4);
        assertCrafts(context, "steel_pillar", grid(1, 2, plating, plating), DWMBlocks.STEEL_PILLAR.asItem(), 2);
        assertCrafts(context, "steel_lamp", grid(3, 3,
                plating, Items.GLASS, plating,
                Items.GLASS, component, Items.GLASS,
                plating, Items.GLASS, plating), DWMBlocks.STEEL_LAMP.asItem(), 4);
        assertCrafts(context, "conversion_chamber", grid(3, 3,
                ingot, component, ingot,
                DWMBlocks.STEEL_LAMP, Items.GLASS, DWMBlocks.STEEL_LAMP,
                ingot, DWMBlocks.STEEL_CONTROL_PANEL, ingot), DWMBlocks.CONVERSION_CHAMBER.asItem(), 1);
        context.succeed();
    }

    @GameTest(structure = "fabric-gametest-api-v1:empty")
    public void solidSteelNeedsAStonePickaxe(GameTestHelper context) {
        ItemStack stone = new ItemStack(Items.STONE_PICKAXE);
        ItemStack wood = new ItemStack(Items.WOODEN_PICKAXE);
        for (Block block : DWMBlocks.STEEL_BUILDING_BLOCKS) {
            if (block == DWMBlocks.STEEL_DOOR) {
                continue;
            }
            assertToolRule(block, stone, wood);
        }
        assertToolRule(DWMBlocks.CONVERSION_CHAMBER, stone, wood);
        context.succeed();
    }

    @GameTest(structure = "fabric-gametest-api-v1:empty")
    public void doorOpensWithRedstoneOnly(GameTestHelper context) {
        context.setBlock(FLOOR, Blocks.STONE);
        Player player = context.makeMockPlayer(GameType.SURVIVAL);
        placeItemOnBlock(context, player, DWMBlocks.STEEL_DOOR.asItem(), FLOOR, Direction.UP);
        context.assertBlockPresent(DWMBlocks.STEEL_DOOR, LOWER);
        context.assertBlockPresent(DWMBlocks.STEEL_DOOR, UPPER);

        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        context.useBlock(LOWER, player);
        context.assertBlockProperty(LOWER, DoorBlock.OPEN, false);

        BlockPos power = LOWER.east();
        context.setBlock(power, Blocks.REDSTONE_BLOCK);
        context.assertBlockProperty(LOWER, DoorBlock.OPEN, true);
        context.assertBlockProperty(UPPER, DoorBlock.OPEN, true);
        context.setBlock(power, Blocks.AIR);
        context.assertBlockProperty(LOWER, DoorBlock.OPEN, false);
        context.succeed();
    }

    @GameTest(structure = "fabric-gametest-api-v1:empty")
    public void lampLightsTheBlocksAroundIt(GameTestHelper context) {
        context.setBlock(LOWER, DWMBlocks.STEEL_LAMP);
        context.succeedWhen(() -> {
            int light = context.getLevel().getBrightness(LightLayer.BLOCK, context.absolutePos(UPPER));
            context.assertTrue(light == 13, "Expected light 13 beside the steel lamp but got " + light);
        });
    }

    @GameTest(structure = "fabric-gametest-api-v1:empty")
    public void chamberPlacesBothHalvesFacingThePlayer(GameTestHelper context) {
        Player player = placeChamber(context);
        context.assertBlockProperty(LOWER, ConversionChamberBlock.HALF, DoubleBlockHalf.LOWER);
        context.assertBlockProperty(UPPER, ConversionChamberBlock.HALF, DoubleBlockHalf.UPPER);
        Direction front = player.getDirection().getOpposite();
        context.assertBlockProperty(LOWER, ConversionChamberBlock.FACING, front);
        context.assertBlockProperty(UPPER, ConversionChamberBlock.FACING, front);
        context.succeed();
    }

    @GameTest(structure = "fabric-gametest-api-v1:empty")
    public void chamberNeedsRoomAbove(GameTestHelper context) {
        context.setBlock(FLOOR, Blocks.STONE);
        context.setBlock(UPPER, Blocks.STONE);
        Player player = context.makeMockPlayer(GameType.SURVIVAL);
        BlockPos floor = context.absolutePos(FLOOR);
        ItemStack stack = new ItemStack(DWMBlocks.CONVERSION_CHAMBER);
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        stack.useOn(new UseOnContext(player, InteractionHand.MAIN_HAND,
                new BlockHitResult(Vec3.atCenterOf(floor), Direction.UP, floor, false)));
        context.assertBlockPresent(Blocks.AIR, LOWER);
        context.assertBlockPresent(Blocks.STONE, UPPER);
        context.succeed();
    }

    @GameTest(structure = "fabric-gametest-api-v1:empty")
    public void breakingTheTopHalfDropsOneChamber(GameTestHelper context) {
        breakChamber(context, UPPER, GameType.SURVIVAL, Items.IRON_PICKAXE, 1);
    }

    @GameTest(structure = "fabric-gametest-api-v1:empty")
    public void breakingTheBottomHalfDropsOneChamber(GameTestHelper context) {
        breakChamber(context, LOWER, GameType.SURVIVAL, Items.IRON_PICKAXE, 1);
    }

    @GameTest(structure = "fabric-gametest-api-v1:empty")
    public void breakingTheTopHalfByHandDropsNothing(GameTestHelper context) {
        breakChamber(context, UPPER, GameType.SURVIVAL, Items.AIR, 0);
    }

    @GameTest(structure = "fabric-gametest-api-v1:empty")
    public void breakingTheTopHalfInCreativeDropsNothing(GameTestHelper context) {
        breakChamber(context, UPPER, GameType.CREATIVE, Items.IRON_PICKAXE, 0);
    }

    private static Player placeChamber(GameTestHelper context) {
        context.setBlock(FLOOR, Blocks.STONE);
        Player player = context.makeMockPlayer(GameType.SURVIVAL);
        placeItemOnBlock(context, player, DWMBlocks.CONVERSION_CHAMBER.asItem(), FLOOR, Direction.UP);
        return player;
    }

    private static void breakChamber(GameTestHelper context, BlockPos half, GameType mode, Item tool, int expectedDrops) {
        placeChamber(context);
        ServerPlayer player = context.makeMockServerPlayerInLevel();
        player.setGameMode(mode);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(tool));
        player.gameMode.destroyBlock(context.absolutePos(half));

        context.assertBlockPresent(Blocks.AIR, LOWER);
        context.assertBlockPresent(Blocks.AIR, UPPER);
        int drops = context.getEntities(EntityTypes.ITEM).stream()
                .filter(entity -> entity.getItem().is(DWMBlocks.CONVERSION_CHAMBER.asItem()))
                .mapToInt(entity -> entity.getItem().getCount())
                .sum();
        if (drops != expectedDrops) {
            throw new AssertionError("Expected " + expectedDrops + " conversion chamber drops but got " + drops);
        }
        context.succeed();
    }

    private static void assertToolRule(Block block, ItemStack accepted, ItemStack rejected) {
        BlockState state = block.defaultBlockState();
        if (!state.requiresCorrectToolForDrops() || !accepted.isCorrectToolForDrops(state) || rejected.isCorrectToolForDrops(state)) {
            throw new AssertionError(block + " should drop for a stone pickaxe and not a wooden one");
        }
    }

    private static void assertCrafts(
            GameTestHelper context,
            String recipePath,
            CraftingInput input,
            Item expected,
            int count
    ) {
        ServerLevel world = context.getLevel();
        RecipeManager recipes = world.getServer().getRecipeManager();
        ResourceKey<Recipe<?>> key = ResourceKey.create(
                Registries.RECIPE,
                Identifier.fromNamespaceAndPath(DWMReference.MOD_ID, recipePath)
        );
        Optional<RecipeHolder<?>> byId = recipes.byKey(key);
        if (byId.isEmpty()) {
            throw new AssertionError("Missing recipe dwm:" + recipePath);
        }
        if (!(byId.get().value() instanceof CraftingRecipe craftingRecipe)) {
            throw new AssertionError("Recipe dwm:" + recipePath + " is not a crafting recipe");
        }
        if (!craftingRecipe.matches(input, world)) {
            throw new AssertionError("Recipe dwm:" + recipePath + " did not match crafted input");
        }

        Optional<RecipeHolder<CraftingRecipe>> match = recipes.getRecipeFor(RecipeType.CRAFTING, input, world);
        if (match.isEmpty()) {
            throw new AssertionError("No crafting match for dwm:" + recipePath);
        }

        ItemStack result = craftingRecipe.assemble(input);
        if (!result.is(expected) || result.getCount() != count) {
            throw new AssertionError(
                    "Recipe dwm:" + recipePath + " expected " + count + "x " + expected
                            + " but got " + result.getCount() + "x " + result.getItem()
            );
        }
    }

    private static CraftingInput grid(int width, int height, Object... cells) {
        if (cells.length != width * height) {
            throw new IllegalArgumentException("Grid size mismatch");
        }
        List<ItemStack> stacks = new ArrayList<>(cells.length);
        for (Object cell : cells) {
            stacks.add(stackOf(cell));
        }
        return CraftingInput.of(width, height, stacks);
    }

    private static ItemStack stackOf(Object cell) {
        if (cell == Items.AIR || cell == null) {
            return ItemStack.EMPTY;
        }
        if (cell instanceof Item item) {
            return new ItemStack(item);
        }
        if (cell instanceof Block block) {
            return new ItemStack(block);
        }
        if (cell instanceof ItemStack stack) {
            return stack;
        }
        throw new IllegalArgumentException("Unsupported grid cell: " + cell);
    }

    private static void placeItemOnBlock(
            GameTestHelper context,
            Player player,
            Item item,
            BlockPos clickedRelative,
            Direction face
    ) {
        BlockPos clickedAbs = context.absolutePos(clickedRelative);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(item));
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(clickedAbs), face, clickedAbs, false);
        var result = item.useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, hit));
        if (!result.consumesAction()) {
            throw new AssertionError("Expected " + item + " placement on " + face + " to succeed, got " + result);
        }
    }
}
