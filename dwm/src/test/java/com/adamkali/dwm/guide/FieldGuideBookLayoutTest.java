package com.adamkali.dwm.guide;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FieldGuideBookLayoutTest {
    @Test
    void bookIsCentredWhenThereIsRoom() {
        assertEquals(67, FieldGuideBookLayout.bookLeft(426));
        assertEquals(10, FieldGuideBookLayout.bookTop(240));
    }

    @Test
    void narrowestScreenKeepsTheWholeBookAndTheTabIconsVisible() {
        int left = FieldGuideBookLayout.bookLeft(320);
        assertTrue(left + FieldGuideBookLayout.BOOK_WIDTH <= 320);
        int selectedTabIcon = left + FieldGuideBookLayout.TAB_X - FieldGuideBookLayout.TAB_SELECTED_SHIFT + 9;
        assertTrue(selectedTabIcon >= 0);
    }

    @Test
    void footerFitsOnTheShortestScreen() {
        int bottom = FieldGuideBookLayout.bookTop(240)
                + FieldGuideBookLayout.FOOTER_Y + FieldGuideBookLayout.FOOTER_HEIGHT;
        assertTrue(bottom <= 240);
    }

    @Test
    void seeAlsoLinksTakeRowsFromTheBody() {
        assertEquals(12, FieldGuideBookLayout.leftBodyRows(0));
        assertEquals(8, FieldGuideBookLayout.leftBodyRows(1));
        assertEquals(6, FieldGuideBookLayout.leftBodyRows(2));
    }

    @Test
    void ingredientsUseMoreColumnsOnlyWhenOneDoesNotFit() {
        int top = FieldGuideBookLayout.RECIPE_Y + FieldGuideBookLayout.GRID_HEIGHT + 16;
        assertEquals(1, FieldGuideBookLayout.ingredientColumns(top, 3));
        assertEquals(2, FieldGuideBookLayout.ingredientColumns(top, 4));
        assertEquals(3, FieldGuideBookLayout.ingredientColumns(top, 9));
    }
}
