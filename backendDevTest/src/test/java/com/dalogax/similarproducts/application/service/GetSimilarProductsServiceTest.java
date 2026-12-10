package com.dalogax.similarproducts.application.service;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;
import reactor.test.scheduler.VirtualTimeScheduler;
import com.dalogax.similarproducts.application.port.out.SimilarProductsPort;
import com.dalogax.similarproducts.application.port.out.ProductDetailsPort;
import com.dalogax.similarproducts.application.service.GetSimilarProductsService;
import com.dalogax.similarproducts.application.model.RecommendationResult;
import com.dalogax.similarproducts.application.error.CatalogFailure;
import com.dalogax.similarproducts.domain.*;
import static org.junit.jupiter.api.Assertions.*;

class GetSimilarProductsServiceTest {
    private final ProductId origin=new ProductId("origin");
    private static ProductDetail product(ProductId id) { return new ProductDetail(id,"item",BigDecimal.ONE,false); }
    private static CatalogFailure error(CatalogFailure.Kind kind) { return new CatalogFailure(kind,CatalogFailure.Operation.PRODUCT_DETAIL); }
    private static List<ProductId> ids() { return List.of(new ProductId("a"),new ProductId("b"),new ProductId("c")); }
    @Test void restoresOrderAndDoesNotCheckOrigin() {
        var calls=new AtomicInteger();
        StepVerifier.withVirtualTime(() -> {
            var timer=VirtualTimeScheduler.get();
            var service=new GetSimilarProductsService(id -> Mono.just(ids()), id -> {
                assertNotEquals(origin,id); calls.incrementAndGet();
                long delay=id.value().equals("a")?30:10;
                return Mono.delay(Duration.ofMillis(delay)).map(t -> product(id));
            },3,Duration.ofMillis(100),() -> timer.now(TimeUnit.NANOSECONDS));
            return service.execute(origin);
        }).thenAwait(Duration.ofMillis(100)).assertNext(r -> {
            assertEquals(ids(),r.products().stream().map(ProductDetail::id).toList()); assertFalse(r.partial());
        }).expectComplete().verify(Duration.ofSeconds(2));
        assertEquals(3,calls.get());
    }
    @Test void retainsFastCandidatesBehindSlowAndCancelsPending() {
        var canceled=new AtomicInteger();
        StepVerifier.withVirtualTime(() -> {
            var timer=VirtualTimeScheduler.get();
            return new GetSimilarProductsService(id -> Mono.just(ids()), id ->
                Mono.delay(Duration.ofMillis(id.value().equals("a")?1000:10))
                    .map(t -> product(id)).doOnCancel(canceled::incrementAndGet),3,Duration.ofMillis(100),
                () -> timer.now(TimeUnit.NANOSECONDS)).execute(origin);
        }).thenAwait(Duration.ofMillis(100)).assertNext(r -> {
            assertEquals(List.of("b","c"),r.products().stream().map(p -> p.id().value()).toList()); assertTrue(r.partial());
        }).expectComplete().verify(Duration.ofSeconds(2));
        assertTrue(canceled.get()>0);
    }
    @Test void omitsExpectedFailuresAndDeduplicates() {
        var a=new ProductId("a"); var b=new ProductId("b"); var calls=new AtomicInteger();
        var service=new GetSimilarProductsService(id -> Mono.just(List.of(a,a,b)), id -> {
            calls.incrementAndGet(); return id.equals(a)?Mono.just(product(id)):Mono.error(error(CatalogFailure.Kind.UPSTREAM));
        },3,Duration.ofSeconds(1));
        StepVerifier.create(service.execute(origin)).assertNext(r -> { assertEquals(List.of(product(a)),r.products()); assertTrue(r.partial()); }).verifyComplete();
        assertEquals(2,calls.get());
    }
    @Test void distinguishesEmptyCandidatesMissingCandidatesAndTotalFailure() {
        ProductDetailsPort missing=id -> Mono.error(error(CatalogFailure.Kind.NOT_FOUND));
        StepVerifier.create(new GetSimilarProductsService(id -> Mono.just(List.of()),missing,3,Duration.ofSeconds(1)).execute(origin))
            .expectNext(new RecommendationResult(List.of(),false)).verifyComplete();
        StepVerifier.create(new GetSimilarProductsService(id -> Mono.just(ids()),missing,3,Duration.ofSeconds(1)).execute(origin))
            .expectNext(new RecommendationResult(List.of(),true)).verifyComplete();
        StepVerifier.create(new GetSimilarProductsService(id -> Mono.just(ids()),id -> Mono.error(error(CatalogFailure.Kind.CAPACITY)),3,Duration.ofSeconds(1)).execute(origin))
            .expectErrorMatches(e -> e instanceof CatalogFailure f && f.kind()==CatalogFailure.Kind.CAPACITY).verify(Duration.ofSeconds(2));
    }
    @Test void confirmsOriginOnlyAfterSimilarIdsNotFound() {
        SimilarProductsPort missing=id -> Mono.error(new CatalogFailure(CatalogFailure.Kind.NOT_FOUND,CatalogFailure.Operation.SIMILAR_IDS));
        StepVerifier.create(new GetSimilarProductsService(missing,id -> Mono.error(error(CatalogFailure.Kind.NOT_FOUND)),3,Duration.ofSeconds(1)).execute(origin))
            .expectErrorMatches(e -> e instanceof CatalogFailure f && f.kind()==CatalogFailure.Kind.NOT_FOUND).verify(Duration.ofSeconds(2));
        StepVerifier.create(new GetSimilarProductsService(missing,id -> Mono.just(product(id)),3,Duration.ofSeconds(1)).execute(origin))
            .expectErrorMatches(e -> e instanceof CatalogFailure f && f.kind()==CatalogFailure.Kind.UPSTREAM).verify(Duration.ofSeconds(2));
    }
    @Test void doesNotDisguiseProgrammingFailureAsPartialSuccess() {
        var service=new GetSimilarProductsService(id -> Mono.just(ids()),id -> Mono.error(new IllegalStateException("bug")),3,Duration.ofSeconds(1));
        StepVerifier.create(service.execute(origin)).expectError(IllegalStateException.class).verify(Duration.ofSeconds(2));
    }
}
