package com.examen.pedidos.mapper;

import com.examen.pedidos.dto.request.ClienteRequest;
import com.examen.pedidos.dto.request.ProductoRequest;
import com.examen.pedidos.dto.response.ClienteResponse;
import com.examen.pedidos.dto.response.PedidoResponse;
import com.examen.pedidos.dto.response.ProductoResponse;
import com.examen.pedidos.entity.Cliente;
import com.examen.pedidos.entity.DetallePedido;
import com.examen.pedidos.entity.Pedido;
import com.examen.pedidos.entity.Producto;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class MappersTest {

    private final ClienteMapper clienteMapper = new ClienteMapper();
    private final ProductoMapper productoMapper = new ProductoMapper();
    private final PedidoMapper pedidoMapper = new PedidoMapper();

    @Test
    @DisplayName("ClienteMapper: request -> entity y entity -> response")
    void clienteMapper() {
        ClienteRequest req = ClienteRequest.builder()
                .nombre("Juan").apellido("Perez").dni("12345678").correo("j@g.com").build();

        Cliente entity = clienteMapper.toEntity(req);
        assertThat(entity.getNombre()).isEqualTo("Juan");
        assertThat(entity.getDni()).isEqualTo("12345678");

        entity.setId(1L);
        entity.setFechaRegistro(LocalDateTime.now());
        ClienteResponse res = clienteMapper.toResponse(entity);
        assertThat(res.getId()).isEqualTo(1L);
        assertThat(res.getCorreo()).isEqualTo("j@g.com");
    }

    @Test
    @DisplayName("ProductoMapper: request -> entity (estado true) y entity -> response")
    void productoMapper() {
        ProductoRequest req = ProductoRequest.builder()
                .nombre("Mouse").descripcion("optico").precio(BigDecimal.valueOf(80)).stock(10).build();

        Producto entity = productoMapper.toEntity(req);
        assertThat(entity.getEstado()).isTrue();
        assertThat(entity.getStock()).isEqualTo(10);

        entity.setId(5L);
        ProductoResponse res = productoMapper.toResponse(entity);
        assertThat(res.getId()).isEqualTo(5L);
        assertThat(res.getPrecio()).isEqualByComparingTo("80");
    }

    @Test
    @DisplayName("PedidoMapper: arma cliente 'nombre apellido' y la lista de detalles")
    void pedidoMapper() {
        Cliente cliente = Cliente.builder().nombre("Juan").apellido("Perez").build();
        DetallePedido detalle = DetallePedido.builder()
                .productoId(1L).nombreProducto("Teclado").cantidad(2)
                .precioUnitario(BigDecimal.valueOf(150)).subtotal(BigDecimal.valueOf(300)).build();
        Pedido pedido = Pedido.builder()
                .id(1L).cliente(cliente).estado("CREADO")
                .total(BigDecimal.valueOf(300)).fechaPedido(LocalDateTime.now())
                .detalles(List.of(detalle)).build();

        PedidoResponse res = pedidoMapper.toResponse(pedido);

        assertThat(res.getCliente()).isEqualTo("Juan Perez");
        assertThat(res.getEstado()).isEqualTo("CREADO");
        assertThat(res.getDetalles()).hasSize(1);
        assertThat(res.getDetalles().get(0).getNombreProducto()).isEqualTo("Teclado");
    }
}
