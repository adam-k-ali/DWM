package com.adamkali.dwm.block.chalkboard;

import com.adamkali.dwm.block.chalkboard.ChalkboardSaveRules.Lock;
import com.adamkali.dwm.block.chalkboard.ChalkboardSaveRules.Request;
import com.adamkali.dwm.block.chalkboard.ChalkboardSaveRules.Verdict;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class ChalkboardSaveRulesTest {
    private static final byte[] GOOD = new byte[ChalkCanvas.PACKED_BYTES];
    private static final List<byte[]> WALL = List.of(GOOD, GOOD);

    private static Request ok() {
        return new Request(WALL, true, true, true, true, 1000, 0);
    }

    private static Request with(List<byte[]> canvases, boolean board, boolean wall, boolean reach, boolean lock, long now, long last) {
        return new Request(canvases, board, wall, reach, lock, now, last);
    }

    @Test
    void aWellFormedSaveIsAccepted() {
        assertEquals(Verdict.OK, ChalkboardSaveRules.check(ok()));
    }

    @Test
    void rejectsAMissingBoardFirst() {
        assertEquals(Verdict.NOT_A_CHALKBOARD, ChalkboardSaveRules.check(with(List.of(new byte[3]), false, false, false, false, 0, 0)));
    }

    @Test
    void rejectsAWallThatIsNotTheOneTheServerFound() {
        assertEquals(Verdict.BAD_WALL, ChalkboardSaveRules.check(with(WALL, true, false, true, true, 1000, 0)));
    }

    @Test
    void rejectsBadCanvasesInAnyBoard() {
        assertEquals(Verdict.BAD_CANVAS, ChalkboardSaveRules.check(with(List.of(GOOD, new byte[10]), true, true, true, true, 1000, 0)));
        byte[] nibble = new byte[ChalkCanvas.PACKED_BYTES];
        nibble[0] = 0x0F;
        assertEquals(Verdict.BAD_CANVAS, ChalkboardSaveRules.check(with(List.of(nibble, GOOD), true, true, true, true, 1000, 0)));
    }

    @Test
    void rejectsOutOfReachWithoutLockAndTooSoon() {
        assertEquals(Verdict.OUT_OF_REACH, ChalkboardSaveRules.check(with(WALL, true, true, false, true, 1000, 0)));
        assertEquals(Verdict.NO_LOCK, ChalkboardSaveRules.check(with(WALL, true, true, true, false, 1000, 0)));
        assertEquals(Verdict.TOO_SOON, ChalkboardSaveRules.check(with(WALL, true, true, true, true, 1000, 996)));
        assertEquals(Verdict.OK, ChalkboardSaveRules.check(with(WALL, true, true, true, true, 1000, 995)));
    }

    @Test
    void lockExpiresAfterFiveMinutesOrWhenTheOwnerWalksOff() {
        UUID owner = UUID.randomUUID();
        Lock lock = new Lock(owner, 100);
        assertTrue(ChalkboardSaveRules.isActive(lock, 100 + 5999, 4.0));
        assertFalse(ChalkboardSaveRules.isActive(lock, 100 + 6000, 4.0));
        assertTrue(ChalkboardSaveRules.isActive(lock, 200, 64.0));
        assertFalse(ChalkboardSaveRules.isActive(lock, 200, 64.01));
        assertFalse(ChalkboardSaveRules.isActive(null, 200, 0));
    }

    @Test
    void onlyOneWriterMayHoldTheLockAndMustBeAllowedToBuild() {
        UUID owner = UUID.randomUUID();
        UUID other = UUID.randomUUID();
        Lock lock = new Lock(owner, 0);
        assertTrue(ChalkboardSaveRules.mayHold(lock, owner, 10, 1.0, true));
        assertFalse(ChalkboardSaveRules.mayHold(lock, other, 10, 1.0, true));
        assertTrue(ChalkboardSaveRules.mayHold(lock, other, 6001, 1.0, true), "expired lock is free");
        assertTrue(ChalkboardSaveRules.mayHold(null, other, 10, 0, true));
        assertFalse(ChalkboardSaveRules.mayHold(null, other, 10, 0, false), "adventure mode cannot draw");
    }
}
