package com.dalogax.similarproducts.infrastructure.adapter.out.http;

import java.time.Duration;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.springframework.http.*;
import org.springframework.web.reactive.function.client.*;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;
import com.dalogax.similarproducts.application.error.CatalogFailure;
import com.dalogax.similarproducts.domain.ProductId;
import static org.junit.jupiter.api.Assertions.*;

class ProductDetailsClientTest {
    private WebClient responseClient(int status, String body) {
        return WebClient.builder().baseUrl("http://localhost:3001")
            .exchangeFunction(req -> Mono.just(ClientResponse.create(HttpStatusCode.valueOf(status))
                .header("Content-Type", "application/json").body(body).build())).build();
    }
    private ProductDetailsClient detailsAdapter(int status, String body) {
        return new ProductDetailsClient(responseClient(status, body), Duration.ofSeconds(1));
    }
    @Test void validatesDetailTypesAndIdentityWithoutCoercion() {
        String good="{\"id\":\"x\",\"name\":\" \",\"price\":-1.2300,\"availability\":false}";
        StepVerifier.create(detailsAdapter(200,good).findProductDetail(new ProductId("x")))
            .assertNext(p -> { assertEquals(new BigDecimal("-1.2300"),p.price()); assertFalse(p.availability()); }).verifyComplete();
        StepVerifier.create(detailsAdapter(200,good).findProductDetail(new ProductId("y")))
            .expectErrorMatches(e -> e instanceof CatalogFailure f && f.kind()==CatalogFailure.Kind.INVALID_PAYLOAD).verify(Duration.ofSeconds(2));
        StepVerifier.create(detailsAdapter(200,good.replace(":false",":\"false\"")).findProductDetail(new ProductId("x")))
            .expectError(CatalogFailure.class).verify(Duration.ofSeconds(2));
    }
    @Test void classifiesServerFailure() {
        StepVerifier.create(detailsAdapter(500,"").findProductDetail(new ProductId("6")))
            .expectErrorMatches(e -> e instanceof CatalogFailure f && f.kind()==CatalogFailure.Kind.UPSTREAM).verify(Duration.ofSeconds(2));
    }
}
