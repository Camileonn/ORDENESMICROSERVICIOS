package com.university.microservices.ordenes_service.kafka.producer;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.university.microservices.ordenes_service.model.Orden;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class OrderEventProducer {

    @Autowired
    private KafkaTemplate<String, String> kafkaTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    public void sendOrderCreatedEvent(Orden orden) {
        try {
            String event = objectMapper.writeValueAsString(orden);
            // Orden creada, solicitamos inventario
            kafkaTemplate.send("order_status_changed_events", event);
        } catch (JsonProcessingException e) {
            e.printStackTrace();
        }
    }
}
