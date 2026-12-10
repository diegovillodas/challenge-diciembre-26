package com.dalogax.similarproducts.infrastructure.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import com.dalogax.similarproducts.application.AdmissionLimitedRecommendations;
import com.dalogax.similarproducts.application.port.in.GetSimilarProductsUseCase;
import com.dalogax.similarproducts.application.port.out.SimilarProductsPort;
import com.dalogax.similarproducts.application.port.out.ProductDetailsPort;
import com.dalogax.similarproducts.application.service.GetSimilarProductsService;

@Configuration(proxyBeanMethods = false)
public class RecommendationConfiguration {
    @Bean
    GetSimilarProductsUseCase getSimilarProducts(SimilarProductsPort ids, ProductDetailsPort details, Environment env) {
        var service=new GetSimilarProductsService(ids,details,
            CatalogClientConfiguration.positive(env,"recommendations.concurrency",3),
            CatalogClientConfiguration.duration(env,"recommendations.total-timeout-ms",800));
        return new AdmissionLimitedRecommendations(service,
            CatalogClientConfiguration.positive(env,"recommendations.max-active",256));
    }
}
