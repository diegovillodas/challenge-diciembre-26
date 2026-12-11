package com.dalogax.similarproducts.infrastructure.adapter.out.http;

import java.time.Duration;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;
import org.springframework.http.*;
import org.springframework.web.reactive.function.client.*;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;
import com.dalogax.similarproducts.application.error.CatalogFailure;
import com.dalogax.similarproducts.domain.ProductId;
import static org.junit.jupiter.api.Assertions.*;

class SimilarProductsClientTest {
    private WebClient responseClient(int status, String body) {
        return WebClient.builder().baseUrl("http://localhost:3001")
            .exchangeFunction(req -> Mono.just(ClientResponse.create(HttpStatusCode.valueOf(status))
                .header("Content-Type", "application/json").body(body).build())).build();
    }
    private SimilarProductsClient adapter(int status, String body) {
        return new SimilarProductsClient(responseClient(status, body), Duration.ofSeconds(1));
    }
    private void invalid(String body) {
        StepVerifier.create(adapter(200, body).findSimilarIds(new ProductId("1")))
            .expectErrorMatches(e -> e instanceof CatalogFailure f && f.kind() == CatalogFailure.Kind.INVALID_PAYLOAD)
            .verify(Duration.ofSeconds(2));
    }
    @Test void normalizesExactlyAndDeduplicatesStably() {
        StepVerifier.create(adapter(200, "[2,2.0,\"Ab C\",9223372036854775808]").findSimilarIds(new ProductId("1")))
            .assertNext(ids -> assertEquals(List.of("2", "Ab C", "9223372036854775808"), ids.stream().map(ProductId::value).toList()))
            .verifyComplete();
    }
    @Test void rejectsInvalidCandidatesAndTrailingJson() {
        invalid("[1.2]"); invalid("[true]"); invalid("[\"\"]"); invalid("{}"); invalid("[] []");
    }
    @Test void emptyArrayIsValidButAbsentBodyIsNot() {
        StepVerifier.create(adapter(200,"[]").findSimilarIds(new ProductId("1"))).expectNext(List.of()).verifyComplete();
        invalid("");
    }
    @Test void classifiesSimilarIdsNotFoundByOperation() {
        StepVerifier.create(adapter(404,"{}").findSimilarIds(new ProductId("1")))
            .expectErrorMatches(e -> e instanceof CatalogFailure f && f.kind()==CatalogFailure.Kind.NOT_FOUND && f.operation()==CatalogFailure.Operation.SIMILAR_IDS).verify(Duration.ofSeconds(2));
    }
    @Test void escapesOpaqueIdAsOnePathSegment() {
        var captured = new AtomicReference<java.net.URI>();
        var client=WebClient.builder().baseUrl("http://localhost:3001").exchangeFunction(req -> {
            captured.set(req.url()); return Mono.just(ClientResponse.create(HttpStatus.OK).header("Content-Type","application/json").body("[]").build());
        }).build();
        StepVerifier.create(new SimilarProductsClient(client,Duration.ofSeconds(1)).findSimilarIds(new ProductId("a/b ?"))).expectNext(List.of()).verifyComplete();
        assertEquals("/product/a%2Fb%20%3F/similarids", captured.get().getRawPath());
        assertNull(captured.get().getQuery());
    }
}
