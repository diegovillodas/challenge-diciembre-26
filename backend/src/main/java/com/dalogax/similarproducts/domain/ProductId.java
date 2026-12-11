package com.dalogax.similarproducts.domain;

import java.util.Objects;

/** Opaque catalog identity. Never trims, normalizes case or requires digits. */
public record ProductId(String value) {
    public ProductId {
        Objects.requireNonNull(value, "Product id must not be null");
        if (value.isEmpty()) {
            throw new IllegalArgumentException("Product id must not be empty");
        }
    }
}
