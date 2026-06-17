package com.examen.pedidos.exception;

/** Se lanza cuando un producto no existe. */
public class ProductoNotFoundException extends RuntimeException {
    public ProductoNotFoundException(String mensaje) {
        super(mensaje);
    }
}
