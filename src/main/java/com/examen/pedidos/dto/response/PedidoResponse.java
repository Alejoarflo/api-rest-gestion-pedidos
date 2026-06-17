package com.examen.pedidos.dto.response;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PedidoResponse {
    private Long id;
    private String cliente;
    private LocalDateTime fechaPedido;
    private String estado;
    private BigDecimal total;
    private List<DetalleResponse> detalles;
}
