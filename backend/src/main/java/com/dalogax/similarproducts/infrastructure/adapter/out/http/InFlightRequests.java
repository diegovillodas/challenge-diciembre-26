package com.dalogax.similarproducts.infrastructure.adapter.out.http;

import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import reactor.core.publisher.Mono;

/** Shares overlapping requests for the same key without retaining completed responses. */
final class InFlightRequests<K, V> {
    private final ConcurrentHashMap<K, Lookup> active = new ConcurrentHashMap<>();
    private final Function<K, Mono<V>> load;

    InFlightRequests(Function<K, Mono<V>> load) {
        this.load = load;
    }

    Mono<V> get(K key) {
        return Mono.defer(() -> active.computeIfAbsent(key, Lookup::new).result);
    }

    private final class Lookup {
        private final Mono<V> result;

        private Lookup(K key) {
            result = Mono.defer(() -> load.apply(key))
                .doOnTerminate(() -> active.remove(key, this))
                .doOnCancel(() -> active.remove(key, this))
                .share();
        }
    }
}
