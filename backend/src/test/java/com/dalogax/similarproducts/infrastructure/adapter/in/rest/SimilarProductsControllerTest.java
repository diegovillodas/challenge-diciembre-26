package com.dalogax.similarproducts.infrastructure.adapter.in.rest;

import java.math.BigDecimal;
import java.util.List;
import java.time.Duration;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Mono;
import tools.jackson.databind.json.JsonMapper;
import com.dalogax.similarproducts.application.error.CatalogFailure;
import com.dalogax.similarproducts.application.model.RecommendationResult;
import com.dalogax.similarproducts.application.port.in.GetSimilarProductsUseCase;
import com.dalogax.similarproducts.infrastructure.adapter.in.rest.SimilarProductsController;
import com.dalogax.similarproducts.infrastructure.adapter.in.rest.ApiExceptionHandler;
import com.dalogax.similarproducts.domain.*;
import static org.junit.jupiter.api.Assertions.*;

class SimilarProductsControllerTest {
    private WebTestClient client(GetSimilarProductsUseCase useCase) {
        return WebTestClient.bindToController(new SimilarProductsController(useCase)).controllerAdvice(new ApiExceptionHandler()).build();
    }
    @Test void exposesArrayAndPartialHeaderWithoutDomainEnvelope() {
        var product=new ProductDetail(new ProductId("2"),"Dress",new BigDecimal("19.99"),false);
        var response=client(id -> Mono.just(new RecommendationResult(List.of(product),true)))
            .get().uri("/product/1/similar").exchange().expectStatus().isOk()
            .expectHeader().valueEquals("X-Recommendations-Partial","true")
            .expectBody().returnResult().getResponseBody();
        var root=JsonMapper.builder().build().readTree(response);
        assertTrue(root.isArray()); assertEquals(1,root.size());
        assertEquals("2",root.get(0).get("id").asString());
        assertFalse(root.get(0).get("availability").booleanValue());
    }
    @Test void emptyCandidatesAreValidAndNonPartial() {
        client(id -> Mono.just(new RecommendationResult(List.of(),false))).get().uri("/product/alpha/similar")
            .exchange().expectStatus().isOk().expectHeader().valueEquals("X-Recommendations-Partial","false")
            .expectBody().json("[]");
    }
    @Test void errorsExposeOnlyConstantMessage() {
        for(var kind: List.of(CatalogFailure.Kind.NOT_FOUND,CatalogFailure.Kind.UPSTREAM,CatalogFailure.Kind.CAPACITY,CatalogFailure.Kind.TIMEOUT)) {
            int status=switch(kind) { case NOT_FOUND -> 404; case CAPACITY -> 503; case TIMEOUT -> 504; default -> 502; };
            String message=switch(kind) { case NOT_FOUND -> "Product not found"; case CAPACITY -> "Service is temporarily busy"; case TIMEOUT -> "Product information request timed out"; default -> "Product information is temporarily unavailable"; };
            var body=client(id -> Mono.error(new CatalogFailure(kind,CatalogFailure.Operation.RECOMMENDATIONS)))
                .get().uri("/product/1/similar").exchange().expectStatus().isEqualTo(status).expectBody().returnResult().getResponseBody();
            var json=JsonMapper.builder().build().readTree(body); assertEquals(1,json.size());
            assertEquals(message,json.get("message").asString());
        }
    }

    @Test void internalFailureDoesNotExposeTechnicalDetails() {
        var bytes=client(id -> Mono.error(new IllegalStateException("secret upstream URL and credentials")))
            .get().uri("/product/1/similar").exchange().expectStatus().is5xxServerError()
            .expectBody().returnResult().getResponseBody();
        var json=JsonMapper.builder().build().readTree(bytes);
        assertEquals(1,json.size());
        assertEquals("Unexpected service error",json.get("message").asString());
    }
}
