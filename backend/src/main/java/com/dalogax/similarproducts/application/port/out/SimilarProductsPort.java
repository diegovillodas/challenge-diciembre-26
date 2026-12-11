package com.dalogax.similarproducts.application.port.out;

import java.util.List;
import com.dalogax.similarproducts.domain.ProductId;
import reactor.core.publisher.Mono;

/** Supplies validated candidate identities in similarity order, not product details. */
public interface SimilarProductsPort {
    Mono<List<ProductId>> findSimilarIds(ProductId productId);
}
