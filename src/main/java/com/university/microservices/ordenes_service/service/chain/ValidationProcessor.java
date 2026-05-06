package com.university.microservices.ordenes_service.service.chain;

import com.university.microservices.ordenes_service.model.Orden;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import jakarta.annotation.PostConstruct;

@Service
public class ValidationProcessor {

    @Autowired
    private StockValidationHandler stockValidationHandler;
    
    @Autowired
    private CustomerValidationHandler customerValidationHandler;
    
    @PostConstruct
    public void init() {
        // Enlazar la cadena
        customerValidationHandler.setNextHandler(stockValidationHandler);
    }
    
    public boolean process(Orden orden) {
        return customerValidationHandler.validate(orden);
    }
}
