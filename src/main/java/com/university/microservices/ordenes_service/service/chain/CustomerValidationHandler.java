package com.university.microservices.ordenes_service.service.chain;

import com.university.microservices.ordenes_service.model.Orden;
import org.springframework.stereotype.Component;

@Component
public class CustomerValidationHandler extends OrderValidationHandler {

    @Override
    public boolean validate(Orden orden) {
        // Validar si el cliente existe
        if (orden.getUsuarioId() == null || orden.getUsuarioId().isEmpty()) {
            return false;
        }

        if (nextHandler != null) {
            return nextHandler.validate(orden);
        }

        return true;
    }
}
