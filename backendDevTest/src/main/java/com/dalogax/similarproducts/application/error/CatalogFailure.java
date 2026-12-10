package com.dalogax.similarproducts.application.error;

/** Expected catalog/infrastructure failures; HTTP translation belongs to the inbound adapter. */
public final class CatalogFailure extends RuntimeException {
    public enum Kind { NOT_FOUND, UPSTREAM, INVALID_PAYLOAD, TRANSPORT, CAPACITY, TIMEOUT }
    public enum Operation { SIMILAR_IDS, PRODUCT_DETAIL, RECOMMENDATIONS }

    private final Kind kind;
    private final Operation operation;

    public CatalogFailure(Kind kind, Operation operation) {
        super(kind.name() + " during " + operation.name());
        this.kind = java.util.Objects.requireNonNull(kind);
        this.operation = java.util.Objects.requireNonNull(operation);
    }

    public CatalogFailure(Kind kind, Operation operation, Throwable cause) {
        super(kind.name() + " during " + operation.name(), cause);
        this.kind = java.util.Objects.requireNonNull(kind);
        this.operation = java.util.Objects.requireNonNull(operation);
    }

    public Kind kind() { return kind; }
    public Operation operation() { return operation; }
}
