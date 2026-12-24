package com.adamkali.dwm.network;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ClientSessionCleanupTest {
    private final List<Thread> cleanups = new ArrayList<>();
    private final ClientSessionCleanup<Object> sessions =
            new ClientSessionCleanup<>(() -> cleanups.add(Thread.currentThread()));
    private final Object first = new Object();
    private final Object second = new Object();

    @Test
    void disconnectOnAnotherThreadCleansUpOnceOnTheDrainingThread() throws InterruptedException {
        sessions.started(first);

        Thread netty = new Thread(() -> sessions.ended(first));
        netty.start();
        netty.join();
        assertEquals(List.of(), cleanups);

        sessions.drain();
        sessions.drain();
        assertEquals(List.of(Thread.currentThread()), cleanups);
    }

    @Test
    void reconnectBeforeTheDrainCleansUpFirstAndNeverAgain() {
        sessions.started(first);
        sessions.ended(first);

        sessions.started(second);
        assertEquals(1, cleanups.size());

        sessions.drain();
        assertEquals(1, cleanups.size());
    }

    @Test
    void lateDisconnectOfTheOldSessionLeavesTheNewOneAlone() {
        sessions.started(first);
        sessions.started(second);
        assertEquals(1, cleanups.size());

        sessions.ended(first);
        sessions.drain();
        assertEquals(1, cleanups.size());

        sessions.ended(second);
        sessions.drain();
        assertEquals(2, cleanups.size());
    }

    @Test
    void reconfiguringTheSameConnectionKeepsItsState() {
        sessions.started(first);
        sessions.started(first);
        sessions.drain();
        assertEquals(0, cleanups.size());
    }
}
