package com.university.microservices.ordenes_service.service.chain;

import com.university.microservices.ordenes_service.model.Orden;

public abstract class OrderValidationHandler {
    protected OrderValidationHandler nextHandler;
    
    public void setNextHandler(OrderValidationHandler nextHandler) {
        this.nextHandler = nextHandler;
    }
    
    public abstract boolean validate(Orden orden);
}
