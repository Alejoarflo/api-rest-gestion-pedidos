package com.examen.pedidos.exception;

/** Se lanza cuando un cliente no existe. */
public class ClienteNotFoundException extends RuntimeException {
    public ClienteNotFoundException(String mensaje) {
        super(mensaje);
    }
}
