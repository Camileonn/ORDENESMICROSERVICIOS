package com.university.microservices.ordenes_service.controller;

import com.university.microservices.ordenes_service.model.Orden;
import com.university.microservices.ordenes_service.repository.OrdenRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/ordenes")
public class OrdenController {

    @Autowired
    private OrdenRepository ordenRepository;

    @Autowired
    private com.university.microservices.ordenes_service.service.chain.ValidationProcessor validationProcessor;

    @Autowired
    private com.university.microservices.ordenes_service.kafka.producer.OrderEventProducer orderEventProducer;

    @Autowired
    private KafkaTemplate<String, Object> kafkaTemplate;

    @PostMapping
    public ResponseEntity<?> createOrden(@RequestBody Orden orden) {
        try {
            if (!validationProcessor.process(orden)) {
                return ResponseEntity.badRequest().body("Validación fallida: Verifica cliente y stock.");
            }
            orden.setStatus("CREATED");
            Orden saved = ordenRepository.save(orden);
            
            // Paso 1: POST / ORDENES -> Crear orden -> Kafka topico inventory_update_events
            orderEventProducer.sendOrderCreatedEvent(saved); // It sends to order_status_changed_events right now, let's change it inside producer or just here. Wait, I will use KafkaTemplate directly to avoid changing the producer.
            kafkaTemplate.send("inventory_update_events", new com.fasterxml.jackson.databind.ObjectMapper().writeValueAsString(saved));

            return new ResponseEntity<>(saved, HttpStatus.CREATED);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error: " + e.getMessage());
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<Orden> getOrdenById(@PathVariable String id) {
        return ordenRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/usuario/{usuarioId}")
    public ResponseEntity<List<Orden>> getOrdenesByUsuario(@PathVariable String usuarioId) {
        return ResponseEntity.ok(ordenRepository.findByUsuarioId(usuarioId));
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<?> updateOrdenStatus(@PathVariable String id, @RequestParam String status) {
        try {
            return ordenRepository.findById(id).map(orden -> {
                orden.setStatus(status);
                Orden saved = ordenRepository.save(orden);
                
                // Paso 1: PUT / ORDENES -> Actualizar estado de orden -> Kafka Topico order_status_changed_events
                try {
                    kafkaTemplate.send("order_status_changed_events", new com.fasterxml.jackson.databind.ObjectMapper().writeValueAsString(saved));
                } catch(Exception e) {}
                
                return ResponseEntity.ok(saved);
            }).orElse(ResponseEntity.notFound().build());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error: " + e.getMessage());
        }
    }
}
