package com.dalogax.similarproducts.application.port.out;

import com.dalogax.similarproducts.domain.ProductDetail;
import com.dalogax.similarproducts.domain.ProductId;
import reactor.core.publisher.Mono;

/** Emits one validated matching detail, or an explicit failure; never an empty success. */
public interface ProductDetailsPort {
    Mono<ProductDetail> findProductDetail(ProductId productId);
}
