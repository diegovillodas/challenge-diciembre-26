package com.dalogax.similarproducts.application;

import java.time.Duration;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;
import com.dalogax.similarproducts.domain.ProductId;
import com.dalogax.similarproducts.application.model.RecommendationResult;
import com.dalogax.similarproducts.application.error.CatalogFailure;
import static org.junit.jupiter.api.Assertions.*;

class AdmissionLimitedRecommendationsTest {
    private final ProductId id=new ProductId("1");
    @Test void acquiresOnlyOnSubscriptionRejectsAndReleasesOnCancellation() {
        var calls=new AtomicInteger();
        var limited=new AdmissionLimitedRecommendations(origin -> { calls.incrementAndGet(); return Mono.never(); },1);
        var pending=limited.execute(id);
        assertEquals(0,limited.activeRequests());
        var first=StepVerifier.create(pending).expectSubscription().then(() -> {
            assertEquals(1,limited.activeRequests());
            StepVerifier.create(limited.execute(id))
                .expectErrorMatches(e -> e instanceof CatalogFailure f && f.kind()==CatalogFailure.Kind.CAPACITY).verify(Duration.ofSeconds(2));
            assertEquals(1,calls.get());
        }).thenCancel();
        first.verify(Duration.ofSeconds(2));
        assertEquals(0,limited.activeRequests());
        StepVerifier.create(limited.execute(id)).thenCancel().verify(Duration.ofSeconds(2));
        assertEquals(0,limited.activeRequests());
    }
    @Test void releasesBeforeSuccessOrErrorIsDelivered() {
        var success=new AdmissionLimitedRecommendations(origin -> Mono.just(new RecommendationResult(List.of(),false)),1);
        StepVerifier.create(success.execute(id)).assertNext(r -> assertEquals(0,success.activeRequests())).verifyComplete();
        var failure=new AdmissionLimitedRecommendations(origin -> { throw new IllegalStateException("failure"); },1);
        StepVerifier.create(failure.execute(id)).expectError(IllegalStateException.class).verify(Duration.ofSeconds(2));
        assertEquals(0,failure.activeRequests());
    }
}
