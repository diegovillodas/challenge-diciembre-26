package com.dalogax.similarproducts.infrastructure.adapter.in.rest;

import java.util.List;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;
import com.dalogax.similarproducts.application.port.in.GetSimilarProductsUseCase;
import com.dalogax.similarproducts.domain.ProductId;
import com.dalogax.similarproducts.infrastructure.adapter.in.rest.dto.ProductResponse;

@RestController
public class SimilarProductsController {
    private final GetSimilarProductsUseCase recommendations;

    public SimilarProductsController(GetSimilarProductsUseCase recommendations) {
        this.recommendations = recommendations;
    }

    @GetMapping(value = "/product/{productId}/similar", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<List<ProductResponse>>> similar(@PathVariable String productId) {
        return recommendations.execute(new ProductId(productId)).map(result ->
            ResponseEntity.ok().contentType(MediaType.APPLICATION_JSON)
                .header("X-Recommendations-Partial", Boolean.toString(result.partial()))
                .body(result.products().stream().map(ProductResponse::from).toList()));
    }
}
