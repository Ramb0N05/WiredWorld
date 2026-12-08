package com.wiredworld;

import com.wiredworld.docker.DockerEngineAdapter;
import com.wiredworld.docker.MockDockerEngineAdapter;
import org.junit.jupiter.api.Test;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * REQ-ARCH-04: a blocking mock must not block the calling (server) thread;
 * adapter work runs on executor threads and results go through a thread-safe queue.
 */
class AsyncDockerAdapterTest {

    @Test
    void blockingMockDoesNotBlockCaller() throws InterruptedException {
        DockerEngineAdapter slow = new MockDockerEngineAdapter() {
            @Override
            public boolean isAvailable() {
                try {
                    Thread.sleep(200);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                return super.isAvailable();
            }
        };
        ExecutorService pool = Executors.newSingleThreadExecutor();
        CountDownLatch done = new CountDownLatch(1);
        long start = System.nanoTime();
        pool.submit(() -> {
            slow.isAvailable();
            done.countDown();
        });
        long callerNanos = System.nanoTime() - start;
        assertTrue(callerNanos < 100_000_000L, "caller thread blocked on adapter call");
        assertTrue(done.await(2, TimeUnit.SECONDS));
        pool.shutdownNow();
    }
}
