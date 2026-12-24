package com.adamkali.dwm.tardis.logic;

import com.adamkali.dwm.tardis.logic.DoorLeafLogic.Aim;
import com.adamkali.dwm.tardis.logic.DoorLeafLogic.Leaves;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DoorLeafLogicTest {
    @Test
    void fromClosed_theLeftOpensAloneAndAnythingElseOpensBoth() {
        assertEquals(Leaves.LEFT_ONLY, DoorLeafLogic.next(Leaves.CLOSED, Aim.LEFT));
        assertEquals(Leaves.OPEN, DoorLeafLogic.next(Leaves.CLOSED, Aim.RIGHT));
        assertEquals(Leaves.OPEN, DoorLeafLogic.next(Leaves.CLOSED, Aim.BOTH));
    }

    @Test
    void withTheLeftOpen_theLeftClosesAndAnythingElseOpensTheRight() {
        assertEquals(Leaves.CLOSED, DoorLeafLogic.next(Leaves.LEFT_ONLY, Aim.LEFT));
        assertEquals(Leaves.OPEN, DoorLeafLogic.next(Leaves.LEFT_ONLY, Aim.RIGHT));
        assertEquals(Leaves.OPEN, DoorLeafLogic.next(Leaves.LEFT_ONLY, Aim.BOTH));
    }

    @Test
    void withBothOpen_theRightClosesAloneAndAnythingElseClosesBoth() {
        assertEquals(Leaves.CLOSED, DoorLeafLogic.next(Leaves.OPEN, Aim.LEFT));
        assertEquals(Leaves.LEFT_ONLY, DoorLeafLogic.next(Leaves.OPEN, Aim.RIGHT));
        assertEquals(Leaves.CLOSED, DoorLeafLogic.next(Leaves.OPEN, Aim.BOTH));
    }

    @Test
    void singleDoor_opensBothInsideLeavesAndShutsWhateverIsOpen() {
        for (Leaves open : new Leaves[]{Leaves.LEFT_ONLY, Leaves.OPEN}) {
            assertEquals(Leaves.CLOSED, DoorLeafLogic.next(open, DoorLeafLogic.singleDoorAim(open.left())));
        }
        assertEquals(Leaves.OPEN, DoorLeafLogic.next(Leaves.CLOSED, DoorLeafLogic.singleDoorAim(false)));
    }

    @Test
    void opensAny_isTrueOnlyWhenALeafOpens() {
        assertTrue(DoorLeafLogic.opensAny(Leaves.LEFT_ONLY, Leaves.OPEN));
        assertFalse(DoorLeafLogic.opensAny(Leaves.OPEN, Leaves.LEFT_ONLY));
    }
}
