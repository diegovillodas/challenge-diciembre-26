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
import reactor.netty.http.server.HttpServer;
import reactor.netty.http.client.HttpClient;
import reactor.netty.resources.ConnectionProvider;
import reactor.test.StepVerifier;
import com.dalogax.similarproducts.domain.ProductId;
import com.dalogax.similarproducts.application.error.CatalogFailure;
import static org.junit.jupiter.api.Assertions.*;

class ProductDetailsCancellationTest {
    private static final String OK="{\"id\":\"ok\",\"name\":\"item\",\"price\":1,\"availability\":true}";
    @Test void cancellationDuringBodyAndPoolWaitAllowsRecovery() throws Exception {
        var reading=new CountDownLatch(1); var queuedReached=new AtomicInteger();
        var server=HttpServer.create().host("127.0.0.1").port(0).route(routes -> routes
            .get("/product/body",(req,res) -> res.header("Content-Type","application/json")
                .sendString(Flux.concat(Mono.just("{\"id\":").doOnNext(v -> reading.countDown()),Mono.<String>never())))
            .get("/product/queued",(req,res) -> {queuedReached.incrementAndGet(); return res.send();})
            .get("/product/ok",(req,res) -> res.header("Content-Type","application/json").sendString(Mono.just(OK))))
            .bindNow(Duration.ofSeconds(5));
        var pool=ConnectionProvider.builder("cancel-pool").maxConnections(1).pendingAcquireMaxCount(1)
            .pendingAcquireTimeout(Duration.ofSeconds(2)).build();
        Disposable body=null;
        try {
            var web=WebClient.builder().baseUrl("http://127.0.0.1:"+server.port())
                .clientConnector(new ReactorClientHttpConnector(HttpClient.create(pool).disableRetry(true).responseTimeout(Duration.ofSeconds(3)))).build();
            var client=new ProductDetailsClient(web,Duration.ofSeconds(4));
            body=client.findProductDetail(new ProductId("body")).subscribe(v -> {},e -> {});
            assertTrue(reading.await(5,TimeUnit.SECONDS));
            StepVerifier.create(client.findProductDetail(new ProductId("queued")))
                .expectSubscription().thenAwait(Duration.ofMillis(50)).thenCancel().verify(Duration.ofSeconds(3));
            assertEquals(0,queuedReached.get());
            body.dispose(); body=null;
            StepVerifier.create(client.findProductDetail(new ProductId("ok")))
                .assertNext(p -> assertEquals("ok",p.id().value())).expectComplete().verify(Duration.ofSeconds(5));
        } finally { if(body!=null) body.dispose(); pool.disposeLater().block(Duration.ofSeconds(5)); server.disposeNow(Duration.ofSeconds(5)); }
    }
    @Test void readTimeoutIsClassifiedAndNextRequestSucceeds() {
        var server=HttpServer.create().host("127.0.0.1").port(0).route(routes -> routes
            .get("/product/slow",(req,res) -> res.header("Content-Type","application/json")
                .sendString(Mono.delay(Duration.ofSeconds(2)).map(t -> OK)))
            .get("/product/ok",(req,res) -> res.header("Content-Type","application/json").sendString(Mono.just(OK))))
            .bindNow(Duration.ofSeconds(5));
        var pool=ConnectionProvider.builder("read-timeout").maxConnections(1).pendingAcquireMaxCount(1).build();
        try {
            var web=WebClient.builder().baseUrl("http://127.0.0.1:"+server.port())
                .clientConnector(new ReactorClientHttpConnector(HttpClient.create(pool).disableRetry(true).responseTimeout(Duration.ofMillis(100)))).build();
            var client=new ProductDetailsClient(web,Duration.ofSeconds(2));
            StepVerifier.create(client.findProductDetail(new ProductId("slow")))
                .expectErrorMatches(e -> e instanceof CatalogFailure f && f.kind()==CatalogFailure.Kind.TIMEOUT)
                .verify(Duration.ofSeconds(4));
            StepVerifier.create(client.findProductDetail(new ProductId("ok")))
                .assertNext(p -> assertEquals("ok",p.id().value())).expectComplete().verify(Duration.ofSeconds(4));
        } finally {pool.disposeLater().block(Duration.ofSeconds(5)); server.disposeNow(Duration.ofSeconds(5));}
    }
}
