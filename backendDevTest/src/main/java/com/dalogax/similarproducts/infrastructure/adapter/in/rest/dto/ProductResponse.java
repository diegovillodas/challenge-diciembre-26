package com.dalogax.similarproducts.infrastructure.adapter.in.rest.dto;

import java.math.BigDecimal;
import com.dalogax.similarproducts.domain.ProductDetail;

/** Public product representation; application results are not exposed as HTTP envelopes. */
public record ProductResponse(String id, String name, BigDecimal price, boolean availability) {
    public static ProductResponse from(ProductDetail product) {
        return new ProductResponse(product.id().value(), product.name(), product.price(), product.availability());
    }
}
