package com.dalogax.similarproducts.application;

import java.util.Objects;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import com.dalogax.similarproducts.domain.ProductId;
import com.dalogax.similarproducts.application.port.in.GetSimilarProductsUseCase;
import com.dalogax.similarproducts.application.model.RecommendationResult;
import com.dalogax.similarproducts.application.error.CatalogFailure;
import reactor.core.publisher.Mono;

/** Instance-wide non-blocking admission. Capacity is acquired only when subscribed. */
public final class AdmissionLimitedRecommendations implements GetSimilarProductsUseCase {
    private final GetSimilarProductsUseCase delegate;
    private final int limit;
    private final AtomicInteger active=new AtomicInteger();

    public AdmissionLimitedRecommendations(GetSimilarProductsUseCase delegate,int limit) {
        this.delegate=Objects.requireNonNull(delegate);
        if(limit<=0) throw new IllegalArgumentException("Positive admission limit required");
        this.limit=limit;
    }
    @Override public Mono<RecommendationResult> execute(ProductId id) {
        return Mono.using(this::acquire, permit -> Mono.defer(() -> delegate.execute(id)), Permit::close, true);
    }
    public int activeRequests() { return active.get(); }
    private Permit acquire() {
        for(;;) {
            int count=active.get();
            if(count>=limit) throw new CatalogFailure(CatalogFailure.Kind.CAPACITY,CatalogFailure.Operation.RECOMMENDATIONS);
            if(active.compareAndSet(count,count+1)) return new Permit();
        }
    }
    private final class Permit {
        private final AtomicBoolean released=new AtomicBoolean();
        void close() { if(released.compareAndSet(false,true)) active.decrementAndGet(); }
    }
}
