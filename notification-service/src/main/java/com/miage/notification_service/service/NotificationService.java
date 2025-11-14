package com.miage.notification_service.service;

import com.miage.notification_service.model.Notification;
import com.miage.notification_service.repository.NotificationRepository;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {
    private final NotificationRepository notificationRepository;
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    @KafkaListener(topics = "payment-events", groupId = "notification-group")
    public void sendNotification(String message) {
        try {
            log.info("Reçu événement de paiement: {}", message);
            
            JsonNode jsonNode = objectMapper.readTree(message);
            Long orderId = jsonNode.get("orderId").asLong();
            String paymentStatus = jsonNode.get("paymentStatus").asText();
            
            Notification notification = new Notification();
            notification.setOrderId(orderId);
            notification.setMessage("Votre commande #" + orderId + " a été payée avec succès!");
            notification.setStatus("SENT");
            
            notificationRepository.save(notification);
            
            log.info("Notification envoyée pour la commande: {}", orderId);
        } catch (Exception e) {
            log.error("Erreur lors de l'envoi de la notification", e);
        }
    }
}