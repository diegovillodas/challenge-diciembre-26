package com.dalogax.similarproducts.infrastructure.adapter.out.http;

import java.time.Duration;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.Disposable;
import reactor.core.publisher.*;
import reactor.netty.DisposableServer;
import reactor.netty.http.client.HttpClient;
import reactor.netty.http.server.HttpServer;
import reactor.netty.resources.ConnectionProvider;
import reactor.test.StepVerifier;
import com.dalogax.similarproducts.application.error.CatalogFailure;
import com.dalogax.similarproducts.domain.ProductId;
import com.dalogax.similarproducts.infrastructure.adapter.out.http.ProductDetailsClient;
import static org.junit.jupiter.api.Assertions.*;

class ProductDetailsClientPoolIntegrationTest {
    @Test void finiteQueueRejectsAndTimesOutWithoutLeakingCapacityAfterCancellation() throws Exception {
        var entered=new CountDownLatch(1);
        var heldCalls=new AtomicInteger();
        DisposableServer server=HttpServer.create().host("127.0.0.1").port(0).route(routes -> routes
            .get("/product/held",(req,res) -> {
                heldCalls.incrementAndGet(); entered.countDown();
                return res.header("Content-Type","application/json").sendString(Mono.<String>never());
            })
            .get("/product/ok",(req,res) -> res.header("Content-Type","application/json")
                .sendString(Mono.just("{\"id\":\"ok\",\"name\":\"item\",\"price\":1,\"availability\":true}"))))
            .bindNow(Duration.ofSeconds(5));
        ConnectionProvider pool=ConnectionProvider.builder("pool-test").maxConnections(1).pendingAcquireMaxCount(1)
            .pendingAcquireTimeout(Duration.ofMillis(100)).build();
        Disposable held=null;
        try {
            var transport=HttpClient.create(pool).disableRetry(true).responseTimeout(Duration.ofSeconds(5));
            var adapter=new ProductDetailsClient(WebClient.builder().baseUrl("http://127.0.0.1:"+server.port())
                .clientConnector(new ReactorClientHttpConnector(transport)).build(),Duration.ofSeconds(5));
            held=adapter.findProductDetail(new ProductId("held")).subscribe(p -> fail("Unexpected held response"),e -> {});
            assertTrue(entered.await(5,TimeUnit.SECONDS),"First connection did not reach server");
            StepVerifier.create(Flux.range(0,3).flatMap(i -> adapter.findProductDetail(new ProductId("ok"))
                .map(p -> CatalogFailure.Kind.UPSTREAM)
                .onErrorResume(CatalogFailure.class,e -> Mono.just(e.kind())),3).collectList())
                .assertNext(kinds -> {
                    assertEquals(3,kinds.size());
                    assertTrue(kinds.stream().allMatch(k -> k==CatalogFailure.Kind.CAPACITY),"Pool errors must be local capacity failures");
                    assertEquals(1,heldCalls.get(),"Pending requests unexpectedly reached held server");
                }).expectComplete().verify(Duration.ofSeconds(5));
            held.dispose();
            held=null;
            StepVerifier.create(adapter.findProductDetail(new ProductId("ok")))
                .assertNext(p -> assertEquals("ok",p.id().value())).expectComplete().verify(Duration.ofSeconds(5));
        } finally {
            if(held!=null) held.dispose();
            pool.disposeLater().block(Duration.ofSeconds(5));
            server.disposeNow(Duration.ofSeconds(5));
        }
    }
}
