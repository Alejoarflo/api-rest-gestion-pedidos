package com.examen.pedidos.exception;

/** Se lanza cuando se intenta comprar una cantidad mayor al stock disponible. */
public class StockInsuficienteException extends RuntimeException {
    public StockInsuficienteException(String mensaje) {
        super(mensaje);
    }
}
