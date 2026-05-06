package com.university.microservices.ordenes_service.kafka.consumer;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class InventoryEventConsumer {

    private static final Logger logger = LoggerFactory.getLogger(InventoryEventConsumer.class);

    @Autowired
    private com.university.microservices.ordenes_service.repository.OrdenRepository ordenRepository;

    @Autowired
    private com.fasterxml.jackson.databind.ObjectMapper objectMapper;

    @KafkaListener(topics = "inventory_update_events", groupId = "ordenes-group")
    public void consumeInventoryEvent(String message) {
        logger.info("Received inventory_update_events message: {}", message);
        try {
            com.university.microservices.ordenes_service.model.Orden orden = objectMapper.readValue(message, com.university.microservices.ordenes_service.model.Orden.class);
            if (orden.getId() != null) {
                logger.info("Buscando orden con id: {}", orden.getId());
                ordenRepository.findById(orden.getId()).ifPresentOrElse(o -> {
                    o.setStatus("INVENTORY_CONFIRMED");
                    ordenRepository.save(o);
                    logger.info("Orden {} actualizada a INVENTORY_CONFIRMED", o.getId());
                }, () -> logger.warn("Orden con id {} no encontrada", orden.getId()));
            } else {
                logger.warn("El evento no contiene un ID de orden válido.");
            }
        } catch(Exception e) {
            logger.error("Error procesando inventory event", e);
        }
    }
}
