package com.dalogax.similarproducts.infrastructure.config;

import java.net.URI;
import java.time.Duration;
import io.netty.channel.ChannelOption;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.netty.http.HttpProtocol;
import reactor.netty.http.client.HttpClient;
import reactor.netty.resources.ConnectionProvider;
import com.dalogax.similarproducts.infrastructure.adapter.out.http.SimilarProductsClient;
import com.dalogax.similarproducts.infrastructure.adapter.out.http.ProductDetailsClient;

@Configuration(proxyBeanMethods = false)
public class CatalogClientConfiguration {
    static int positive(Environment env, String key, int fallback) {
        int value = env.getProperty(key, Integer.class, fallback);
        if (value <= 0) throw new IllegalArgumentException(key + " must be positive");
        return value;
    }
    static Duration duration(Environment env, String key, long fallback) {
        long value = env.getProperty(key, Long.class, fallback);
        if (value <= 0) throw new IllegalArgumentException(key + " must be positive");
        return Duration.ofMillis(value);
    }

    @Bean(destroyMethod = "dispose")
    ConnectionProvider catalogConnectionProvider(Environment env) {
        return ConnectionProvider.builder("catalog")
            .maxConnections(positive(env, "catalog.pool.max-connections", 128))
            .pendingAcquireMaxCount(positive(env, "catalog.pool.max-pending", 128))
            .pendingAcquireTimeout(duration(env, "catalog.pool.acquire-timeout-ms", 75))
            .maxIdleTime(duration(env, "catalog.pool.max-idle-ms", 30000))
            .maxLifeTime(duration(env, "catalog.pool.max-life-ms", 300000)).build();
    }

    @Bean
    WebClient catalogWebClient(ConnectionProvider pool, Environment env) {
        String base = env.getProperty("catalog.base-url", "http://localhost:3001");
        URI uri = URI.create(base);
        if (uri.getHost() == null || (!"http".equals(uri.getScheme()) && !"https".equals(uri.getScheme()))
            || uri.getUserInfo() != null || uri.getQuery() != null || uri.getFragment() != null)
            throw new IllegalArgumentException("Catalog URL must be an HTTP(S) origin without credentials/query/fragment");
        var transport = HttpClient.create(pool).protocol(HttpProtocol.HTTP11).disableRetry(true)
            .option(ChannelOption.CONNECT_TIMEOUT_MILLIS, positive(env, "catalog.connect-timeout-ms", 200))
            .responseTimeout(duration(env, "catalog.read-timeout-ms", 600));
        var client = WebClient.builder().baseUrl(base)
            .clientConnector(new ReactorClientHttpConnector(transport))
            .codecs(codecs -> codecs.defaultCodecs().maxInMemorySize(positive(env, "catalog.max-body-bytes", 262144))).build();
        return client;
    }

    @Bean
    SimilarProductsClient similarProductsClient(WebClient catalogWebClient, Environment env) {
        return new SimilarProductsClient(catalogWebClient, duration(env, "catalog.call-timeout-ms", 650));
    }

    @Bean
    ProductDetailsClient productDetailsClient(WebClient catalogWebClient, Environment env) {
        return new ProductDetailsClient(catalogWebClient, duration(env, "catalog.call-timeout-ms", 650));
    }
}
