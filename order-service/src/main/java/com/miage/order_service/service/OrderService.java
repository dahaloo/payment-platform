package com.miage.order_service.service;

import com.miage.order_service.model.Order;
import com.miage.order_service.repository.OrderRepository;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class OrderService {
    private final OrderRepository orderRepository;
    private final KafkaTemplate<String, String> kafkaTemplate;
    
    public Order createOrder(Order order) {
        Order savedOrder = orderRepository.save(order);
        
        // Envoyer un événement Kafka
        String message = String.format("{\"orderId\":%d,\"amount\":%.2f,\"customerName\":\"%s\"}",
                savedOrder.getId(), savedOrder.getAmount(), savedOrder.getCustomerName());
        kafkaTemplate.send("order-events", message);
        
        return savedOrder;
    }
    
    public Order getOrder(Long id) {
        return orderRepository.findById(id).orElse(null);
    }
}