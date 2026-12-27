package com.ecommerce.order_service.service;

import com.ecommerce.order_service.entity.Order;
import com.ecommerce.order_service.entity.OrderStatus;
import com.ecommerce.order_service.exception.OrderNotFoundException;
import com.ecommerce.order_service.repository.OrderRepository;
import java.util.List;
import com.ecommerce.order_service.client.ServiceClient;
import org.springframework.stereotype.Service;

@Service
public class OrderService {
    private final OrderRepository repository;

    private final ServiceClient client;

    private final OrderPublisher publisher;

    public OrderService(OrderRepository repository, ServiceClient client, OrderPublisher publisher) {
        this.publisher = publisher;
        this.client = client;
        this.repository = repository;
    }

    public Order add(Order order) {
        client.checkUser(order.getUserId());
        client.reduceStock(order.getProductId(), order.getQuantity());
        order.setId(null);
        order.setStatus(OrderStatus.CREATED);
        Order saved = repository.save(order);
        publisher.publish(saved.getId());
        return saved;
    }

    public List<Order> getAll() {
        return repository.findAll();
    }

    public Order getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new OrderNotFoundException(id));
    }

    public Order updateStatus(Long id, OrderStatus status) {
        Order order = getById(id);
        order.setStatus(status);
        return repository.save(order);
    }
}


