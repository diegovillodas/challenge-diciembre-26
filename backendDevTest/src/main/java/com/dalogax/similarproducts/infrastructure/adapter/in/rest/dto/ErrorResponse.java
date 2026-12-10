package com.dalogax.similarproducts.infrastructure.adapter.in.rest.dto;

/** Public error body. Never contains upstream messages, identifiers or stack traces. */
public record ErrorResponse(String message) {
}
