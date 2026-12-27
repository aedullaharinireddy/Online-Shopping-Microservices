package com.ecommerce.payment_service;

import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;

@Component
public class OrderListener {
    @Bean
    Queue orderQueue() {
        return new Queue("order.created");
    }

    @RabbitListener(queues = "order.created")
    public void receive(String message) {
        System.out.println(">>> MESSAGE RECEIVED: " + message);
    }
}
