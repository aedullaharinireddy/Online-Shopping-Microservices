package com.ecommerce.order_service.service;

import org.springframework.amqp.AmqpException;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;

@Component
public class OrderPublisher {
    private final RabbitTemplate rabbit;

    public OrderPublisher(RabbitTemplate rabbit) {
        this.rabbit = rabbit;
    }

    @Bean
    Queue orderQueue() {
        return new Queue("order.created");
    }

    public void publish(Long orderId) {
        try {
            rabbit.convertAndSend("order.created", "Order " + orderId + " created");
        } catch (AmqpException e) {
            System.out.println("Message not sent for order " + orderId);
        }
    }
}
