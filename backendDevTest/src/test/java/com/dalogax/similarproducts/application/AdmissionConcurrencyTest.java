package com.dalogax.similarproducts.application;

import java.time.Duration;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;
import reactor.core.Disposable;
import reactor.core.publisher.*;
import reactor.test.StepVerifier;
import com.dalogax.similarproducts.application.error.CatalogFailure;
import com.dalogax.similarproducts.application.model.RecommendationResult;
import com.dalogax.similarproducts.domain.ProductId;
import static org.junit.jupiter.api.Assertions.*;

class AdmissionConcurrencyTest {
    private final ProductId id=new ProductId("1");
    @Test void concurrentSubscribersNeverExceedGlobalLimitAndRecover() throws Exception {
        var calls=new AtomicInteger(); var rejected=new AtomicInteger(); var unexpected=new AtomicInteger();
        var peak=new AtomicInteger();
        var handles=new ConcurrentLinkedQueue<Disposable>();
        var limited=new AdmissionLimitedRecommendations(origin -> { calls.incrementAndGet(); return Mono.never(); },8);
        var workers=Executors.newFixedThreadPool(16);
        var start=new CountDownLatch(1);
        try {
            var tasks=new ArrayList<Future<?>>();
            for(int i=0;i<64;i++) tasks.add(workers.submit(() -> {
                try {
                    if(!start.await(5,TimeUnit.SECONDS)) throw new IllegalStateException("Start barrier timed out");
                    handles.add(limited.execute(id).subscribe(result -> unexpected.incrementAndGet(),error -> {
                        if(error instanceof CatalogFailure f && f.kind()==CatalogFailure.Kind.CAPACITY) rejected.incrementAndGet();
                        else unexpected.incrementAndGet();
                    }));
                    peak.accumulateAndGet(limited.activeRequests(),Math::max);
                } catch(InterruptedException ex) { Thread.currentThread().interrupt(); throw new IllegalStateException(ex); }
            }));
            start.countDown();
            for(var task:tasks) task.get(10,TimeUnit.SECONDS);
            assertEquals(8,calls.get()); assertEquals(56,rejected.get()); assertEquals(0,unexpected.get());
            assertEquals(8,limited.activeRequests()); assertTrue(peak.get()<=8);
            handles.forEach(Disposable::dispose);
            assertEquals(0,limited.activeRequests());
            StepVerifier.create(limited.execute(id)).thenCancel().verify(Duration.ofSeconds(2));
            assertEquals(0,limited.activeRequests());
        } finally {
            start.countDown(); handles.forEach(Disposable::dispose); workers.shutdownNow();
            assertTrue(workers.awaitTermination(5,TimeUnit.SECONDS));
        }
    }

    @Test void racingErrorAndCancellationReleaseExactlyOnce() throws Exception {
        var workers=Executors.newFixedThreadPool(2);
        try {
            for(int iteration=0;iteration<100;iteration++) {
                var signal=Sinks.<RecommendationResult>one();
                var limited=new AdmissionLimitedRecommendations(origin -> signal.asMono(),1);
                var handle=limited.execute(id).subscribe(result -> {},error -> {});
                assertEquals(1,limited.activeRequests());
                var start=new CountDownLatch(1);
                var cancel=workers.submit(() -> { await(start); handle.dispose(); });
                var fail=workers.submit(() -> { await(start); signal.tryEmitError(new IllegalStateException("controlled failure")); });
                start.countDown(); cancel.get(5,TimeUnit.SECONDS); fail.get(5,TimeUnit.SECONDS);
                assertEquals(0,limited.activeRequests(),"Permit leaked or released twice at iteration "+iteration);
                StepVerifier.create(limited.execute(id)).expectError(IllegalStateException.class).verify(Duration.ofSeconds(2));
                assertEquals(0,limited.activeRequests());
            }
        } finally { workers.shutdownNow(); assertTrue(workers.awaitTermination(5,TimeUnit.SECONDS)); }
    }
    private static void await(CountDownLatch latch) {
        try { if(!latch.await(5,TimeUnit.SECONDS)) throw new IllegalStateException("Race barrier timed out"); }
        catch(InterruptedException ex) { Thread.currentThread().interrupt(); throw new IllegalStateException(ex); }
    }
}
