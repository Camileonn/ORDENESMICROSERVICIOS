package com.university.microservices.ordenes_service.service.chain;

import com.university.microservices.ordenes_service.model.Orden;
import org.springframework.stereotype.Component;

@Component
public class StockValidationHandler extends OrderValidationHandler {

    @Override
    public boolean validate(Orden orden) {
        // Validación básica de productos de la orden
        if (orden.getProductosIds() == null || orden.getProductosIds().isEmpty()) {
            return false;
        }
        
        if (nextHandler != null) {
            return nextHandler.validate(orden);
        }
        
        return true;
    }
}
