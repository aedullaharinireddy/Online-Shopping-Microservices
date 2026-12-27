package com.ecommerce.payment_service;

import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

@Service
public class PaymentService {
    record OrderInfo(String status) {}

    private final PaymentRepository repository;
    private final RestClient orders = RestClient.create(System.getenv().getOrDefault("ORDER_URL", "http://localhost:8083"));

    public PaymentService(PaymentRepository repository) {
        this.repository = repository;
    }

    public Payment pay(Payment payment) {
        OrderInfo order;
        try {
            order = orders.get().uri("/api/orders/{id}", payment.getOrderId())
                    .retrieve().body(OrderInfo.class);
        } catch (HttpClientErrorException.NotFound e) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Order not found");
        }
        if (!"CREATED".equals(order.status())) {
            throw new ApiException(HttpStatus.CONFLICT, "Order cannot be paid");
        }

        payment.setId(null);
        payment.setStatus(payment.getAmount() <= 100000 ? "SUCCESS" : "FAILED");
        Payment saved = repository.save(payment);

        if (saved.getStatus().equals("SUCCESS")) {
            orders.put().uri("/api/orders/{id}/status", saved.getOrderId())
                    .body(Map.of("status", "CONFIRMED"))
                    .retrieve().toBodilessEntity();
        }
        return saved;
    }

    public Payment get(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Payment not found"));
    }
}

