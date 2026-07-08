package com.cea.orders.exception;

public class OrderNotFoundException extends RuntimeException {
    public OrderNotFoundException(String orderNumber) {
        super("Pedido não encontrado: " + orderNumber);
    }
}
