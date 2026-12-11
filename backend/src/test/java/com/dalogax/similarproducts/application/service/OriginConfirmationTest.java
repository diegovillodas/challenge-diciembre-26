package com.dalogax.similarproducts.application.service;

import java.math.BigDecimal;
import java.time.Duration;
import org.junit.jupiter.api.Test;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;
import com.dalogax.similarproducts.application.error.CatalogFailure;
import com.dalogax.similarproducts.application.service.GetSimilarProductsService;
import com.dalogax.similarproducts.domain.ProductId;
import com.dalogax.similarproducts.domain.ProductDetail;

class OriginConfirmationTest {
    @Test void mismatchedOriginDetailCannotConfirmExistence() {
        var origin = new ProductId("requested");
        var other = new ProductDetail(new ProductId("different"), "item", BigDecimal.ONE, true);
        var service = new GetSimilarProductsService(
            id -> Mono.error(new CatalogFailure(CatalogFailure.Kind.NOT_FOUND, CatalogFailure.Operation.SIMILAR_IDS)),
            id -> Mono.just(other), 3, Duration.ofSeconds(1));
        StepVerifier.create(service.execute(origin))
            .expectErrorMatches(error -> error instanceof CatalogFailure failure
                && failure.kind() == CatalogFailure.Kind.INVALID_PAYLOAD)
            .verify(Duration.ofSeconds(2));
    }
}
