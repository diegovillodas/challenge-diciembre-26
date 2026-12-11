package com.dalogax.similarproducts.infrastructure.adapter.out.http;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;
import reactor.core.publisher.Mono;
import reactor.core.publisher.Sinks;
import reactor.test.StepVerifier;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InFlightRequestsTest {
    @Test void sharesAnActiveLookupByKeyAndFetchesAgainAfterCompletion() throws Exception {
        var loads = new ArrayList<String>();
        var firstResponse = Sinks.<String>one();
        var requests = new InFlightRequests<String, String>(id -> {
            loads.add(id);
            return loads.size() == 1 ? firstResponse.asMono() : Mono.just(id + " fresh");
        });

        var first = requests.get("a").toFuture();
        var second = requests.get("a").toFuture();
        StepVerifier.create(requests.get("b")).expectNext("b fresh").verifyComplete();
        assertEquals(List.of("a", "b"), loads);

        assertEquals(Sinks.EmitResult.OK, firstResponse.tryEmitValue("a shared"));
        assertEquals("a shared", first.get(1, TimeUnit.SECONDS));
        assertEquals("a shared", second.get(1, TimeUnit.SECONDS));
        StepVerifier.create(requests.get("a")).expectNext("a fresh").verifyComplete();
        assertEquals(List.of("a", "b", "a"), loads);
    }

    @Test void keepsTheLookupAliveForOtherCallersAndCancelsAfterTheLastLeaves() {
        var loads = new AtomicInteger();
        var cancellations = new AtomicInteger();
        var requests = new InFlightRequests<String, String>(id -> {
            if (loads.incrementAndGet() == 1) {
                return Mono.<String>never().doOnCancel(cancellations::incrementAndGet);
            }
            return Mono.just("fresh");
        });

        var first = requests.get("a").toFuture();
        var second = requests.get("a").toFuture();
        assertTrue(first.cancel(true));
        assertEquals(0, cancellations.get());
        assertTrue(second.cancel(true));
        assertEquals(1, cancellations.get());
        StepVerifier.create(requests.get("a")).expectNext("fresh").verifyComplete();
        assertEquals(2, loads.get());
    }

    @Test void fetchesAgainAfterFailure() {
        var loads = new AtomicInteger();
        var requests = new InFlightRequests<String, String>(id -> loads.incrementAndGet() == 1
            ? Mono.error(new IllegalStateException("catalog unavailable")) : Mono.just("recovered"));

        StepVerifier.create(requests.get("a")).expectError(IllegalStateException.class).verify(Duration.ofSeconds(1));
        StepVerifier.create(requests.get("a")).expectNext("recovered").verifyComplete();
    }
}
