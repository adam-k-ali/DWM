package com.adamkali.dwm.world.structure;

import com.adamkali.dwm.block.ConversionChamberBlock;
import com.adamkali.dwm.block.DWMBlocks;
import net.minecraft.core.Direction;
import net.minecraft.core.FrontAndTop;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ButtonBlock;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

import java.util.Arrays;
import java.util.List;

/**
 * Layouts for the rooms of the Cyberman conversion facility (DWM-089). Regenerate the committed templates with
 * {@code ./gradlew generateStructureTemplates}; {@link StructureTemplateGeneratorTest} fails if they drift.
 *
 * <p>A blockhouse on the surface holds a stairwell down to one buried floor: a passage, then a hall with a ward on
 * either side, each with a side room behind it, and the conversion room and control room straight ahead. Pools choose
 * between versions of a room, never whether it is there, and every version of a room has the same footprint, so rooms
 * can't collide and none is ever missing.
 *
 * <p>Every buried room is a closed steel shell, so caves and water outside stay outside. Doorways are three wide and
 * three high, with a connector in the floor of each. A room is entered from its south side. Guards are not part of a
 * template: their posts are in {@code worldgen/template_pool/mondas/conversion_facility/}.
 */
public final class ConversionFacilityTemplates {
    private static final String ROOT = "mondas/conversion_facility/";
    public static final String ENTRANCE = ROOT + "entrance";
    public static final String PASSAGE = ROOT + "passage";
    public static final String PASSAGE_GATE = ROOT + "passage_gate";
    public static final String HALL = ROOT + "hall";
    public static final String WARD_BEDS = ROOT + "ward_beds";
    public static final String WARD_CELLS = ROOT + "ward_cells";
    public static final String CONVERSION_LINE = ROOT + "conversion_line";
    public static final String CONVERSION_RING = ROOT + "conversion_ring";
    public static final String STORE = ROOT + "store";
    public static final String POWER_ROOM = ROOT + "power_room";
    public static final String BARRACKS = ROOT + "barracks";
    public static final String CONTROL_ROOM = ROOT + "control_room";

    public static final String LOOT = "dwm:chests/mondas/conversion_facility";
    public static final String VAULT_LOOT = "dwm:chests/mondas/conversion_facility_vault";
    public static final String LINK = "dwm:conversion_facility_link";

    /** Template height of the entrance's surface floor above the buried floor. */
    public static final int DEPTH = 18;

    private static final int ENTRANCE_SIZE = 19;
    private static final int ENTRANCE_HEIGHT = DEPTH + 13;

    private ConversionFacilityTemplates() {
    }

    public static List<TemplateLayout> all() {
        return List.of(entrance(), passage(), passageGate(), hall(), wardBeds(), wardCells(),
                conversionLine(), conversionRing(), store(), powerRoom(), barracks(), controlRoom());
    }

    /**
     * 19×31×19 blockhouse on a stepped plinth over a square stairwell. The steps reach three blocks below the
     * plinth, so on a slope they lead up to it, and on level ground they stay buried. Drawn by code, because the
     * stairs turn six times on the way down.
     */
    public static TemplateLayout entrance() {
        Canvas canvas = new Canvas(ENTRANCE_SIZE, ENTRANCE_HEIGHT, ENTRANCE_SIZE);
        int top = DEPTH;

        // The plinth and its steps, widest at the bottom.
        for (int step = 3; step >= 1; step--) {
            int edge = 3 - step;
            int far = ENTRANCE_SIZE - 1 - edge;
            int y = top - step;
            canvas.fill(edge, y, edge, far, y, far, 'S');
            canvas.fill(edge + 1, y, edge, far - 1, y, edge, 'a');
            canvas.fill(edge + 1, y, far, far - 1, y, far, 'c');
            canvas.fill(edge, y, edge + 1, edge, y, far - 1, 'b');
            canvas.fill(far, y, edge + 1, far, y, far - 1, 'd');
        }
        canvas.fill(3, top, 3, 15, top, 15, 'S');
        canvas.fill(8, top, 14, 10, top, 15, 'G');
        canvas.fill(3, top + 1, 3, 15, top + 4, 15, '.');
        for (int x : new int[] {3, 15}) {
            for (int z : new int[] {3, 15}) {
                canvas.fill(x, top + 1, z, x, top + 2, z, 'i');
                canvas.set(x, top + 3, z, 'L');
            }
        }

        // The shaft: closed walls from the buried floor to the roof, round a solid core.
        canvas.fill(5, 0, 5, 13, top + 5, 13, 'S');
        for (int x : new int[] {5, 13}) {
            for (int z : new int[] {5, 13}) {
                canvas.fill(x, 1, z, x, top + 4, z, 'i');
            }
        }
        canvas.fill(6, 1, 6, 12, top + 4, 12, '.');
        canvas.fill(8, 1, 8, 10, top + 4, 10, 'S');
        for (int y : new int[] {3, 8, 13, top + 3}) {
            canvas.set(9, y, 8, 'L');
            canvas.set(9, y, 10, 'L');
            canvas.set(8, y, 9, 'L');
            canvas.set(10, y, 9, 'L');
        }

        // Surface floor inside the door, with a rail where the west side of the shaft is open.
        canvas.fill(6, top, 11, 12, top, 12, 'S');
        canvas.fill(6, top + 1, 10, 7, top + 1, 10, 'I');
        // Six flights of three steps, two wide, turning clockwise as they rise.
        for (int flight = 0; flight < 6; flight++) {
            int y = top - 3 * flight;
            for (int step = 0; step < 3; step++) {
                switch (flight % 4) {
                    case 0 -> canvas.fill(11, y - step, 10 - step, 12, y - step, 10 - step, 'a');
                    case 1 -> canvas.fill(10 - step, y - step, 6, 10 - step, y - step, 7, 'b');
                    case 2 -> canvas.fill(6, y - step, 8 + step, 7, y - step, 8 + step, 'c');
                    default -> canvas.fill(8 + step, y - step, 11, 8 + step, y - step, 12, 'd');
                }
            }
            int landing = y - 3;
            switch (flight % 4) {
                case 0 -> canvas.fill(11, landing, 6, 12, landing, 7, 'S');
                case 1 -> canvas.fill(6, landing, 6, 7, landing, 7, 'S');
                case 2 -> canvas.fill(6, landing, 11, 7, landing, 12, 'S');
                default -> canvas.fill(11, landing, 11, 12, landing, 12, 'S');
            }
        }

        // Door to the south, barred windows, roof and mast.
        canvas.fill(8, top + 1, 13, 10, top + 3, 13, '.');
        canvas.fill(7, top + 1, 13, 7, top + 4, 13, 'i');
        canvas.fill(11, top + 1, 13, 11, top + 4, 13, 'i');
        canvas.fill(5, top + 3, 8, 5, top + 3, 10, 'I');
        canvas.fill(13, top + 3, 8, 13, top + 3, 10, 'I');
        canvas.fill(8, top + 3, 5, 10, top + 3, 5, 'I');
        canvas.set(7, top + 5, 13, 'L');
        canvas.set(11, top + 5, 13, 'L');
        canvas.fill(5, top + 6, 5, 13, top + 6, 13, 's');
        canvas.fill(6, top + 6, 6, 12, top + 6, 12, '.');
        canvas.fill(8, top + 6, 8, 10, top + 6, 10, 'S');
        canvas.fill(9, top + 6, 9, 9, top + 10, 9, 'i');
        canvas.fill(8, top + 9, 9, 10, top + 9, 9, 'I');
        canvas.set(9, top + 9, 9, 'i');
        canvas.set(9, top + 11, 9, 'L');
        canvas.set(9, top + 12, 9, 'T');

        // The way out at the bottom, along the west side.
        canvas.fill(0, 0, 7, 4, 4, 11, 'S');
        canvas.fill(0, 1, 8, 5, 3, 10, '.');
        canvas.fill(1, 0, 8, 7, 0, 10, 'G');
        canvas.set(2, 4, 9, 'L');
        canvas.set(0, 0, 9, '4');
        return canvas.build(palette(ENTRANCE)
                .legend('a', stairs(Direction.SOUTH))
                .legend('b', stairs(Direction.EAST))
                .legend('c', stairs(Direction.NORTH))
                .legend('d', stairs(Direction.WEST))
                .legend('T', Blocks.LIGHTNING_ROD.waxed().unaffected().defaultBlockState())
                .legend('4', jigsaw(FrontAndTop.WEST_UP), opensOnto("passage")));
    }

    /** 5×5×9 lit corridor. */
    public static TemplateLayout passage() {
        String[] wall = {"i...i", "S...S", "S...S", "S...S", "i...i", "S...S", "S...S", "S...S", "i...i"};
        return passageShell(PASSAGE).layer(wall).layer(wall).layer(wall).layer(PASSAGE_ROOF).build();
    }

    /** The same corridor with a barred gate across it; the gap is one block wide. */
    public static TemplateLayout passageGate() {
        String[] gate = {"i...i", "S...S", "S...S", "S...S", "iI.Ii", "S...S", "S...S", "S...S", "i...i"};
        String[] top = {"i...i", "S...S", "S...S", "S...S", "iIIIi", "S...S", "S...S", "S...S", "i...i"};
        return passageShell(PASSAGE_GATE).layer(gate).layer(gate).layer(top).layer(PASSAGE_ROOF).build();
    }

    private static final String[] PASSAGE_ROOF =
            {"SSSSS", "SSSSS", "SSLSS", "SSSSS", "SSSSS", "SSSSS", "SSLSS", "SSSSS", "SSSSS"};

    private static TemplateLayout.Builder passageShell(String path) {
        return room(path)
                .legend('1', jigsaw(FrontAndTop.NORTH_UP), opensOnto("hall"))
                .layer("SS1SS", "SGGGS", "SGGGS", "SGGGS", "SSSSS", "SGGGS", "SGGGS", "SGGGS", "SS3SS");
    }

    /** 17×8×17 crossroads with a machine core in the middle and conversion chambers in the corners. */
    public static TemplateLayout hall() {
        return room(HALL)
                .legend('1', jigsaw(FrontAndTop.NORTH_UP), opensOnto("conversion_room"))
                .legend('2', jigsaw(FrontAndTop.EAST_UP), opensOnto("ward"))
                .legend('4', jigsaw(FrontAndTop.WEST_UP), opensOnto("ward"))
                .layer(
                        "SSSSSSSS1SSSSSSSS",
                        "SSSSSSSGGGSSSSSSS",
                        "SSSSSSSGGGSSSSSSS",
                        "SSSSSSSGGGSSSSSSS",
                        "SSSSSSSGGGSSSSSSS",
                        "SSSSSSSGGGSSSSSSS",
                        "SSSSSSSSSSSSSSSSS",
                        "SGGGGGSSSSSGGGGGS",
                        "4GGGGGSSSSSGGGGG2",
                        "SGGGGGSSSSSGGGGGS",
                        "SSSSSSSSSSSSSSSSS",
                        "SSSSSSSGGGSSSSSSS",
                        "SSSSSSSGGGSSSSSSS",
                        "SSSSSSSGGGSSSSSSS",
                        "SSSSSSSGGGSSSSSSS",
                        "SSSSSSSGGGSSSSSSS",
                        "SSSSSSSS3SSSSSSSS")
                .layer(
                        "iSSSSSi...iSSSSSi",
                        "S.m.m.......m.m.S",
                        "S...............S",
                        "S...............S",
                        "S...i.......i...S",
                        "S...............S",
                        "i.....sssss.....i",
                        "......sSkSs......",
                        "......sksks......",
                        "......sSkSs......",
                        "i.....sssss.....i",
                        "S...............S",
                        "S...i.......i...S",
                        "S...............S",
                        "S...............S",
                        "S.n.n.......n.n.S",
                        "iSSSSSi...iSSSSSi")
                .layer(
                        "iSSSSSi...iSSSSSi",
                        "S.M.M.......M.M.S",
                        "S...............S",
                        "S...............S",
                        "S...i.......i...S",
                        "S...............S",
                        "i...............i",
                        ".......SLS.......",
                        ".......LiL.......",
                        ".......SLS.......",
                        "i...............i",
                        "S...............S",
                        "S...i.......i...S",
                        "S...............S",
                        "S...............S",
                        "S.N.N.......N.N.S",
                        "iSSSSSi...iSSSSSi")
                // y = 3: the core narrows to a barred column
                .layer(
                        "iSSSSSi...iSSSSSi",
                        "S...............S",
                        "S...............S",
                        "S...............S",
                        "S...i.......i...S",
                        "S...............S",
                        "i...............i",
                        ".......III.......",
                        ".......IiI.......",
                        ".......III.......",
                        "i...............i",
                        "S...............S",
                        "S...i.......i...S",
                        "S...............S",
                        "S...............S",
                        "S...............S",
                        "iSSSSSi...iSSSSSi")
                // y = 4-6: closed walls, lamps on the pillars, girders under the roof
                .layer(hallUpper('L', "...IiI..."))
                .layer(hallUpper('i', "....i...."))
                .layer(
                        "iSSSSSSSSSSSSSSSi",
                        "S...S.......S...S",
                        "S...S.......S...S",
                        "S...S.......S...S",
                        "SSSSiSSSSSSSiSSSS",
                        "S...S.......S...S",
                        "i...S.......S...i",
                        "S...S..SLS..S...S",
                        "S...S..LiL..S...S",
                        "S...S..SLS..S...S",
                        "i...S.......S...i",
                        "S...S.......S...S",
                        "SSSSiSSSSSSSiSSSS",
                        "S...S.......S...S",
                        "S...S.......S...S",
                        "S...S.......S...S",
                        "iSSSSSSSSSSSSSSSi")
                .layer(roof(17, 17))
                .build();
    }

    private static String[] hallUpper(char pillar, String column) {
        String[] rows = walls(17, 17);
        for (int z : new int[] {4, 12}) {
            rows[z] = "S..." + pillar + "......." + pillar + "...S";
        }
        for (int z : new int[] {6, 10}) {
            rows[z] = "i...............i";
        }
        rows[8] = "S..." + column + "...S";
        return rows;
    }

    /** 13×6×15 ward with twelve beds in barred bays. */
    public static TemplateLayout wardBeds() {
        return room(WARD_BEDS)
                .legend('1', jigsaw(FrontAndTop.NORTH_UP), opensOnto("side_room"))
                .layer(WARD_FLOOR)
                .layer(
                        "iSSSi...iSSSi",
                        "S...........S",
                        "SHF.......fhS",
                        "SII.......IIS",
                        "SHF.......fhS",
                        "SII.......IIS",
                        "SHF.......fhS",
                        "i...........i",
                        "SHF.......fhS",
                        "SII.......IIS",
                        "SHF.......fhS",
                        "SII.......IIS",
                        "SHF.......fhS",
                        "SE..........S",
                        "iSSSi...iSSSi")
                // y = 2: a panel over every bed
                .layer(
                        "iSSSi...iSSSi",
                        "S...........S",
                        "k...........k",
                        "SII.......IIS",
                        "k...........k",
                        "SII.......IIS",
                        "k...........k",
                        "i...........i",
                        "k...........k",
                        "SII.......IIS",
                        "k...........k",
                        "SII.......IIS",
                        "k...........k",
                        "S...........S",
                        "iSSSi...iSSSi")
                .layer(doorways(walls(13, 15), true))
                .layer(walls(13, 15))
                .layer(WARD_ROOF)
                .build();
    }

    /** 13×6×15 ward with six barred cells, all standing open. */
    public static TemplateLayout wardCells() {
        String[] bars = {
                "iSSSi...iSSSi",
                "S...I...I...S",
                "S...I...I...S",
                "S...I...I...S",
                "SSSSi...iSSSS",
                "S...I...I...S",
                "S...I...I...S",
                "S...I...I...S",
                "SSSSi...iSSSS",
                "S...I...I...S",
                "S...I...I...S",
                "S...I...I...S",
                "SSSSi...iSSSS",
                "S...........S",
                "iSSSi...iSSSi"};
        String[] upper = bars.clone();
        upper[0] = upper[14] = "iSSSSSSSSSSSi";
        return room(WARD_CELLS)
                .legend('1', jigsaw(FrontAndTop.NORTH_UP), opensOnto("side_room"))
                .layer(WARD_FLOOR)
                .layer(
                        "iSSSi...iSSSi",
                        "Ss..I...I..sS",
                        "Ss.........sS",
                        "S...I...I...S",
                        "SSSSi...iSSSS",
                        "S...I...I..sS",
                        "Ss.........sS",
                        "Ss..I...I...S",
                        "SSSSi...iSSSS",
                        "S...I...I..sS",
                        "Ss.........WS",
                        "Ss..I...I...S",
                        "SSSSi...iSSSS",
                        "k...........k",
                        "iSSSi...iSSSi")
                .layer(
                        "iSSSi...iSSSi",
                        "S...I...I...S",
                        "S...........S",
                        "S...I...I...S",
                        "SSSSi...iSSSS",
                        "S...I...I...S",
                        "S...........S",
                        "S...I...I...S",
                        "SSSSi...iSSSS",
                        "S...I...I...S",
                        "S...........S",
                        "S...I...I...S",
                        "SSSSi...iSSSS",
                        "k...........k",
                        "iSSSi...iSSSi")
                .layer(bars)
                .layer(upper)
                .layer(WARD_ROOF)
                .build();
    }

    private static final String[] WARD_FLOOR = {
            "SSSSSS1SSSSSS",
            "SSSSSGGGSSSSS", "SSSSSGGGSSSSS", "SSSSSGGGSSSSS", "SSSSSGGGSSSSS", "SSSSSGGGSSSSS", "SSSSSGGGSSSSS",
            "SSSSSSSSSSSSS",
            "SSSSSGGGSSSSS", "SSSSSGGGSSSSS", "SSSSSGGGSSSSS", "SSSSSGGGSSSSS", "SSSSSGGGSSSSS", "SSSSSGGGSSSSS",
            "SSSSSS3SSSSSS"};
    private static final String[] WARD_ROOF = {
            "SSSSSSSSSSSSS", "SSSSSSSSSSSSS", "SSSSSSLSSSSSS", "SSSSSSSSSSSSS", "SSSSSSSSSSSSS", "SSSSSSSSSSSSS",
            "SSSSSSSSSSSSS", "SSSSSSLSSSSSS", "SSSSSSSSSSSSS", "SSSSSSSSSSSSS", "SSSSSSSSSSSSS", "SSSSSSSSSSSSS",
            "SSSSSSLSSSSSS", "SSSSSSSSSSSSS", "SSSSSSSSSSSSS"};

    /** 15×7×19 conversion room with sixteen chambers lined up along its walls. */
    public static TemplateLayout conversionLine() {
        String[] lower = walls(15, 19);
        String[] upper = walls(15, 19);
        String[] above = walls(15, 19);
        for (int z = 2; z <= 16; z++) {
            boolean chamber = z % 2 == 0;
            lower[z] = chamber ? "Se...........wS" : "Si...........iS";
            upper[z] = chamber ? "SY...........XS" : "Si...........iS";
            above[z] = chamber ? "SS...........SS" : "Si...........iS";
        }
        for (int z : new int[] {5, 9, 13}) {
            lower[z] = "Si...k...k...iS";
            above[z] = "SL...........LS";
        }
        lower[17] = "S............WS";
        return conversionShell(CONVERSION_LINE, lower, upper, above);
    }

    /** The same room with twelve chambers in a ring round a column. */
    public static TemplateLayout conversionRing() {
        String[] lower = walls(15, 19);
        String[] upper = walls(15, 19);
        String[] above = walls(15, 19);
        lower[7] = "S....innni....S";
        upper[7] = "S....iNNNi....S";
        above[7] = "S....iSLSi....S";
        for (int z = 8; z <= 10; z++) {
            lower[z] = "S....wSSSe....S";
            upper[z] = "S....XSSSY....S";
            above[z] = z == 9 ? "S....LSSSL....S" : "S....SSSSS....S";
        }
        lower[11] = "S....immmi....S";
        upper[11] = "S....iMMMi....S";
        above[11] = "S....iSLSi....S";
        for (int z : new int[] {3, 15}) {
            lower[z] = "S..i.......i..S";
            upper[z] = "S..i.......i..S";
            above[z] = "S..L.......L..S";
        }
        for (int z : new int[] {5, 6, 12, 13}) {
            lower[z] = "Sk...........kS";
            upper[z] = "k.............k";
        }
        lower[17] = "S............WS";
        return conversionShell(CONVERSION_RING, lower, upper, above);
    }

    private static TemplateLayout conversionShell(String path, String[] lower, String[] upper, String[] above) {
        String[] floor = new String[19];
        Arrays.fill(floor, "SSSSSSGGGSSSSSS");
        floor[0] = "SSSSSSS1SSSSSSS";
        floor[9] = "SSSSSSSSSSSSSSS";
        floor[18] = "SSSSSSS3SSSSSSS";
        // Feed rails run the length of the room under the roof.
        String[] rails = walls(15, 19);
        for (int z = 1; z < 18; z++) {
            rails[z] = z % 4 == 1 ? "SSSSSSSSSSSSSSS" : "S..G.......G..S";
        }
        return room(path)
                .legend('1', jigsaw(FrontAndTop.NORTH_UP), opensOnto("control_room"))
                .layer(floor)
                .layer(doorways(lower, true))
                .layer(doorways(upper, true))
                .layer(doorways(above, true))
                .layer(walls(15, 19))
                .layer(rails)
                .layer(roof(15, 19))
                .build();
    }

    /** 11×6×11 side room with stacked supplies and a chest. */
    public static TemplateLayout store() {
        return room(STORE)
                .layer(SIDE_ROOM_FLOOR)
                .layer(
                        "iSSSSSSSSSi",
                        "SGG..C..GGS",
                        "SG.......GS",
                        "S.........S",
                        "SGG.....SGS",
                        "SG.......GS",
                        "S.........S",
                        "SSG.....GGS",
                        "SG.......SS",
                        "S.........S",
                        "iSSi...iSSi")
                .layer(
                        "iSSSSSSSSSi",
                        "SGs.....sGS",
                        "SG........S",
                        "S.........S",
                        "SGs......GS",
                        "S........sS",
                        "S.........S",
                        "SG......sGS",
                        "Ss........S",
                        "S.........S",
                        "iSSi...iSSi")
                .layer(doorways(walls(11, 11), false))
                .layer(walls(11, 11))
                .layer(SIDE_ROOM_ROOF)
                .build();
    }

    /** 11×6×11 side room round a caged generator. */
    public static TemplateLayout powerRoom() {
        String[] caged = {
                "iSSSSSSSSSi",
                "S.........S",
                "S.iIIIIIi.S",
                "S.I.....I.S",
                "S.I.SLS.I.S",
                "S.I.LiL.I.S",
                "S.I.SLS.I.S",
                "S.I.....I.S",
                "S.iIIIIIi.S",
                "S.........S",
                "iSSi...iSSi"};
        String[] base = caged.clone();
        base[1] = "Skkk...kkkS";
        base[4] = base[6] = "S.I.SkS.I.S";
        base[5] = "S.I.kik.I.S";
        String[] top = caged.clone();
        top[10] = "iSSSSSSSSSi";
        top[4] = top[6] = "S.I.SSS.I.S";
        top[5] = "S.I.SiS.I.S";
        return room(POWER_ROOM)
                .layer(SIDE_ROOM_FLOOR)
                .layer(base)
                .layer(caged)
                .layer(caged)
                .layer(top)
                .layer(roof(11, 11))
                .build();
    }

    /** 11×6×11 side room with three recharging niches in the far wall. */
    public static TemplateLayout barracks() {
        String[] niches = doorways(walls(11, 11), false);
        niches[1] = "SSi.i.i.iSS";
        niches[4] = niches[7] = "k.........k";
        String[] lower = niches.clone();
        lower[4] = lower[7] = "Sk.......kS";
        String[] top = walls(11, 11);
        top[1] = "SSSLSLSLSSS";
        return room(BARRACKS)
                .layer(SIDE_ROOM_FLOOR)
                .layer(lower)
                .layer(niches)
                .layer(niches)
                .layer(top)
                .layer(roof(11, 11))
                .build();
    }

    private static final String[] SIDE_ROOM_FLOOR = {
            "SSSSSSSSSSS", "SSSSSSSSSSS", "SGGGGGGGGGS", "SGSSSSSSSGS", "SGSSSSSSSGS", "SGSSSSSSSGS",
            "SGSSSSSSSGS", "SGSSSSSSSGS", "SGGGGGGGGGS", "SSSSSSSSSSS", "SSSSS3SSSSS"};
    private static final String[] SIDE_ROOM_ROOF = {
            "SSSSSSSSSSS", "SSSSSSSSSSS", "SSSSSSSSSSS", "SSSSSLSSSSS", "SSSSSSSSSSS", "SSSSSSSSSSS",
            "SSSSSSSSSSS", "SSSSSLSSSSS", "SSSSSSSSSSS", "SSSSSSSSSSS", "SSSSSSSSSSS"};

    /**
     * 15×7×15 control room. The vault behind the far wall has a steel door with a button on either side, so nobody
     * gets locked in.
     */
    public static TemplateLayout controlRoom() {
        return room(CONTROL_ROOM)
                .legend('o', door(DoubleBlockHalf.LOWER))
                .legend('O', door(DoubleBlockHalf.UPPER))
                .legend('b', button(Direction.SOUTH))
                .legend('B', button(Direction.NORTH))
                .legend('V', chest(Direction.SOUTH), lootChest(VAULT_LOOT))
                .layer(
                        "SSSSSSSSSSSSSSS",
                        "SSSSSSSSSSSSSSS",
                        "SSSSSSGGGSSSSSS",
                        "SSSSSSSSSSSSSSS",
                        "SSSSSSSSSSSSSSS",
                        "SSSSSSGGGSSSSSS",
                        "SGGSSSGGGSSSGGS",
                        "SGGSSSSSSSSSGGS",
                        "SGGSSSGGGSSSGGS",
                        "SGGSSSGGGSSSGGS",
                        "SGGSSSGGGSSSGGS",
                        "SGGSSSGGGSSSGGS",
                        "SSSSSSGGGSSSSSS",
                        "SSSSSSGGGSSSSSS",
                        "SSSSSSS3SSSSSSS")
                .layer(
                        "iSSSSSSSSSSSSSi",
                        "SSSSi..V..iSSSS",
                        "SSSSS.....SSSSS",
                        "SSSSi.....iSSSS",
                        "iSSSSSSoSSSSSSi",
                        "Sk...........kS",
                        "Sk...........kS",
                        "Sk..kkk.kkk..kS",
                        "Sk..k.....k..kS",
                        "Sk..k.....k..kS",
                        "S.............S",
                        "S..i.......i..S",
                        "S.............S",
                        "S............WS",
                        "iSSSSi...iSSSSi")
                // y = 2: screens over the desks; the buttons share the block beside the door
                .layer(
                        "iSSSSSSSSSSSSSi",
                        "SSSSi.....iSSSS",
                        "SSSSS.....SSSSS",
                        "SSSSi...B.iSSSS",
                        "ikkkkSSOSSkkkki",
                        "k.......b.....k",
                        "k.............k",
                        "k.............k",
                        "k.............k",
                        "k.............k",
                        "S.............S",
                        "S..i.......i..S",
                        "S.............S",
                        "S.............S",
                        "iSSSSi...iSSSSi")
                .layer(
                        "iSSSSSSSSSSSSSi",
                        "SSSSL.....LSSSS",
                        "SSSSS.....SSSSS",
                        "SSSSi.....iSSSS",
                        "ikkkkSSLSSkkkki",
                        "k.............k",
                        "k.............k",
                        "k.............k",
                        "k.............k",
                        "k.............k",
                        "S.............S",
                        "S..L.......L..S",
                        "S.............S",
                        "S.............S",
                        "iSSSSi...iSSSSi")
                .layer(
                        "iSSSSSSSSSSSSSi",
                        "SSSSSSSSSSSSSSS",
                        "SSSSSSSSSSSSSSS",
                        "SSSSSSSSSSSSSSS",
                        "iSSSSSSSSSSSSSi",
                        "S.............S",
                        "S.............S",
                        "S.............S",
                        "S.............S",
                        "S.............S",
                        "S.............S",
                        "S..i.......i..S",
                        "S.............S",
                        "S.............S",
                        "iSSSSSSSSSSSSSi")
                .layer(
                        "SSSSSSSSSSSSSSS",
                        "SSSSSSSSSSSSSSS",
                        "SSSSSSSSSSSSSSS",
                        "SSSSSSSSSSSSSSS",
                        "SSSSSSSSSSSSSSS",
                        "S.............S",
                        "S.............S",
                        "S.............S",
                        "S.............S",
                        "S.............S",
                        "S.............S",
                        "SSSiSSSSSSSiSSS",
                        "S.............S",
                        "S.............S",
                        "SSSSSSSSSSSSSSS")
                .layer(roof(15, 15))
                .build();
    }

    /** A closed ring of plating with pillars in the corners and air inside. */
    private static String[] walls(int width, int depth) {
        String[] rows = new String[depth];
        Arrays.fill(rows, "S" + ".".repeat(width - 2) + "S");
        rows[0] = rows[depth - 1] = "i" + "S".repeat(width - 2) + "i";
        return rows;
    }

    /** Opens the middle of the south wall, and of the north wall if {@code both}. */
    private static String[] doorways(String[] rows, boolean both) {
        String[] opened = rows.clone();
        int side = (rows[0].length() - 7) / 2;
        String wall = "i" + "S".repeat(side) + "i...i" + "S".repeat(side) + "i";
        opened[rows.length - 1] = wall;
        if (both) {
            opened[0] = wall;
        }
        return opened;
    }

    /** A solid roof with a lamp every fourth block of a sparse grid. */
    private static String[] roof(int width, int depth) {
        String[] rows = new String[depth];
        for (int z = 0; z < depth; z++) {
            StringBuilder row = new StringBuilder();
            for (int x = 0; x < width; x++) {
                boolean lamp = Math.abs(x - width / 2) % 5 == 0 && Math.abs(z - depth / 2) % 5 == 0
                        && x > 1 && z > 1 && x < width - 2 && z < depth - 2;
                row.append(lamp ? 'L' : 'S');
            }
            rows[z] = row.toString();
        }
        return rows;
    }

    /** The shared palette, plus the south connector that every buried room is attached by. */
    private static TemplateLayout.Builder room(String path) {
        return palette(path).legend('3', jigsaw(FrontAndTop.SOUTH_UP), connector(LINK, "minecraft:empty", "minecraft:empty"));
    }

    private static TemplateLayout.Builder palette(String path) {
        return TemplateLayout.builder(path)
                .joined()
                .legend('.', Blocks.AIR.defaultBlockState())
                .legend('S', DWMBlocks.STEEL_PLATING.defaultBlockState())
                .legend('s', DWMBlocks.STEEL_PLATING_SLAB.defaultBlockState())
                .legend('k', DWMBlocks.STEEL_CONTROL_PANEL.defaultBlockState())
                .legend('G', DWMBlocks.STEEL_GRATING.defaultBlockState())
                .legend('i', DWMBlocks.STEEL_PILLAR.defaultBlockState())
                .legend('L', DWMBlocks.STEEL_LAMP.defaultBlockState())
                .legend('I', Blocks.IRON_BARS.defaultBlockState())
                .legend('C', chest(Direction.SOUTH), lootChest(LOOT))
                .legend('E', chest(Direction.EAST), lootChest(LOOT))
                .legend('W', chest(Direction.WEST), lootChest(LOOT))
                .legend('H', bed(Direction.WEST, BedPart.HEAD))
                .legend('F', bed(Direction.WEST, BedPart.FOOT))
                .legend('h', bed(Direction.EAST, BedPart.HEAD))
                .legend('f', bed(Direction.EAST, BedPart.FOOT))
                .legend('n', chamber(Direction.NORTH, DoubleBlockHalf.LOWER))
                .legend('N', chamber(Direction.NORTH, DoubleBlockHalf.UPPER))
                .legend('m', chamber(Direction.SOUTH, DoubleBlockHalf.LOWER))
                .legend('M', chamber(Direction.SOUTH, DoubleBlockHalf.UPPER))
                .legend('e', chamber(Direction.EAST, DoubleBlockHalf.LOWER))
                .legend('Y', chamber(Direction.EAST, DoubleBlockHalf.UPPER))
                .legend('w', chamber(Direction.WEST, DoubleBlockHalf.LOWER))
                .legend('X', chamber(Direction.WEST, DoubleBlockHalf.UPPER));
    }

    private static BlockState chamber(Direction front, DoubleBlockHalf half) {
        return DWMBlocks.CONVERSION_CHAMBER.defaultBlockState()
                .setValue(ConversionChamberBlock.FACING, front)
                .setValue(ConversionChamberBlock.HALF, half);
    }

    /** {@code ascending} is the side the raised step is on. */
    private static BlockState stairs(Direction ascending) {
        return DWMBlocks.STEEL_PLATING_STAIRS.defaultBlockState().setValue(StairBlock.FACING, ascending);
    }

    private static BlockState bed(Direction headDirection, BedPart part) {
        return Blocks.BED.lightGray().defaultBlockState()
                .setValue(BedBlock.FACING, headDirection)
                .setValue(BedBlock.PART, part);
    }

    private static BlockState door(DoubleBlockHalf half) {
        return DWMBlocks.STEEL_DOOR.defaultBlockState()
                .setValue(DoorBlock.FACING, Direction.NORTH)
                .setValue(DoorBlock.HALF, half);
    }

    /** On a wall, facing {@code front}. */
    private static BlockState button(Direction front) {
        return Blocks.STONE_BUTTON.defaultBlockState().setValue(ButtonBlock.FACING, front);
    }

    private static BlockState chest(Direction front) {
        return Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, front);
    }

    private static CompoundTag lootChest(String lootTable) {
        CompoundTag nbt = new CompoundTag();
        nbt.putString("id", "minecraft:chest");
        nbt.putString("LootTable", lootTable);
        return nbt;
    }

    private static BlockState jigsaw(FrontAndTop orientation) {
        return DalekOutpostTemplates.jigsaw(orientation);
    }

    private static CompoundTag opensOnto(String pool) {
        return connector("minecraft:empty", LINK, "dwm:" + ROOT + pool);
    }

    private static CompoundTag connector(String name, String target, String pool) {
        CompoundTag nbt = DalekOutpostTemplates.jigsawNbt(name, target, pool);
        nbt.putString("final_state", "dwm:steel_plating");
        return nbt;
    }

    /** A block grid to draw on; cells never touched are left to the terrain. */
    private static final class Canvas {
        private final char[][][] cells;

        private Canvas(int sizeX, int sizeY, int sizeZ) {
            cells = new char[sizeY][sizeZ][sizeX];
            for (char[][] layer : cells) {
                for (char[] row : layer) {
                    Arrays.fill(row, ' ');
                }
            }
        }

        private void set(int x, int y, int z, char symbol) {
            cells[y][z][x] = symbol;
        }

        private void fill(int x0, int y0, int z0, int x1, int y1, int z1, char symbol) {
            for (int y = y0; y <= y1; y++) {
                for (int z = z0; z <= z1; z++) {
                    Arrays.fill(cells[y][z], x0, x1 + 1, symbol);
                }
            }
        }

        private TemplateLayout build(TemplateLayout.Builder builder) {
            for (char[][] layer : cells) {
                builder.layer(Arrays.stream(layer).map(String::new).toArray(String[]::new));
            }
            return builder.build();
        }
    }
}
