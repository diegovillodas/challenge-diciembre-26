package com.dalogax.similarproducts.application.service;

import java.time.Duration;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;
import reactor.test.scheduler.VirtualTimeScheduler;
import com.dalogax.similarproducts.application.error.CatalogFailure;
import com.dalogax.similarproducts.application.service.GetSimilarProductsService;
import com.dalogax.similarproducts.domain.ProductId;
import static org.junit.jupiter.api.Assertions.*;

class RecommendationDeadlineTest {
    private final ProductId origin=new ProductId("origin");
    private static boolean timeout(Throwable e) { return e instanceof CatalogFailure f && f.kind()==CatalogFailure.Kind.TIMEOUT; }
    private static CatalogFailure failure(CatalogFailure.Kind kind) { return new CatalogFailure(kind,CatalogFailure.Operation.PRODUCT_DETAIL); }

    @Test void idsTimeoutDoesNotStartDetails() {
        var calls=new AtomicInteger();
        StepVerifier.withVirtualTime(() -> {
            var timer=VirtualTimeScheduler.get();
            return new GetSimilarProductsService(id -> Mono.never(),id -> { calls.incrementAndGet(); return Mono.never(); },
                2,Duration.ofMillis(100),() -> timer.now(TimeUnit.NANOSECONDS)).execute(origin);
        }).thenAwait(Duration.ofMillis(101)).expectErrorMatches(RecommendationDeadlineTest::timeout).verify(Duration.ofSeconds(2));
        assertEquals(0,calls.get());
    }

    @Test void exceptionalOriginCheckDoesNotResetBudget() {
        var canceled=new AtomicInteger();
        StepVerifier.withVirtualTime(() -> {
            var timer=VirtualTimeScheduler.get();
            return new GetSimilarProductsService(id -> Mono.delay(Duration.ofMillis(70)).then(Mono.error(
                new CatalogFailure(CatalogFailure.Kind.NOT_FOUND,CatalogFailure.Operation.SIMILAR_IDS))),
                id -> Mono.<com.dalogax.similarproducts.domain.ProductDetail>never().doOnCancel(canceled::incrementAndGet),
                2,Duration.ofMillis(100),() -> timer.now(TimeUnit.NANOSECONDS)).execute(origin);
        }).thenAwait(Duration.ofMillis(101)).expectErrorMatches(RecommendationDeadlineTest::timeout).verify(Duration.ofSeconds(2));
        assertEquals(1,canceled.get());
    }

    @Test void noCompletedCandidatesProducesTimeoutNotEmptySuccess() {
        var canceled=new AtomicInteger();
        StepVerifier.withVirtualTime(() -> {
            var timer=VirtualTimeScheduler.get();
            return new GetSimilarProductsService(id -> Mono.just(List.of(new ProductId("a"),new ProductId("b"))),
                id -> Mono.<com.dalogax.similarproducts.domain.ProductDetail>never().doOnCancel(canceled::incrementAndGet),
                2,Duration.ofMillis(100),() -> timer.now(TimeUnit.NANOSECONDS)).execute(origin);
        }).thenAwait(Duration.ofMillis(101)).expectErrorMatches(RecommendationDeadlineTest::timeout).verify(Duration.ofSeconds(2));
        assertEquals(2,canceled.get());
    }

    @Test void failurePriorityDoesNotDependOnCandidateOrder() {
        for(var order: List.of(List.of("upstream","capacity","timeout"),List.of("timeout","capacity","upstream"))) {
            var candidates=order.stream().map(ProductId::new).toList();
            var service=new GetSimilarProductsService(id -> Mono.just(candidates), id -> Mono.error(failure(switch(id.value()) {
                case "timeout" -> CatalogFailure.Kind.TIMEOUT; case "capacity" -> CatalogFailure.Kind.CAPACITY; default -> CatalogFailure.Kind.UPSTREAM;
            })),3,Duration.ofSeconds(1));
            StepVerifier.create(service.execute(origin)).expectErrorMatches(RecommendationDeadlineTest::timeout).verify(Duration.ofSeconds(2));
        }
    }
}
