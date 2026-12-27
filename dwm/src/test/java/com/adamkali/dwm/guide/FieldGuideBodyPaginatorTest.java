package com.adamkali.dwm.guide;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FieldGuideBodyPaginatorTest {
    @Test
    void shortBody_fitsOnOneSpread() {
        assertEquals(
                List.of(new FieldGuideBodyPaginator.Spread(0, 4, 0)),
                FieldGuideBodyPaginator.paginate(4, 6, 12)
        );
    }

    @Test
    void textOnlyBody_flowsOntoTheRightPageBeforeANewSpread() {
        assertEquals(
                List.of(
                        new FieldGuideBodyPaginator.Spread(0, 5, 8),
                        new FieldGuideBodyPaginator.Spread(13, 4, 0)
                ),
                FieldGuideBodyPaginator.paginate(17, 5, 8)
        );
    }

    @Test
    void recipeBody_usesOnlyTheLeftPageAndDropsNoLines() {
        List<FieldGuideBodyPaginator.Spread> spreads = FieldGuideBodyPaginator.paginate(17, 8, 0);
        assertEquals(3, spreads.size());
        assertTrue(spreads.stream().allMatch(spread -> spread.right() == 0));
        assertEquals(17, spreads.stream().mapToInt(FieldGuideBodyPaginator.Spread::left).sum());
    }

    @Test
    void emptyBody_keepsOneSpread() {
        assertEquals(
                List.of(new FieldGuideBodyPaginator.Spread(0, 0, 0)),
                FieldGuideBodyPaginator.paginate(0, 5, 0)
        );
    }
}
