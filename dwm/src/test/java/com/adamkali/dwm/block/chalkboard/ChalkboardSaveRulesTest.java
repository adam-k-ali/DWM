package com.adamkali.dwm.block.chalkboard;

import com.adamkali.dwm.block.chalkboard.ChalkboardSaveRules.Lock;
import com.adamkali.dwm.block.chalkboard.ChalkboardSaveRules.NextBoard;
import com.adamkali.dwm.block.chalkboard.ChalkboardSaveRules.Request;
import com.adamkali.dwm.block.chalkboard.ChalkboardSaveRules.Verdict;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class ChalkboardSaveRulesTest {
    private static final byte[] GOOD = new byte[ChalkCanvas.PACKED_BYTES];

    private static Request ok() {
        return new Request(GOOD, true, true, true, 1000, 0, Optional.empty());
    }

    private static Request with(byte[] canvas, boolean board, boolean reach, boolean lock, long now, long last, Optional<NextBoard> next) {
        return new Request(canvas, board, reach, lock, now, last, next);
    }

    @Test
    void aWellFormedSaveIsAccepted() {
        assertEquals(Verdict.OK, ChalkboardSaveRules.check(ok()));
    }

    @Test
    void rejectsAMissingBoardFirst() {
        assertEquals(Verdict.NOT_A_CHALKBOARD, ChalkboardSaveRules.check(with(new byte[3], false, false, false, 0, 0, Optional.empty())));
    }

    @Test
    void rejectsBadCanvases() {
        assertEquals(Verdict.BAD_CANVAS, ChalkboardSaveRules.check(with(new byte[10], true, true, true, 1000, 0, Optional.empty())));
        byte[] nibble = new byte[ChalkCanvas.PACKED_BYTES];
        nibble[0] = 0x0F;
        assertEquals(Verdict.BAD_CANVAS, ChalkboardSaveRules.check(with(nibble, true, true, true, 1000, 0, Optional.empty())));
    }

    @Test
    void rejectsOutOfReachWithoutLockAndTooSoon() {
        assertEquals(Verdict.OUT_OF_REACH, ChalkboardSaveRules.check(with(GOOD, true, false, true, 1000, 0, Optional.empty())));
        assertEquals(Verdict.NO_LOCK, ChalkboardSaveRules.check(with(GOOD, true, true, false, 1000, 0, Optional.empty())));
        assertEquals(Verdict.TOO_SOON, ChalkboardSaveRules.check(with(GOOD, true, true, true, 1000, 996, Optional.empty())));
        assertEquals(Verdict.OK, ChalkboardSaveRules.check(with(GOOD, true, true, true, 1000, 995, Optional.empty())));
    }

    @Test
    void nextBoardMustBeAnAdjacentChalkboardWithTheSameFacing() {
        assertEquals(Verdict.OK, ChalkboardSaveRules.check(with(GOOD, true, true, true, 1000, 0,
                Optional.of(new NextBoard(true, true, true)))));
        for (NextBoard bad : new NextBoard[]{new NextBoard(false, true, true), new NextBoard(true, false, true), new NextBoard(true, true, false)}) {
            assertEquals(Verdict.BAD_NEXT, ChalkboardSaveRules.check(with(GOOD, true, true, true, 1000, 0, Optional.of(bad))));
        }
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
