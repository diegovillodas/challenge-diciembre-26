package com.dalogax.similarproducts.infrastructure.adapter.in.rest;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import com.dalogax.similarproducts.application.error.CatalogFailure;
import com.dalogax.similarproducts.infrastructure.adapter.in.rest.dto.ErrorResponse;

@RestControllerAdvice(basePackages = "com.dalogax.similarproducts.infrastructure.adapter.in.rest")
public class ApiExceptionHandler {
    private static final Logger LOG = LoggerFactory.getLogger(ApiExceptionHandler.class);

    @ExceptionHandler(CatalogFailure.class)
    public ResponseEntity<ErrorResponse> expected(CatalogFailure failure) {
        return switch (failure.kind()) {
            case NOT_FOUND -> error(404, "Product not found");
            case CAPACITY -> error(503, "Service is temporarily busy");
            case TIMEOUT -> error(504, "Product information request timed out");
            default -> error(502, "Product information is temporarily unavailable");
        };
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> unexpected(Exception failure) {
        LOG.error("Unexpected recommendation failure", failure);
        return error(500, "Unexpected service error");
    }

    private static ResponseEntity<ErrorResponse> error(int status, String message) {
        return ResponseEntity.status(status).contentType(MediaType.APPLICATION_JSON)
            .body(new ErrorResponse(message));
    }
}
