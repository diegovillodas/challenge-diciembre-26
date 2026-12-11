package com.dalogax.similarproducts.domain;

import java.math.BigDecimal;
import java.util.Objects;

/** Immutable catalog projection, not a transactional aggregate. */
public record ProductDetail(ProductId id, String name, BigDecimal price, boolean availability) {
    public ProductDetail {
        Objects.requireNonNull(id, "Product id must not be null");
        Objects.requireNonNull(name, "Product name must not be null");
        Objects.requireNonNull(price, "Product price must not be null");
        if (name.isEmpty()) {
            throw new IllegalArgumentException("Product name must not be empty");
        }
    }
}
