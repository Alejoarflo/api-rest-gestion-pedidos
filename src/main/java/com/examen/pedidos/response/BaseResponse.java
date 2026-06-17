package com.examen.pedidos.response;

import lombok.*;

/**
 * Envoltura estandar de TODAS las respuestas de la API.
 * Aplica el patron Builder (requisito del examen).
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BaseResponse<T> {

    private Integer codigo;
    private String mensaje;
    private T objeto;

    /** Atajo para respuestas exitosas. */
    public static <T> BaseResponse<T> ok(String mensaje, T objeto) {
        return BaseResponse.<T>builder()
                .codigo(200)
                .mensaje(mensaje)
                .objeto(objeto)
                .build();
    }

    /** Atajo para respuestas de error (objeto nulo). */
    public static <T> BaseResponse<T> error(Integer codigo, String mensaje) {
        return BaseResponse.<T>builder()
                .codigo(codigo)
                .mensaje(mensaje)
                .objeto(null)
                .build();
    }
}
