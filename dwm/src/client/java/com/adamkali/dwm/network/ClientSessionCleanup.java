package com.adamkali.dwm.network;

import java.util.concurrent.atomic.AtomicReference;

/**
 * Runs the leave-world cleanup on the client thread, once per play session.
 * <p>
 * Fabric can fire {@code DISCONNECT} on a Netty thread, where GL objects cannot be freed. Hopping over with
 * {@code Minecraft.execute} is not reliable either: {@code Minecraft.disconnect} drops all queued tasks at about
 * the same moment. So the event only records which session ended, and the client thread picks it up on its next
 * tick, or when the next session starts if that comes first.
 *
 * @param <S> session identity, compared by reference (the connection)
 */
final class ClientSessionCleanup<S> {
    private final Runnable cleanup;
    private final AtomicReference<S> ended = new AtomicReference<>();
    /** The session whose state is live. Client thread only. */
    private S current;

    ClientSessionCleanup(Runnable cleanup) {
        this.cleanup = cleanup;
    }

    /** Client thread, before the session receives any payload. Clears what an earlier session left behind. */
    void started(S session) {
        if (current != null && current != session) {
            cleanup.run();
        }
        current = session;
    }

    /** Any thread. */
    void ended(S session) {
        ended.set(session);
    }

    /** Client thread. Cleans up if the live session has ended; a late event from an older one is ignored. */
    void drain() {
        S session = ended.getAndSet(null);
        if (session != null && session == current) {
            current = null;
            cleanup.run();
        }
    }
}
