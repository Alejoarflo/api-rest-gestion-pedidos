package com.examen.pedidos.mapper;

import com.examen.pedidos.dto.response.DetalleResponse;
import com.examen.pedidos.dto.response.PedidoResponse;
import com.examen.pedidos.entity.DetallePedido;
import com.examen.pedidos.entity.Pedido;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class PedidoMapper {

    public PedidoResponse toResponse(Pedido pedido) {
        List<DetalleResponse> detalles = pedido.getDetalles().stream()
                .map(this::toDetalleResponse)
                .toList();

        String nombreCliente = pedido.getCliente() == null ? null
                : pedido.getCliente().getNombre() + " " + pedido.getCliente().getApellido();

        return PedidoResponse.builder()
                .id(pedido.getId())
                .cliente(nombreCliente)
                .fechaPedido(pedido.getFechaPedido())
                .estado(pedido.getEstado())
                .total(pedido.getTotal())
                .detalles(detalles)
                .build();
    }

    private DetalleResponse toDetalleResponse(DetallePedido detalle) {
        return DetalleResponse.builder()
                .productoId(detalle.getProductoId())
                .nombreProducto(detalle.getNombreProducto())
                .cantidad(detalle.getCantidad())
                .precioUnitario(detalle.getPrecioUnitario())
                .subtotal(detalle.getSubtotal())
                .build();
    }
}
