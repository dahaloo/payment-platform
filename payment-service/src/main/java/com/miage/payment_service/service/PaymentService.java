package com.miage.payment_service.service;

import com.miage.payment_service.model.Payment;
import com.miage.payment_service.repository.PaymentRepository;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentService {
    private final PaymentRepository paymentRepository;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    @KafkaListener(topics = "order-events", groupId = "payment-group")
    public void processPayment(String message) {
        try {
            log.info("Reçu événement de commande: {}", message);
            
            JsonNode jsonNode = objectMapper.readTree(message);
            Long orderId = jsonNode.get("orderId").asLong();
            Double amount = jsonNode.get("amount").asDouble();
            
            Payment payment = new Payment();
            payment.setOrderId(orderId);
            payment.setAmount(amount);
            payment.setStatus("SUCCESS");
            
            paymentRepository.save(payment);
            
            // Envoyer un événement de paiement réussi
            String paymentMessage = String.format("{\"orderId\":%d,\"paymentStatus\":\"SUCCESS\"}", orderId);
            kafkaTemplate.send("payment-events", paymentMessage);
            
            log.info("Paiement traité avec succès pour la commande: {}", orderId);
        } catch (Exception e) {
            log.error("Erreur lors du traitement du paiement", e);
        }
    }
}