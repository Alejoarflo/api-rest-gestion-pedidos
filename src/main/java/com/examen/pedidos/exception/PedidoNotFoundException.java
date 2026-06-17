package com.examen.pedidos.exception;

/** Se lanza cuando se intenta buscar un pedido que no existe. */
public class PedidoNotFoundException extends RuntimeException {
    public PedidoNotFoundException(String mensaje) {
        super(mensaje);
    }
}
