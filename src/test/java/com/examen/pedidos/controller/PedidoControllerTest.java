package com.examen.pedidos.controller;

import com.examen.pedidos.dto.response.PedidoResponse;
import com.examen.pedidos.exception.PedidoNotFoundException;
import com.examen.pedidos.exception.StockInsuficienteException;
import com.examen.pedidos.service.PedidoService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(PedidoController.class)
class PedidoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PedidoService pedidoService;

    @Test
    @DisplayName("POST /api/pedidos: crea el pedido y responde 201 con BaseResponse")
    void crearPedido_responde201() throws Exception {
        PedidoResponse response = PedidoResponse.builder()
                .id(1L).cliente("Juan Perez").estado("CREADO").total(BigDecimal.valueOf(250)).build();
        when(pedidoService.crear(any())).thenReturn(response);

        String body = "{\"clienteId\":1,\"items\":[{\"productoId\":1,\"cantidad\":2}]}";

        mockMvc.perform(post("/api/pedidos").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.codigo").value(201))
                .andExpect(jsonPath("$.mensaje").value("Pedido creado correctamente"))
                .andExpect(jsonPath("$.objeto.estado").value("CREADO"));
    }

    @Test
    @DisplayName("POST /api/pedidos: con items vacios responde 400 (validacion)")
    void crearPedido_sinItems_responde400() throws Exception {
        String body = "{\"clienteId\":1,\"items\":[]}";

        mockMvc.perform(post("/api/pedidos").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value(400));
    }

    @Test
    @DisplayName("GET /api/pedidos/{id}: cuando no existe responde 404 con BaseResponse")
    void buscarPedido_noExiste_responde404() throws Exception {
        when(pedidoService.obtenerPorId(eq(999L)))
                .thenThrow(new PedidoNotFoundException("No se encontro el pedido con id 999"));

        mockMvc.perform(get("/api/pedidos/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.codigo").value(404))
                .andExpect(jsonPath("$.objeto").doesNotExist());
    }

    @Test
    @DisplayName("POST /api/pedidos: stock insuficiente responde 409")
    void crearPedido_stockInsuficiente_responde409() throws Exception {
        when(pedidoService.crear(any()))
                .thenThrow(new StockInsuficienteException("Stock insuficiente"));

        String body = "{\"clienteId\":1,\"items\":[{\"productoId\":1,\"cantidad\":99}]}";

        mockMvc.perform(post("/api/pedidos").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.codigo").value(409));
    }

    @Test
    @DisplayName("GET /api/pedidos/cliente/{id}: responde 200 con la lista")
    void listarPorCliente_responde200() throws Exception {
        when(pedidoService.listarPorCliente(1L))
                .thenReturn(List.of(PedidoResponse.builder().id(1L).build()));

        mockMvc.perform(get("/api/pedidos/cliente/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.codigo").value(200))
                .andExpect(jsonPath("$.objeto[0].id").value(1));
    }
}
