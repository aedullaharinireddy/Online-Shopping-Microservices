package com.ecommerce.order_service.client;

import com.ecommerce.order_service.exception.InvalidOrderException;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;
import java.time.Duration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

@Component
public class ServiceClient {
    private final RestClient users = client(System.getenv().getOrDefault("USER_URL", "http://localhost:8082"));
    private final RestClient products = client(System.getenv().getOrDefault("PRODUCT_URL", "http://localhost:8081"));
    private final CircuitBreaker userBreaker = breaker("users");
    private final CircuitBreaker productBreaker = breaker("products");

    private static RestClient client(String url) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(2));
        factory.setReadTimeout(Duration.ofSeconds(3));
        return RestClient.builder().baseUrl(url).requestFactory(factory).build();
    }

    private static CircuitBreaker breaker(String name) {
        return CircuitBreaker.of(name, CircuitBreakerConfig.custom()
                .slidingWindowSize(4)
                .minimumNumberOfCalls(4)
                .waitDurationInOpenState(Duration.ofSeconds(20))
                .ignoreExceptions(HttpClientErrorException.class)
                .build());
    }

    public void checkUser(Long id) {
        try {
            userBreaker.executeRunnable(() ->
                    users.get().uri("/api/users/{id}", id).retrieve().toBodilessEntity());
        } catch (HttpClientErrorException.NotFound e) {
            throw new InvalidOrderException("User not found: " + id);
        }
    }

    public void reduceStock(Long id, int quantity) {
        try {
            productBreaker.executeRunnable(() ->
                    products.put().uri("/api/products/{id}/reduce?quantity={q}", id, quantity)
                            .retrieve().toBodilessEntity());
        } catch (HttpClientErrorException.NotFound e) {
            throw new InvalidOrderException("Product not found: " + id);
        } catch (HttpClientErrorException.Conflict e) {
            throw new InvalidOrderException("Not enough stock");
        }
    }
}

