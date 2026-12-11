package com.dalogax.similarproducts.application.model;

import java.util.List;
import com.dalogax.similarproducts.domain.ProductDetail;

/** Application result; HTTP adapters expose products as an array and partial as a header. */
public record RecommendationResult(List<ProductDetail> products, boolean partial) {
    public RecommendationResult {
        products = List.copyOf(products);
    }
}
