package com.dalogax.similarproducts;

import java.time.Duration;
import java.util.List;
import org.junit.jupiter.api.*;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.server.reactive.context.ReactiveWebServerApplicationContext;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Mono;
import reactor.netty.DisposableServer;
import reactor.netty.http.server.HttpServer;
import tools.jackson.databind.json.JsonMapper;
import static org.junit.jupiter.api.Assertions.*;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class FullHttpIntegrationTest {
    private DisposableServer upstream;
    private ReactiveWebServerApplicationContext application;
    private WebTestClient client;
    @BeforeAll void start() {
        upstream=HttpServer.create().host("127.0.0.1").port(0).route(routes -> routes
            .get("/product/{id}/similarids",(req,res) -> {
                String id=req.param("id");
                if(id.equals("missing")) return res.status(404).send();
                String body=switch(id) {
                    case "partial" -> "[1,2,5]";
                    case "error" -> "[1,2,6]";
                    case "slow" -> "[100,1,2]";
                    case "empty" -> "[]";
                    default -> "[1,2,3]";
                };
                return res.header("Content-Type","application/json").sendString(Mono.just(body));
            })
            .get("/product/{id}",(req,res) -> {
                String id=req.param("id");
                if(id.equals("5") || id.equals("missing")) return res.status(404).send();
                if(id.equals("6")) return res.status(500).send();
                String body="{\"id\":\""+id+"\",\"name\":\"item\",\"price\":19.99,\"availability\":false}";
                Mono<String> output=id.equals("100")?Mono.delay(Duration.ofSeconds(2)).map(t -> body):Mono.just(body);
                return res.header("Content-Type","application/json").sendString(output);
            })).bindNow(Duration.ofSeconds(5));
        try {
            application=(ReactiveWebServerApplicationContext)new SpringApplicationBuilder(SimilarProductsApplication.class)
                .run("--server.port=0","--catalog.base-url=http://127.0.0.1:"+upstream.port(),
                    "--recommendations.total-timeout-ms=400","--catalog.call-timeout-ms=1000",
                    "--catalog.read-timeout-ms=1000","--spring.main.banner-mode=off");
            client=WebTestClient.bindToServer().baseUrl("http://127.0.0.1:"+application.getWebServer().getPort()).responseTimeout(Duration.ofSeconds(5)).build();
        } catch(RuntimeException ex) { upstream.disposeNow(); throw ex; }
    }
    @AfterAll void stop() { if(application!=null) application.close(); if(upstream!=null) upstream.disposeNow(Duration.ofSeconds(5)); }
    private List<String> ids(String origin,boolean partial) {
        var bytes=client.get().uri("/product/"+origin+"/similar").exchange().expectStatus().isOk()
            .expectHeader().valueEquals("X-Recommendations-Partial",Boolean.toString(partial)).expectBody().returnResult().getResponseBody();
        var root=JsonMapper.builder().build().readTree(bytes); assertTrue(root.isArray());
        return java.util.stream.IntStream.range(0,root.size()).mapToObj(i -> root.get(i).get("id").asString()).toList();
    }
    @Test void fullSuccessAndEmptyList() { assertEquals(List.of("1","2","3"),ids("normal",false)); assertEquals(List.of(),ids("empty",false)); }
    @Test void candidateNotFoundAndServerErrorPreserveUsefulProducts() { assertEquals(List.of("1","2"),ids("partial",true)); assertEquals(List.of("1","2"),ids("error",true)); }
    @Test void deadlinePreservesProductsBehindSlowCandidate() { assertEquals(List.of("1","2"),ids("slow",true)); }
    @Test void missingOriginIsConfirmedExceptionally() { client.get().uri("/product/missing/similar").exchange().expectStatus().isNotFound().expectBody().json("{\"message\":\"Product not found\"}"); }
}
