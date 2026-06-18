package com.examen.pedidos.response;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class BaseResponseTest {

    @Test
    @DisplayName("ok: construye respuesta 200 con objeto (patron Builder)")
    void ok_construyeRespuestaExitosa() {
        BaseResponse<String> res = BaseResponse.ok("Listo", "dato");

        assertThat(res.getCodigo()).isEqualTo(200);
        assertThat(res.getMensaje()).isEqualTo("Listo");
        assertThat(res.getObjeto()).isEqualTo("dato");
    }

    @Test
    @DisplayName("error: construye respuesta con objeto nulo")
    void error_construyeRespuestaError() {
        BaseResponse<Object> res = BaseResponse.error(404, "No encontrado");

        assertThat(res.getCodigo()).isEqualTo(404);
        assertThat(res.getMensaje()).isEqualTo("No encontrado");
        assertThat(res.getObjeto()).isNull();
    }

    @Test
    @DisplayName("builder: permite construir manualmente la respuesta")
    void builder_construyeManual() {
        BaseResponse<Integer> res = BaseResponse.<Integer>builder()
                .codigo(201).mensaje("Creado").objeto(7).build();

        assertThat(res.getCodigo()).isEqualTo(201);
        assertThat(res.getObjeto()).isEqualTo(7);
    }
}
