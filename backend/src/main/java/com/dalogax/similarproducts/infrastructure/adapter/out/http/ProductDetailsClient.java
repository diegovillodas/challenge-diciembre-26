package com.dalogax.similarproducts.infrastructure.adapter.out.http;

import java.time.Duration;
import java.util.*;
import java.util.concurrent.TimeoutException;
import com.dalogax.similarproducts.application.error.CatalogFailure;
import com.dalogax.similarproducts.application.error.CatalogFailure.Kind;
import com.dalogax.similarproducts.application.error.CatalogFailure.Operation;
import com.dalogax.similarproducts.application.port.out.ProductDetailsPort;
import com.dalogax.similarproducts.domain.*;
import org.springframework.core.io.buffer.DataBufferLimitException;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.client.*;
import reactor.core.publisher.Mono;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.*;
import tools.jackson.databind.json.JsonMapper;

/** Anti-corruption adapter: HTTP/JSON never escape through the application ports. */
public final class ProductDetailsClient implements ProductDetailsPort {
    private final WebClient client;
    private final Duration callTimeout;
    private final InFlightRequests<ProductId, ProductDetail> requests = new InFlightRequests<>(this::loadDetail);
    private final JsonMapper mapper = JsonMapper.builder()
        .enable(DeserializationFeature.USE_BIG_DECIMAL_FOR_FLOATS)
        .enable(DeserializationFeature.USE_BIG_INTEGER_FOR_INTS)
        .enable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS).build();

    public ProductDetailsClient(WebClient client, Duration callTimeout) {
        this.client = Objects.requireNonNull(client);
        this.callTimeout = Objects.requireNonNull(callTimeout);
        if (callTimeout.isZero() || callTimeout.isNegative()) throw new IllegalArgumentException("Positive call timeout required");
    }

    @Override public Mono<ProductDetail> findProductDetail(ProductId id) {
        return requests.get(id);
    }

    private Mono<ProductDetail> loadDetail(ProductId id) {
        return body(id, Operation.PRODUCT_DETAIL).map(bytes -> parseDetail(bytes, id))
            .timeout(callTimeout).onErrorMap(e -> classify(e, Operation.PRODUCT_DETAIL));
    }

    private Mono<byte[]> body(ProductId id, Operation op) {
        return Mono.defer(() -> client.get().uri(builder -> {
            var uri = builder.pathSegment("product", "{id}");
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

    private ProductDetail parseDetail(byte[] bytes, ProductId expected) {
        var root = mapper.readTree(bytes);
        if (root == null || !root.isObject()) throw invalid(Operation.PRODUCT_DETAIL);
        var id = root.get("id"); var name = root.get("name");
        var price = root.get("price"); var available = root.get("availability");
        if (id == null || !id.isString() || !expected.value().equals(id.asString())
            || name == null || !name.isString() || name.asString().isEmpty()
            || price == null || !price.isNumber() || available == null || !available.isBoolean())
            throw invalid(Operation.PRODUCT_DETAIL);
        return new ProductDetail(expected, name.asString(), price.decimalValue(), available.booleanValue());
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
