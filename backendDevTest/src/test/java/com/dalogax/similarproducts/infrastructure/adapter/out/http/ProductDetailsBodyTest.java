package com.dalogax.similarproducts.infrastructure.adapter.out.http;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.buffer.DefaultDataBufferFactory;
import org.springframework.http.HttpStatus;
import org.springframework.web.reactive.function.client.*;
import reactor.core.publisher.*;
import reactor.test.StepVerifier;
import com.dalogax.similarproducts.application.error.CatalogFailure;
import com.dalogax.similarproducts.domain.ProductId;
import static org.junit.jupiter.api.Assertions.*;

class ProductDetailsBodyTest {
    private static final String JSON="{\"id\":\"x\",\"name\":\"item\",\"price\":1,\"availability\":true}";
    private ProductDetailsClient client(String body,int max) {
        var buffers=new DefaultDataBufferFactory();
        byte[] bytes=body.getBytes(StandardCharsets.UTF_8);
        var strategies=ExchangeStrategies.builder().codecs(c -> c.defaultCodecs().maxInMemorySize(max)).build();
        var web=WebClient.builder().exchangeStrategies(strategies)
            .exchangeFunction(request -> Mono.just(ClientResponse.create(HttpStatus.OK,strategies)
                .header("Content-Type","application/json")
                .body(Flux.range(0,bytes.length).map(i -> buffers.wrap(new byte[]{bytes[i]}))).build())).build();
        return new ProductDetailsClient(web,Duration.ofSeconds(1));
    }
    @Test void readsFragmentedJsonWithoutLosingFields() {
        StepVerifier.create(client(JSON,256).findProductDetail(new ProductId("x")))
            .assertNext(p -> {assertEquals("item",p.name()); assertTrue(p.availability());})
            .expectComplete().verify(Duration.ofSeconds(2));
    }
    @Test void oversizedBodyIsInvalidPayloadNotInternalError() {
        StepVerifier.create(client(JSON,16).findProductDetail(new ProductId("x")))
            .expectErrorMatches(e -> e instanceof CatalogFailure f && f.kind()==CatalogFailure.Kind.INVALID_PAYLOAD)
            .verify(Duration.ofSeconds(2));
    }
    @Test void callTimeoutCancelsPendingExchange() {
        var canceled=new AtomicInteger();
        var web=WebClient.builder().exchangeFunction(request -> Mono.<ClientResponse>never().doOnCancel(canceled::incrementAndGet)).build();
        StepVerifier.withVirtualTime(() -> new ProductDetailsClient(web,Duration.ofMillis(50)).findProductDetail(new ProductId("x")))
            .thenAwait(Duration.ofMillis(51))
            .expectErrorMatches(e -> e instanceof CatalogFailure f && f.kind()==CatalogFailure.Kind.TIMEOUT)
            .verify(Duration.ofSeconds(2));
        assertEquals(1,canceled.get());
    }
}
