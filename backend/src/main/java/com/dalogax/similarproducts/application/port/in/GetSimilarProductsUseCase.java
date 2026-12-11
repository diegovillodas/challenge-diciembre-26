package com.dalogax.similarproducts.application.port.in;

import com.dalogax.similarproducts.application.model.RecommendationResult;
import com.dalogax.similarproducts.domain.ProductId;
import reactor.core.publisher.Mono;

/** Input port for useful recommendations in similarity order, with explicit partiality. */
public interface GetSimilarProductsUseCase {
    Mono<RecommendationResult> execute(ProductId productId);
}
