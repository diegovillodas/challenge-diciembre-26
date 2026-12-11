package com.dalogax.similarproducts.infrastructure.adapter.out.http;

import java.time.Duration;
import java.util.*;
import java.util.concurrent.TimeoutException;
import com.dalogax.similarproducts.application.error.CatalogFailure;
import com.dalogax.similarproducts.application.error.CatalogFailure.Kind;
import com.dalogax.similarproducts.application.error.CatalogFailure.Operation;
import com.dalogax.similarproducts.application.port.out.SimilarProductsPort;
import com.dalogax.similarproducts.domain.*;
import org.springframework.core.io.buffer.DataBufferLimitException;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.client.*;
import reactor.core.publisher.Mono;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.*;
import tools.jackson.databind.json.JsonMapper;

/** Anti-corruption adapter: HTTP/JSON never escape through the application ports. */
public final class SimilarProductsClient implements SimilarProductsPort {
    private final WebClient client;
    private final Duration callTimeout;
    private final InFlightRequests<ProductId, List<ProductId>> requests = new InFlightRequests<>(this::loadSimilarIds);
    private final JsonMapper mapper = JsonMapper.builder()
        .enable(DeserializationFeature.USE_BIG_DECIMAL_FOR_FLOATS)
        .enable(DeserializationFeature.USE_BIG_INTEGER_FOR_INTS)
        .enable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS).build();

    public SimilarProductsClient(WebClient client, Duration callTimeout) {
        this.client = Objects.requireNonNull(client);
        this.callTimeout = Objects.requireNonNull(callTimeout);
        if (callTimeout.isZero() || callTimeout.isNegative()) throw new IllegalArgumentException("Positive call timeout required");
    }

    @Override public Mono<List<ProductId>> findSimilarIds(ProductId id) {
        return requests.get(id);
    }

    private Mono<List<ProductId>> loadSimilarIds(ProductId id) {
        return body(id, Operation.SIMILAR_IDS).map(bytes -> parseIds(bytes))
            .timeout(callTimeout).onErrorMap(e -> classify(e, Operation.SIMILAR_IDS));
    }

    private Mono<byte[]> body(ProductId id, Operation op) {
        return Mono.defer(() -> client.get().uri(builder -> {
            var uri = builder.pathSegment("product", "{id}");
            uri.pathSegment("similarids");
            return uri.build(id.value());
        }).accept(MediaType.APPLICATION_JSON).exchangeToMono(response -> {
            int status = response.statusCode().value();
            if (status != 200) {
                var failure = new CatalogFailure(status == 404 ? Kind.NOT_FOUND : Kind.UPSTREAM, op);
                return response.releaseBody().then(Mono.error(failure));
            }
            var contentType = response.headers().contentType();
            if (contentType.isEmpty() || !MediaType.APPLICATION_JSON.isCompatibleWith(contentType.get())) {
                return response.releaseBody().then(Mono.error(new CatalogFailure(Kind.INVALID_PAYLOAD, op)));
            }
            return response.bodyToMono(byte[].class)
                .filter(bytes -> bytes.length != 0)
                .switchIfEmpty(Mono.error(new CatalogFailure(Kind.INVALID_PAYLOAD, op)));
        }));
    }

    private List<ProductId> parseIds(byte[] bytes) {
        var root = mapper.readTree(bytes);
        if (root == null || !root.isArray()) throw invalid(Operation.SIMILAR_IDS);
        var ids = new LinkedHashSet<ProductId>();
        for (int i=0; i<root.size(); i++) {
            var node = root.get(i);
            String value;
            if (node.isString()) value = node.asString();
            else if (node.isNumber()) {
                try { value = node.decimalValue().toBigIntegerExact().toString(); }
                catch (ArithmeticException ex) { throw invalid(Operation.SIMILAR_IDS); }
            } else throw invalid(Operation.SIMILAR_IDS);
            if (value.isEmpty()) throw invalid(Operation.SIMILAR_IDS);
            ids.add(new ProductId(value));
        }
        return List.copyOf(ids);
    }

    private static CatalogFailure invalid(Operation op) { return new CatalogFailure(Kind.INVALID_PAYLOAD, op); }

    private static Throwable classify(Throwable error, Operation op) {
        if (error instanceof CatalogFailure) return error;
        for (Throwable cause=error; cause!=null; cause=cause.getCause()) {
            String type = cause.getClass().getSimpleName();
            if (type.equals("PoolAcquirePendingLimitException") || type.equals("PoolAcquireTimeoutException"))
                return new CatalogFailure(Kind.CAPACITY, op, error);
            if (cause instanceof TimeoutException || type.equals("ReadTimeoutException") || type.equals("ConnectTimeoutException"))
                return new CatalogFailure(Kind.TIMEOUT, op, error);
        }
        if (error instanceof JacksonException || error instanceof DataBufferLimitException)
            return new CatalogFailure(Kind.INVALID_PAYLOAD, op, error);
        if (error instanceof WebClientRequestException) return new CatalogFailure(Kind.TRANSPORT, op, error);
        return error; // Programming failures must not be disguised as expected degradation.
    }
}
