package com.ecommerce.order_service.client;

import com.ecommerce.order_service.exception.InvalidOrderException;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

@Component
public class ServiceClient {
    record ProductInfo(int quantity) {}

    private final RestClient users = RestClient.create("http://localhost:8082");
    private final RestClient products = RestClient.create("http://localhost:8081");

    public void checkUser(Long id) {
        try {
            users.get().uri("/api/users/{id}", id).retrieve().toBodilessEntity();
        } catch (HttpClientErrorException.NotFound e) {
            throw new InvalidOrderException("User not found: " + id);
        }
    }

    public void reduceStock(Long id, int requested) {
        try {
            products.put().uri("/api/products/{id}/reduce?quantity={q}", id, requested)
                    .retrieve().toBodilessEntity();
        } catch (HttpClientErrorException.NotFound e) {
            throw new InvalidOrderException("Product not found: " + id);
        } catch (HttpClientErrorException.Conflict e) {
            throw new InvalidOrderException("Not enough stock");
        }
    }
}
