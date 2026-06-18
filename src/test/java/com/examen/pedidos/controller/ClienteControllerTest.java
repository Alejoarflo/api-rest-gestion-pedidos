package com.examen.pedidos.controller;

import com.examen.pedidos.dto.response.ClienteResponse;
import com.examen.pedidos.exception.ClienteNotFoundException;
import com.examen.pedidos.service.ClienteService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ClienteController.class)
class ClienteControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ClienteService clienteService;

    @Test
    @DisplayName("POST /api/clientes: crea el cliente y responde 201")
    void crearCliente_responde201() throws Exception {
        when(clienteService.crear(any())).thenReturn(ClienteResponse.builder().id(1L).nombre("Juan").build());
        String body = "{\"nombre\":\"Juan\",\"apellido\":\"Perez\",\"dni\":\"12345678\",\"correo\":\"juan@gmail.com\"}";

        mockMvc.perform(post("/api/clientes").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.codigo").value(201))
                .andExpect(jsonPath("$.objeto.id").value(1));
    }

    @Test
    @DisplayName("POST /api/clientes: dni invalido responde 400")
    void crearCliente_dniInvalido_responde400() throws Exception {
        String body = "{\"nombre\":\"Juan\",\"apellido\":\"Perez\",\"dni\":\"123\",\"correo\":\"juan@gmail.com\"}";

        mockMvc.perform(post("/api/clientes").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("GET /api/clientes/{id}: no existe responde 404")
    void buscarCliente_noExiste_responde404() throws Exception {
        when(clienteService.obtenerPorId(99L)).thenThrow(new ClienteNotFoundException("no existe"));

        mockMvc.perform(get("/api/clientes/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.codigo").value(404));
    }
}
