package com.adamkali.dwm.guide;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

/**
 * Field Guide metrics and colours, in GUI pixels relative to the top-left corner of the open book.
 */
@Environment(EnvType.CLIENT)
public final class FieldGuideBookLayout {
    /** One leaf of the vanilla {@code textures/gui/book.png}; the left leaf is the same art mirrored. */
    public static final int LEAF_WIDTH = 146;
    public static final int LEAF_HEIGHT = 180;
    public static final int LEAF_TEXTURE_X = 20;
    public static final int LEAF_TEXTURE_Y = 1;
    public static final int BOOK_WIDTH = LEAF_WIDTH * 2;

    public static final int LINE_HEIGHT = 9;
    public static final int SLOT_SIZE = 18;
    public static final int HEADER_Y = 14;
    /** Lowest y that content may reach before it touches the page arrows. */
    public static final int CONTENT_BOTTOM = 154;
    public static final int ARROW_Y = 156;
    public static final int PAGE_NUMBER_Y = 159;
    public static final int FOOTER_Y = 186;
    public static final int FOOTER_HEIGHT = 20;

    public static final int TAB_X = -27;
    public static final int TAB_Y = 10;
    public static final int TAB_WIDTH = 35;
    public static final int TAB_HEIGHT = 27;
    public static final int TAB_SELECTED_SHIFT = 5;

    // Contents spread
    public static final int CONTENTS_LEFT_X = 14;
    public static final int CONTENTS_RIGHT_X = 160;
    public static final int CONTENTS_WIDTH = 118;
    public static final int CONTENTS_RULE_Y = 25;
    public static final int SEARCH_Y = 30;
    public static final int SEARCH_HEIGHT = 18;
    public static final int CHAPTER_LIST_Y = 54;
    public static final int CHAPTER_ROW_HEIGHT = 16;
    public static final int LIST_Y = 30;
    public static final int TOPIC_ROW_HEIGHT = 18;
    public static final int VISIBLE_TOPICS = 6;
    public static final int RESULT_ROW_HEIGHT = 22;
    public static final int VISIBLE_RESULTS = 5;
    public static final int CONTINUE_Y = 146;

    // Topic spread
    public static final int TOPIC_LEFT_X = 16;
    public static final int TOPIC_RIGHT_X = 162;
    public static final int TOPIC_WIDTH = 114;
    public static final int TITLE_Y = 26;
    public static final int TOPIC_RULE_Y = 37;
    public static final int BODY_Y = 42;
    public static final int SEE_ALSO_ROW_HEIGHT = 16;
    public static final int MAX_SEE_ALSO = 2;
    public static final int ARROW_BACK_X = TOPIC_LEFT_X;
    public static final int ARROW_FORWARD_X = 253;

    // Recipe page
    public static final int RECIPE_Y = 26;
    public static final int VARIANT_STEP = 21;
    public static final int VISIBLE_VARIANTS = 5;
    public static final int SELECTOR_HEIGHT = 15;
    public static final int GRID_HEIGHT = SLOT_SIZE * 3;
    public static final int RECIPE_ARROW_X = 60;
    public static final int RECIPE_RESULT_X = 90;

    public static final int TEXT_COLOR = 0xFF342D25;
    public static final int MUTED_COLOR = 0xFF756A5A;
    public static final int TITLE_COLOR = 0xFF1D2735;
    public static final int LINK_COLOR = 0xFF213B61;
    public static final int ACCENT_COLOR = 0xFFC79A45;
    public static final int READ_COLOR = 0xFF2F6A1E;
    public static final int MISSING_COLOR = 0xFF9B2C1F;
    public static final int ROW_HOVER_COLOR = 0x14213B61;
    public static final int ROW_SELECTED_COLOR = 0x29213B61;
    public static final int SLOT_HOVER_COLOR = 0x80FFFFFF;
    public static final int SLOT_MISSING_COLOR = 0x47FF0000;

    private FieldGuideBookLayout() {
    }

    /**
     * Centres the book, but keeps the chapter tabs on screen at the narrowest GUI widths.
     */
    public static int bookLeft(int screenWidth) {
        int tabRoom = TAB_SELECTED_SHIFT - TAB_X;
        int centred = (screenWidth - BOOK_WIDTH) / 2;
        return Math.max(centred, Math.min(tabRoom, screenWidth - BOOK_WIDTH));
    }

    public static int bookTop(int screenHeight) {
        return Math.max(2, (screenHeight - FOOTER_Y - FOOTER_HEIGHT - 14) / 2);
    }

    /** Y of the "See also" heading; the links sit under it, ending just above the page arrow. */
    public static int seeAlsoY(int links) {
        return 136 - links * SEE_ALSO_ROW_HEIGHT;
    }

    /** Body lines that fit under the title on the left page. */
    public static int leftBodyRows(int seeAlsoLinks) {
        int bottom = seeAlsoLinks == 0 ? CONTENT_BOTTOM : seeAlsoY(seeAlsoLinks) - 2;
        return (bottom - BODY_Y) / LINE_HEIGHT;
    }

    /** Body lines that fit on a right page with no recipe. */
    public static int rightBodyRows() {
        return (CONTENT_BOTTOM - HEADER_Y) / LINE_HEIGHT;
    }

    /**
     * Columns needed to list ingredients between {@code top} and the page arrows; 1 leaves room for names.
     */
    public static int ingredientColumns(int top, int ingredients) {
        int rows = Math.max(1, (CONTENT_BOTTOM - top) / SLOT_SIZE);
        return Math.max(1, (ingredients + rows - 1) / rows);
    }
}
