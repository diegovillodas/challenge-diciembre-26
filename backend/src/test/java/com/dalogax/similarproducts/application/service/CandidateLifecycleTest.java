package com.dalogax.similarproducts.application.service;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;
import reactor.core.publisher.*;
import reactor.test.StepVerifier;
import reactor.test.scheduler.VirtualTimeScheduler;
import com.dalogax.similarproducts.application.error.CatalogFailure;
import com.dalogax.similarproducts.application.service.GetSimilarProductsService;
import com.dalogax.similarproducts.domain.*;
import static org.junit.jupiter.api.Assertions.*;

class CandidateLifecycleTest {
    private final ProductId origin=new ProductId("origin");
    @Test void limitsConcurrentCandidatesAndReleasesTheirResources() {
        var active=new AtomicInteger(); var peak=new AtomicInteger();
        var candidates=java.util.stream.IntStream.range(0,7).mapToObj(i -> new ProductId(Integer.toString(i))).toList();
        StepVerifier.withVirtualTime(() -> {
            var timer=VirtualTimeScheduler.get();
            return new GetSimilarProductsService(id -> Mono.just(candidates), id -> Mono.using(
                () -> { int count=active.incrementAndGet(); peak.accumulateAndGet(count,Math::max); return id; },
                resource -> Mono.delay(Duration.ofMillis(10)).map(t -> new ProductDetail(resource,"item",BigDecimal.ONE,true)),
                resource -> active.decrementAndGet(),true),2,Duration.ofMillis(100),
                () -> timer.now(TimeUnit.NANOSECONDS)).execute(origin);
        }).thenAwait(Duration.ofMillis(100)).assertNext(result -> {
            assertEquals(candidates,result.products().stream().map(ProductDetail::id).toList());
            assertFalse(result.partial());
        }).expectComplete().verify(Duration.ofSeconds(2));
        assertEquals(2,peak.get()); assertEquals(0,active.get());
    }
    @Test void callerCancellationStopsSubscribedCandidatesAndDoesNotStartMore() {
        var started=new AtomicInteger(); var canceled=new AtomicInteger();
        var candidates=List.of(new ProductId("a"),new ProductId("b"),new ProductId("c"));
        var service=new GetSimilarProductsService(id -> Mono.just(candidates), id -> Mono.defer(() -> {
            started.incrementAndGet(); return Mono.<ProductDetail>never().doOnCancel(canceled::incrementAndGet);
        }),2,Duration.ofSeconds(1));
        StepVerifier.create(service.execute(origin)).then(() -> assertEquals(2,started.get())).thenCancel().verify(Duration.ofSeconds(2));
        assertEquals(2,started.get()); assertEquals(2,canceled.get());
    }
    @Test void emptyDetailIsNotAnEmptySuccessfulRecommendation() {
        var service=new GetSimilarProductsService(id -> Mono.just(List.of(new ProductId("a"))),
            id -> Mono.empty(),2,Duration.ofSeconds(1));
        StepVerifier.create(service.execute(origin)).expectErrorMatches(e -> e instanceof CatalogFailure f
            && f.kind()==CatalogFailure.Kind.INVALID_PAYLOAD).verify(Duration.ofSeconds(2));
    }
}
