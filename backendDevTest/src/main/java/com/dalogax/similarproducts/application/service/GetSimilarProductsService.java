package com.dalogax.similarproducts.application.service;

import java.time.Duration;
import java.util.*;
import java.util.concurrent.TimeoutException;
import java.util.function.LongSupplier;
import com.dalogax.similarproducts.application.error.CatalogFailure.Kind;
import com.dalogax.similarproducts.application.error.CatalogFailure.Operation;
import com.dalogax.similarproducts.application.port.in.GetSimilarProductsUseCase;
import com.dalogax.similarproducts.application.port.out.SimilarProductsPort;
import com.dalogax.similarproducts.application.port.out.ProductDetailsPort;
import com.dalogax.similarproducts.application.error.CatalogFailure;
import com.dalogax.similarproducts.application.model.RecommendationResult;
import com.dalogax.similarproducts.domain.*;
import reactor.core.publisher.*;

/** Per-subscription orchestration. No framework adapters or HTTP concerns in the use case. */
public final class GetSimilarProductsService implements GetSimilarProductsUseCase {
    private final SimilarProductsPort ids;
    private final ProductDetailsPort details;
    private final int concurrency;
    private final long budgetNanos;
    private final LongSupplier clock;

    public GetSimilarProductsService(SimilarProductsPort ids, ProductDetailsPort details, int concurrency, Duration budget) {
        this(ids, details, concurrency, budget, System::nanoTime);
    }
    public GetSimilarProductsService(SimilarProductsPort ids, ProductDetailsPort details, int concurrency, Duration budget, LongSupplier clock) {
        this.ids=Objects.requireNonNull(ids); this.details=Objects.requireNonNull(details); this.clock=Objects.requireNonNull(clock);
        if(concurrency<=0 || budget.isNegative() || budget.isZero()) throw new IllegalArgumentException("Positive concurrency and budget required");
        this.concurrency=concurrency; this.budgetNanos=budget.toNanos();
    }

    @Override public Mono<RecommendationResult> execute(ProductId origin) {
        return Mono.defer(() -> {
            long started=clock.getAsLong();
            return findIds(origin, started).flatMap(candidates -> resolve(candidates, started));
        });
    }

    private long remaining(long started) { return Math.max(0, budgetNanos - (clock.getAsLong()-started)); }
    private static CatalogFailure failure(Kind kind) { return new CatalogFailure(kind, Operation.RECOMMENDATIONS); }

    private Mono<List<ProductId>> findIds(ProductId origin, long started) {
        return Mono.defer(() -> ids.findSimilarIds(origin))
            .switchIfEmpty(Mono.error(failure(Kind.INVALID_PAYLOAD)))
            .onErrorResume(e -> e instanceof CatalogFailure f && f.kind()==Kind.NOT_FOUND, e ->
                Mono.defer(() -> details.findProductDetail(origin))
                    .switchIfEmpty(Mono.error(failure(Kind.INVALID_PAYLOAD)))
                    .flatMap(detail -> {
                        if (!origin.equals(detail.id())) {
                            return Mono.<List<ProductId>>error(failure(Kind.INVALID_PAYLOAD));
                        }
                        return Mono.<List<ProductId>>error(failure(Kind.UPSTREAM));
                    })
                    .onErrorMap(cause -> cause instanceof CatalogFailure f && f.kind()==Kind.NOT_FOUND ? failure(Kind.NOT_FOUND) : cause))
            .timeout(Duration.ofNanos(Math.max(1, remaining(started))))
            .onErrorMap(TimeoutException.class, e -> failure(Kind.TIMEOUT));
    }

    private Mono<RecommendationResult> resolve(List<ProductId> input, long started) {
        return Mono.defer(() -> {
            var candidates=List.copyOf(new LinkedHashSet<>(input));
            if(remaining(started)==0) return Mono.error(failure(Kind.TIMEOUT));
            if(candidates.isEmpty()) return Mono.just(new RecommendationResult(List.of(),false));
            var state=new Resolution(candidates.size());
            long left=remaining(started);
            if(left==0) return Mono.error(failure(Kind.TIMEOUT));
            return Flux.range(0,candidates.size())
                .flatMap(index -> Mono.defer(() -> {
                    long available=remaining(started);
                    if(available==0) return Mono.error(failure(Kind.TIMEOUT));
                    return details.findProductDetail(candidates.get(index))
                        .timeout(Duration.ofNanos(available))
                        .onErrorMap(TimeoutException.class, e -> failure(Kind.TIMEOUT));
                })
                    .switchIfEmpty(Mono.error(failure(Kind.INVALID_PAYLOAD)))
                    .map(detail -> {
                        if(!candidates.get(index).equals(detail.id())) throw failure(Kind.INVALID_PAYLOAD);
                        return new Outcome(index,detail,null);
                    })
                    .onErrorResume(CatalogFailure.class, e -> Mono.just(new Outcome(index,null,e.kind()))), concurrency,1)
                .scan(state, (current,outcome) -> {
                    if(remaining(started)>0) current.accept(outcome);
                    return current;
                })
                .takeUntilOther(Mono.delay(Duration.ofNanos(left)))
                .last(state)
                .flatMap(current -> current.finish());
        });
    }

    private record Outcome(int index, ProductDetail product, Kind failure) {}
    private static final class Resolution {
        private final ProductDetail[] products;
        private int completed;
        private int missing;
        private Kind worst;
        Resolution(int count) { products=new ProductDetail[count]; }
        void accept(Outcome outcome) {
            completed++;
            if(outcome.product()!=null) products[outcome.index()]=outcome.product();
            else if(outcome.failure()==Kind.NOT_FOUND) missing++;
            else if(worst==null || rank(outcome.failure())>rank(worst)) worst=outcome.failure();
        }
        Mono<RecommendationResult> finish() {
            var valid=Arrays.stream(products).filter(Objects::nonNull).toList();
            if(!valid.isEmpty()) return Mono.just(new RecommendationResult(valid,valid.size()!=products.length));
            if(completed==products.length && missing==products.length) return Mono.just(new RecommendationResult(List.of(),true));
            if(completed<products.length) worst=Kind.TIMEOUT;
            return Mono.error(GetSimilarProductsService.failure(worst==null ? Kind.UPSTREAM : worst));
        }
        private static int rank(Kind kind) { return switch(kind) { case TIMEOUT -> 3; case CAPACITY -> 2; default -> 1; }; }
    }
}
