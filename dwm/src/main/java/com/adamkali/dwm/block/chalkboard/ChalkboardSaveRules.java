package com.adamkali.dwm.block.chalkboard;

import java.util.Optional;
import java.util.UUID;

/**
 * The server-side rules for a chalkboard save and for the one-writer-at-a-time lock, as pure functions of plain
 * values so they can be unit tested. The save handler gathers the facts from the world and asks {@link #check}.
 */
public final class ChalkboardSaveRules {
    /** A lock lasts at most 5 minutes. */
    public static final long LOCK_TICKS = 5 * 60 * 20;
    /** A writer further than this many blocks from the board loses the lock. */
    public static final double LOCK_RANGE = 8.0;
    /** Minimum ticks between two saves from the same player. */
    public static final long MIN_TICKS_BETWEEN_SAVES = 5;

    private ChalkboardSaveRules() {
    }

    public enum Verdict {
        OK,
        BAD_CANVAS,
        NOT_A_CHALKBOARD,
        OUT_OF_REACH,
        NO_LOCK,
        TOO_SOON,
        BAD_NEXT
    }

    /** What the server found out about the board the save names as the next one to open. */
    public record NextBoard(boolean isChalkboard, boolean adjacent, boolean sameFacing) {
    }

    /**
     * Facts about one save request. {@code reachable} is {@code player.isWithinBlockInteractionRange(pos, 1.0)}.
     * {@code lastSaveTick} is the tick of that player's previous accepted save, or a very negative number.
     */
    public record Request(
            byte[] canvas,
            boolean isChalkboard,
            boolean reachable,
            boolean holdsLock,
            long gameTime,
            long lastSaveTick,
            Optional<NextBoard> next
    ) {
    }

    public static Verdict check(Request request) {
        if (!request.isChalkboard()) {
            return Verdict.NOT_A_CHALKBOARD;
        }
        if (!ChalkCanvas.isValidPacked(request.canvas())) {
            return Verdict.BAD_CANVAS;
        }
        if (!request.reachable()) {
            return Verdict.OUT_OF_REACH;
        }
        if (!request.holdsLock()) {
            return Verdict.NO_LOCK;
        }
        if (request.gameTime() - request.lastSaveTick() < MIN_TICKS_BETWEEN_SAVES) {
            return Verdict.TOO_SOON;
        }
        if (request.next().isPresent()) {
            NextBoard next = request.next().get();
            if (!next.isChalkboard() || !next.adjacent() || !next.sameFacing()) {
                return Verdict.BAD_NEXT;
            }
        }
        return Verdict.OK;
    }

    /** Who holds a board's lock and since when. */
    public record Lock(UUID owner, long acquiredAt) {
    }

    /** A lock is active until it is {@link #LOCK_TICKS} old or its owner is further than {@link #LOCK_RANGE}. */
    public static boolean isActive(Lock lock, long gameTime, double ownerDistanceSqr) {
        return lock != null
                && gameTime - lock.acquiredAt() < LOCK_TICKS
                && ownerDistanceSqr <= LOCK_RANGE * LOCK_RANGE;
    }

    /**
     * Whether {@code player} may take or keep the lock: they must be allowed to build, and either hold it already,
     * or there is no active lock.
     */
    public static boolean mayHold(Lock current, UUID player, long gameTime, double ownerDistanceSqr, boolean mayBuild) {
        if (!mayBuild) {
            return false;
        }
        return !isActive(current, gameTime, ownerDistanceSqr) || current.owner().equals(player);
    }
}
