package com.examen.pedidos.controller;

import com.examen.pedidos.dto.response.ProductoResponse;
import com.examen.pedidos.service.ProductoService;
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
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProductoController.class)
class ProductoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProductoService productoService;

    @Test
    @DisplayName("POST /api/productos: crea el producto y responde 201")
    void crearProducto_responde201() throws Exception {
        when(productoService.crear(any()))
                .thenReturn(ProductoResponse.builder().id(1L).nombre("Teclado").build());
        String body = "{\"nombre\":\"Teclado\",\"descripcion\":\"RGB\",\"precio\":150.00,\"stock\":20}";

        mockMvc.perform(post("/api/productos").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.codigo").value(201))
                .andExpect(jsonPath("$.objeto.nombre").value("Teclado"));
    }

    @Test
    @DisplayName("POST /api/productos: precio negativo responde 400")
    void crearProducto_precioInvalido_responde400() throws Exception {
        String body = "{\"nombre\":\"Teclado\",\"precio\":-5,\"stock\":20}";

        mockMvc.perform(post("/api/productos").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("GET /api/productos: responde 200 con la lista")
    void listarProductos_responde200() throws Exception {
        when(productoService.listar())
                .thenReturn(List.of(ProductoResponse.builder().id(1L).precio(BigDecimal.TEN).build()));

        mockMvc.perform(get("/api/productos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.objeto[0].id").value(1));
    }
}
