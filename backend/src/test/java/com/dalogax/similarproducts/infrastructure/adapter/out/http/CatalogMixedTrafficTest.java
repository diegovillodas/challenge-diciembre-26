package com.dalogax.similarproducts.infrastructure.adapter.out.http;

import java.net.SocketAddress;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.BooleanSupplier;
import org.junit.jupiter.api.Test;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.*;
import reactor.netty.http.server.HttpServer;
import reactor.netty.http.client.HttpClient;
import reactor.netty.resources.*;
import reactor.test.StepVerifier;
import com.dalogax.similarproducts.application.error.CatalogFailure;
import com.dalogax.similarproducts.domain.ProductId;
import static org.junit.jupiter.api.Assertions.*;

class CatalogMixedTrafficTest {
    @Test void bothClientsShareBoundedPoolAndQueueAndRecoverAfterOverload() throws Exception {
        var metrics=new AtomicReference<ConnectionPoolMetrics>();
        var gate=Sinks.<Boolean>one();
        var entered=new CountDownLatch(2);
        var server=HttpServer.create().host("127.0.0.1").port(0).route(routes -> routes
            .get("/product/{id}",(req,res) -> {
                entered.countDown();
                return res.header("Content-Type","application/json").sendString(gate.asMono().map(v ->
                    "{\"id\":\"" + req.param("id") + "\",\"name\":\"item\",\"price\":1,\"availability\":true}"));
            })
            .get("/product/{id}/similarids",(req,res) -> res.header("Content-Type","application/json").sendString(Mono.just("[]"))))
            .bindNow(Duration.ofSeconds(5));
        var registrar=new ConnectionProvider.MeterRegistrar() {
            public void registerMetrics(String name,String id,SocketAddress address,ConnectionPoolMetrics value) {metrics.set(value);}
        };
        var pool=ConnectionProvider.builder("mixed-test").maxConnections(2).pendingAcquireMaxCount(2)
            .pendingAcquireTimeout(Duration.ofSeconds(5)).metrics(true,() -> registrar).build();
        var futures=new ArrayList<CompletableFuture<?>>();
        try {
            var transport=HttpClient.create(pool).disableRetry(true).responseTimeout(Duration.ofSeconds(8));
            var web=WebClient.builder().baseUrl("http://127.0.0.1:"+server.port())
                .clientConnector(new ReactorClientHttpConnector(transport)).build();
            var details=new ProductDetailsClient(web,Duration.ofSeconds(10));
            var similar=new SimilarProductsClient(web,Duration.ofSeconds(10));
            for(int i=0;i<2;i++) futures.add(details.findProductDetail(new ProductId("held" + i)).toFuture());
            assertTrue(entered.await(5,TimeUnit.SECONDS),"Held requests did not reach server");
            await(() -> metrics.get()!=null && metrics.get().acquiredSize()==2);
            for(int i=0;i<2;i++) futures.add(similar.findSimilarIds(new ProductId("queued" + i)).toFuture());
            await(() -> metrics.get().pendingAcquireSize()==2);
            assertEquals(2,metrics.get().acquiredSize());
            assertEquals(2,metrics.get().allocatedSize());
            assertEquals(2,metrics.get().pendingAcquireSize());
            assertEquals(2,metrics.get().maxAllocatedSize());
            assertEquals(2,metrics.get().maxPendingAcquireSize());
            for(int i=0;i<2;i++) StepVerifier.create(similar.findSimilarIds(new ProductId("rejected" + i)))
                .expectErrorMatches(e -> e instanceof CatalogFailure f && f.kind()==CatalogFailure.Kind.CAPACITY)
                .verify(Duration.ofSeconds(3));
            System.out.println("MEASURE mixed pool: acquired=2 allocated=2 pending=2; overflow rejected=2");
            assertEquals(Sinks.EmitResult.OK,gate.tryEmitValue(true));
            for(var future:futures) assertNotNull(future.get(5,TimeUnit.SECONDS));
            await(() -> metrics.get().acquiredSize()==0 && metrics.get().pendingAcquireSize()==0);
            StepVerifier.create(similar.findSimilarIds(new ProductId("1"))).expectNext(List.of()).verifyComplete();
            await(() -> metrics.get().acquiredSize()==0 && metrics.get().pendingAcquireSize()==0);
            assertTrue(metrics.get().allocatedSize()<=2);
            System.out.println("MEASURE mixed pool recovery: acquired=0 pending=0; subsequent request succeeded");
        } finally {
            gate.tryEmitValue(true); futures.forEach(f -> f.cancel(true));
            pool.disposeLater().block(Duration.ofSeconds(5)); server.disposeNow(Duration.ofSeconds(5));
        }
    }
    private static void await(BooleanSupplier condition) throws InterruptedException {
        long deadline=System.nanoTime()+TimeUnit.SECONDS.toNanos(5);
        while(!condition.getAsBoolean()) {
            if(System.nanoTime()>=deadline) fail("Pool metric condition timed out");
            Thread.sleep(5);
        }
    }
}
