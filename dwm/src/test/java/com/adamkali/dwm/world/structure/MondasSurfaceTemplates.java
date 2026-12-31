package com.adamkali.dwm.world.structure;

import com.adamkali.dwm.block.DWMBlocks;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

import java.util.List;

/**
 * Layouts for the small surface structures of Mondas (DWM-087): two abandoned homesteads and two Cyberman posts.
 * Regenerate the committed templates with {@code ./gradlew generateStructureTemplates};
 * {@link StructureTemplateGeneratorTest} fails if they drift.
 *
 * <p>Each template is a whole structure with one loot chest, and its way in faces south. Guards are not part of a
 * template: their posts are in {@code worldgen/template_pool/mondas/cyberman_post.json}.
 */
public final class MondasSurfaceTemplates {
    public static final String COTTAGE = "mondas/homestead/cottage";
    public static final String FARMSTEAD = "mondas/homestead/farmstead";
    public static final String CHECKPOINT = "mondas/cyberman_post/checkpoint";
    public static final String RELAY = "mondas/cyberman_post/relay";

    public static final String HOMESTEAD_LOOT = "dwm:chests/mondas/homestead";
    public static final String POST_LOOT = "dwm:chests/mondas/cyberman_post";

    private MondasSurfaceTemplates() {
    }

    public static List<TemplateLayout> all() {
        return List.of(cottage(), farmstead(), checkpoint(), relay());
    }

    /** 9×8×8 brick cottage with a cold hearth, a door left open and snow under a hole in the roof. */
    public static TemplateLayout cottage() {
        return homestead(COTTAGE)
                // y = 0: plank floor, gravel in front of the door
                .layer(
                        "   bbb   ",
                        " lbbbbbl ",
                        " bpppppb ",
                        " bpppppb ",
                        " bpppppb ",
                        " bpppppb ",
                        " lbbbbbl ",
                        "   ggg   ")
                // y = 1: the hearth sits in the back wall, under the chimney
                .layer(
                        "...bbb...",
                        ".lbbfbbl.",
                        ".bC...Hb.",
                        ".b....Fb.",
                        ".btc..1b.",
                        ".b...12b.",
                        ".lbbdbbl.",
                        ".........")
                .layer(
                        "...bbb...",
                        ".lbb.bbl.",
                        ".b.....b.",
                        ".i.....i.",
                        ".bq....b.",
                        ".b.....b.",
                        ".libDbil.",
                        ".........")
                // y = 3: eaves
                .layer(
                        "nnnnbnnnn",
                        ".lbbbbbl.",
                        ".bw....b.",
                        ".b.....b.",
                        ".b.....b.",
                        ".b.....b.",
                        ".lbbbbbl.",
                        "uuuuuuuuu")
                // y = 4-6: roof slopes meet over the middle; the south side has fallen in at one corner
                .layer(
                        "         ",
                        "nnnnbnnnn",
                        " b.....b ",
                        " b.....b ",
                        " b.....b ",
                        " b.....b ",
                        "uuuuu..uu",
                        "         ")
                .layer(
                        "         ",
                        "    b    ",
                        "nnnnnnnnn",
                        " b.....b ",
                        " b.....b ",
                        "uuuu...uu",
                        "         ",
                        "         ")
                .layer(
                        "         ",
                        "    b    ",
                        "         ",
                        "nnnnnnnnn",
                        "uuuuu.uuu",
                        "         ",
                        "         ",
                        "         ")
                .layer(
                        "         ",
                        "    b    ",
                        "         ",
                        "         ",
                        "         ",
                        "         ",
                        "         ",
                        "         ")
                .build();
    }

    /** 13×5×8 farmhouse with most of its roof and one wall gone, beside an empty animal pen. */
    public static TemplateLayout farmstead() {
        return homestead(FARMSTEAD)
                .layer(
                        "             ",
                        " lbbbbbbleeee",
                        " bppppppbeeee",
                        " bppppppbeeee",
                        " bppppppbeeee",
                        " bppppppbeeee",
                        " lbbbbbbleeee",
                        "  ggg        ")
                // y = 1: snow has blown in through the open east side; the pen has a gap for a gate
                .layer(
                        ".............",
                        ".lbbbbbblttt.",
                        ".bC..c.kb..t.",
                        ".b......b..t.",
                        ".bXY.1...1.t.",
                        ".b..122.1..t.",
                        ".lbdbbbblt.t.",
                        ".............")
                .layer(
                        ".............",
                        ".lbibbibl....",
                        ".b......b....",
                        ".i......b....",
                        ".i...........",
                        ".b...........",
                        ".lbDb.bbl....",
                        ".............")
                .layer(
                        ".............",
                        ".lbbbbb.l....",
                        ".bw..........",
                        ".b...........",
                        ".b...........",
                        ".b...........",
                        ".lbbb...l....",
                        ".............")
                // y = 4: slabs left at the west end, bare rafters over the rest
                .layer(
                        "             ",
                        " sssrrrrr    ",
                        " sss         ",
                        " ssss        ",
                        " sss         ",
                        " ss          ",
                        " ssrrrr      ",
                        "             ")
                .build();
    }

    /** 13×10×15 guardhouse behind a walled forecourt, with a lit mast on its roof. */
    public static TemplateLayout checkpoint() {
        return post(CHECKPOINT)
                // y = 0: plating with grating panels in the room and down the middle of the forecourt
                .layer(
                        "SSSSSSSSSSSSS",
                        "SSSSSSSSSSSSS",
                        "SSSSSSSSSSSSS",
                        "SSSGGSSSGGSSS",
                        "SSSGGSSSGGSSS",
                        "SSSGGSSSGGSSS",
                        "SSSSSSSSSSSSS",
                        "SSSSSSSSSSSSS",
                        "SSSSSGGGSSSSS",
                        "SSSSSGGGSSSSS",
                        "SSSSSGGGSSSSS",
                        "SSSSSGGGSSSSS",
                        "SSSSSGGGSSSSS",
                        "SSSSSGGGSSSSS",
                        "SSSSSSSSSSSSS")
                .layer(
                        ".............",
                        ".iSSSSSSSSSi.",
                        ".S...kCk...S.",
                        ".S.........S.",
                        ".S.........S.",
                        ".S.........S.",
                        ".S.........S.",
                        ".iSSi...iSSi.",
                        ".w.........w.",
                        ".w.........w.",
                        ".w.........w.",
                        ".w.........w.",
                        ".w.........w.",
                        ".iwwi...iwwi.",
                        ".............")
                .layer(
                        ".............",
                        ".iSSkkkkkSSi.",
                        ".S.........S.",
                        ".S.........S.",
                        ".I.........I.",
                        ".S.........S.",
                        ".S.........S.",
                        ".iISi...iSIi.",
                        ".............",
                        ".............",
                        ".............",
                        ".............",
                        ".............",
                        ".i..i...i..i.",
                        ".............")
                // y = 3: lintel over the doorway, lamps on the gateposts
                .layer(
                        "             ",
                        " iSSSSSSSSSi ",
                        " S.........S ",
                        " S.........S ",
                        " S.........S ",
                        " S.........S ",
                        " S.........S ",
                        " iSSiSSSiSSi ",
                        " ........... ",
                        " ........... ",
                        " ........... ",
                        " ........... ",
                        " ........... ",
                        " s..L...L..s ",
                        "             ")
                // y = 4: roof with recessed lamps
                .layer(
                        "             ",
                        " SSSSSSSSSSS ",
                        " SSSSSSSSSSS ",
                        " SSSSSSSSSSS ",
                        " SSLSSSSSLSS ",
                        " SSSSSSSSSSS ",
                        " SSSSSSSSSSS ",
                        " SSSSLSLSSSS ",
                        "             ",
                        "             ",
                        "             ",
                        "             ",
                        "             ",
                        "             ",
                        "             ")
                // y = 5: slab rim and the foot of the mast
                .layer(roofRow(
                        " sssssssssss ",
                        " s.........s ",
                        " s...SSS...s ",
                        " s...SiS...s ",
                        " s...SSS...s ",
                        " s.........s ",
                        " sssssssssss "))
                .layer(mastRow('i'))
                .layer(roofRow(
                        "             ",
                        "             ",
                        "             ",
                        "     IiI     ",
                        "             ",
                        "             ",
                        "             "))
                .layer(mastRow('L'))
                .layer(mastRow('T'))
                .build();
    }

    /** 11×11×11 open-sided pavilion round a signal mast; ways through on the north and south. */
    public static TemplateLayout relay() {
        return post(RELAY)
                .layer(
                        "SSSSSSSSSSS",
                        "SSSSSSSSSSS",
                        "SSSSGGGSSSS",
                        "SSSSSSSSSSS",
                        "SSGSSSSSGSS",
                        "SSGSSSSSGSS",
                        "SSGSSSSSGSS",
                        "SSSSSSSSSSS",
                        "SSSSGGGSSSS",
                        "SSSSSSSSSSS",
                        "SSSSSSSSSSS")
                .layer(
                        "...........",
                        ".iSi...iSi.",
                        ".S.......S.",
                        ".S.......S.",
                        ".w...k...w.",
                        ".w..kik..w.",
                        ".w...C...w.",
                        ".S.......S.",
                        ".S.......S.",
                        ".iSi...iSi.",
                        "...........")
                .layer(
                        "...........",
                        ".iIi...iIi.",
                        ".I.......I.",
                        ".S.......S.",
                        ".....k.....",
                        "....kik....",
                        "...........",
                        ".S.......S.",
                        ".I.......I.",
                        ".iIi...iIi.",
                        "...........")
                // y = 3: lintels all round
                .layer(
                        "           ",
                        " iSiSSSiSi ",
                        " S.......S ",
                        " S.......S ",
                        " S.......S ",
                        " S...i...S ",
                        " S.......S ",
                        " S.......S ",
                        " S.......S ",
                        " iSiSSSiSi ",
                        "           ")
                .layer(
                        "           ",
                        " SSSSSSSSS ",
                        " SSSSSSSSS ",
                        " SSLSSSLSS ",
                        " SSSGGGSSS ",
                        " SSSGiGSSS ",
                        " SSSGGGSSS ",
                        " SSLSSSLSS ",
                        " SSSSSSSSS ",
                        " SSSSSSSSS ",
                        "           ")
                .layer(
                        "           ",
                        " sssssssss ",
                        " s.......s ",
                        " s.......s ",
                        " s..SSS..s ",
                        " s..SiS..s ",
                        " s..SSS..s ",
                        " s.......s ",
                        " s.......s ",
                        " sssssssss ",
                        "           ")
                .layer(relayMast("     i     "))
                .layer(relayMast("     i     "))
                .layer(relayMast("   IIiII   "))
                .layer(relayMast("     L     "))
                .layer(relayMast("     T     "))
                .build();
    }

    private static TemplateLayout.Builder homestead(String path) {
        return TemplateLayout.builder(path)
                .joined()
                .legend('.', Blocks.AIR.defaultBlockState())
                .legend('b', Blocks.BRICKS.defaultBlockState())
                .legend('l', DWMBlocks.FROSTWOOD_LOG.defaultBlockState())
                .legend('p', DWMBlocks.FROSTWOOD_PLANKS.defaultBlockState())
                .legend('s', DWMBlocks.FROSTWOOD_SLAB.defaultBlockState())
                .legend('r', DWMBlocks.FROSTWOOD_LOG.defaultBlockState()
                        .setValue(RotatedPillarBlock.AXIS, Direction.Axis.X))
                .legend('t', DWMBlocks.FROSTWOOD_FENCE.defaultBlockState())
                .legend('q', DWMBlocks.FROSTWOOD_PRESSURE_PLATE.defaultBlockState())
                .legend('c', stairs(Direction.EAST))
                .legend('n', stairs(Direction.SOUTH))
                .legend('u', stairs(Direction.NORTH))
                .legend('d', openDoor(DoubleBlockHalf.LOWER))
                .legend('D', openDoor(DoubleBlockHalf.UPPER))
                .legend('H', bed(Direction.NORTH, BedPart.HEAD))
                .legend('F', bed(Direction.NORTH, BedPart.FOOT))
                .legend('X', bed(Direction.WEST, BedPart.HEAD))
                .legend('Y', bed(Direction.WEST, BedPart.FOOT))
                .legend('i', Blocks.GLASS_PANE.defaultBlockState())
                .legend('f', Blocks.CAMPFIRE.defaultBlockState().setValue(CampfireBlock.LIT, false))
                .legend('k', Blocks.CRAFTING_TABLE.defaultBlockState())
                .legend('w', Blocks.COBWEB.defaultBlockState())
                .legend('g', Blocks.GRAVEL.defaultBlockState())
                .legend('e', DWMBlocks.PERMAFROST.defaultBlockState())
                .legend('1', snow(1))
                .legend('2', snow(2))
                .legend('C', chest(), lootChest(HOMESTEAD_LOOT));
    }

    private static TemplateLayout.Builder post(String path) {
        return TemplateLayout.builder(path)
                .joined()
                .legend('.', Blocks.AIR.defaultBlockState())
                .legend('S', DWMBlocks.STEEL_PLATING.defaultBlockState())
                .legend('s', DWMBlocks.STEEL_PLATING_SLAB.defaultBlockState())
                .legend('w', DWMBlocks.STEEL_PLATING_WALL.defaultBlockState())
                .legend('k', DWMBlocks.STEEL_CONTROL_PANEL.defaultBlockState())
                .legend('G', DWMBlocks.STEEL_GRATING.defaultBlockState())
                .legend('i', DWMBlocks.STEEL_PILLAR.defaultBlockState())
                .legend('L', DWMBlocks.STEEL_LAMP.defaultBlockState())
                .legend('I', Blocks.IRON_BARS.defaultBlockState())
                .legend('T', Blocks.LIGHTNING_ROD.waxed().unaffected().defaultBlockState())
                .legend('C', chest(), lootChest(POST_LOOT));
    }

    /** A checkpoint layer above the roof: the seven given rows over the guardhouse, nothing over the forecourt. */
    private static String[] roofRow(String... house) {
        String[] rows = new String[15];
        java.util.Arrays.fill(rows, " ".repeat(13));
        System.arraycopy(house, 0, rows, 1, house.length);
        return rows;
    }

    private static String[] mastRow(char mast) {
        String[] rows = roofRow();
        rows[4] = "      " + mast + "      ";
        return rows;
    }

    private static String[] relayMast(String middle) {
        String[] rows = new String[11];
        java.util.Arrays.fill(rows, " ".repeat(11));
        rows[5] = middle;
        return rows;
    }

    private static BlockState chest() {
        return Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.SOUTH);
    }

    /** {@code ascending} is the side the raised step is on. */
    private static BlockState stairs(Direction ascending) {
        return DWMBlocks.FROSTWOOD_STAIRS.defaultBlockState().setValue(StairBlock.FACING, ascending);
    }

    private static BlockState openDoor(DoubleBlockHalf half) {
        return DWMBlocks.FROSTWOOD_DOOR.defaultBlockState()
                .setValue(DoorBlock.FACING, Direction.NORTH)
                .setValue(DoorBlock.OPEN, true)
                .setValue(DoorBlock.HALF, half);
    }

    private static BlockState bed(Direction headDirection, BedPart part) {
        return Blocks.BED.lightBlue().defaultBlockState()
                .setValue(BedBlock.FACING, headDirection)
                .setValue(BedBlock.PART, part);
    }

    private static BlockState snow(int layers) {
        return Blocks.SNOW.defaultBlockState().setValue(SnowLayerBlock.LAYERS, layers);
    }

    private static CompoundTag lootChest(String lootTable) {
        CompoundTag nbt = new CompoundTag();
        nbt.putString("id", "minecraft:chest");
        nbt.putString("LootTable", lootTable);
        return nbt;
    }
}
