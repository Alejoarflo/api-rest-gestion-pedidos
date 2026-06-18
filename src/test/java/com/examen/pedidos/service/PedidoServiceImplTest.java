package com.examen.pedidos.service;

import com.examen.pedidos.dto.request.ItemPedidoRequest;
import com.examen.pedidos.dto.request.PedidoRequest;
import com.examen.pedidos.dto.response.PedidoResponse;
import com.examen.pedidos.entity.Cliente;
import com.examen.pedidos.entity.Pedido;
import com.examen.pedidos.entity.Producto;
import com.examen.pedidos.exception.ClienteNotFoundException;
import com.examen.pedidos.exception.PedidoNotFoundException;
import com.examen.pedidos.exception.ProductoNotFoundException;
import com.examen.pedidos.exception.StockInsuficienteException;
import com.examen.pedidos.mapper.PedidoMapper;
import com.examen.pedidos.repository.ClienteRepository;
import com.examen.pedidos.repository.PedidoRepository;
import com.examen.pedidos.repository.ProductoRepository;
import com.examen.pedidos.service.impl.PedidoServiceImpl;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PedidoServiceImplTest {

    @Mock
    private PedidoRepository pedidoRepository;
    @Mock
    private ProductoRepository productoRepository;
    @Mock
    private ClienteRepository clienteRepository;
    @Mock
    private PedidoMapper pedidoMapper;

    @InjectMocks
    private PedidoServiceImpl pedidoService;

    private Cliente clienteValido() {
        return Cliente.builder().id(1L).nombre("Juan").apellido("Perez").dni("12345678").build();
    }

    private Producto producto(Long id, String nombre, double precio, int stock) {
        return Producto.builder()
                .id(id).nombre(nombre)
                .precio(BigDecimal.valueOf(precio)).stock(stock).estado(true)
                .build();
    }

    @Test
    @DisplayName("crearPedido: con datos validos retorna el pedido creado, calcula total y descuenta stock")
    void crearPedido_cuandoDatosSonValidos_retornaPedidoCreado() {
        // Arrange
        Cliente cliente = clienteValido();
        Producto teclado = producto(1L, "Teclado", 100.00, 10); // 2 uds -> 200
        Producto mouse = producto(2L, "Mouse", 50.00, 5);        // 1 ud  -> 50

        PedidoRequest request = PedidoRequest.builder()
                .clienteId(1L)
                .items(List.of(
                        ItemPedidoRequest.builder().productoId(1L).cantidad(2).build(),
                        ItemPedidoRequest.builder().productoId(2L).cantidad(1).build()))
                .build();

        when(clienteRepository.findById(1L)).thenReturn(Optional.of(cliente));
        when(productoRepository.findById(1L)).thenReturn(Optional.of(teclado));
        when(productoRepository.findById(2L)).thenReturn(Optional.of(mouse));
        when(pedidoRepository.save(any(Pedido.class))).thenAnswer(inv -> inv.getArgument(0));
        when(pedidoMapper.toResponse(any(Pedido.class)))
                .thenReturn(PedidoResponse.builder().id(99L).estado("CREADO").build());

        // Act
        PedidoResponse response = pedidoService.crear(request);

        // Assert
        assertThat(response).isNotNull();
        assertThat(response.getEstado()).isEqualTo("CREADO");

        // El stock se descuenta correctamente.
        assertThat(teclado.getStock()).isEqualTo(8); // 10 - 2
        assertThat(mouse.getStock()).isEqualTo(4);    // 5 - 1

        // El pedido se guarda con el total correcto y estado CREADO.
        ArgumentCaptor<Pedido> captor = ArgumentCaptor.forClass(Pedido.class);
        verify(pedidoRepository).save(captor.capture());
        Pedido guardado = captor.getValue();
        assertThat(guardado.getTotal()).isEqualByComparingTo("250.00"); // 200 + 50
        assertThat(guardado.getEstado()).isEqualTo("CREADO");
        assertThat(guardado.getDetalles()).hasSize(2);
        assertThat(guardado.getCliente()).isEqualTo(cliente);
    }

    @Test
    @DisplayName("crearPedido: cuando el stock es insuficiente lanza StockInsuficienteException y no guarda nada")
    void crearPedido_cuandoStockEsInsuficiente_lanzaStockInsuficienteException() {
        // Arrange
        Cliente cliente = clienteValido();
        Producto teclado = producto(1L, "Teclado", 100.00, 1); // stock 1
        int stockOriginal = teclado.getStock();

        PedidoRequest request = PedidoRequest.builder()
                .clienteId(1L)
                .items(List.of(ItemPedidoRequest.builder().productoId(1L).cantidad(5).build())) // pide 5
                .build();

        when(clienteRepository.findById(1L)).thenReturn(Optional.of(cliente));
        when(productoRepository.findById(1L)).thenReturn(Optional.of(teclado));

        // Act + Assert
        assertThatThrownBy(() -> pedidoService.crear(request))
                .isInstanceOf(StockInsuficienteException.class);

        // El pedido NO se guarda.
        verify(pedidoRepository, never()).save(any(Pedido.class));
        // El stock NO se descuenta.
        verify(productoRepository, never()).save(any(Producto.class));
        assertThat(teclado.getStock()).isEqualTo(stockOriginal);
    }

    @Test
    @DisplayName("buscarPedido: cuando no existe lanza PedidoNotFoundException")
    void buscarPedido_cuandoNoExiste_lanzaPedidoNotFoundException() {
        // Arrange
        when(pedidoRepository.findById(anyLong())).thenReturn(Optional.empty());

        // Act + Assert
        assertThatThrownBy(() -> pedidoService.obtenerPorId(999L))
                .isInstanceOf(PedidoNotFoundException.class)
                .hasMessageContaining("999");

        verify(pedidoMapper, never()).toResponse(any());
    }

    @Test
    @DisplayName("crearPedido: cuando el cliente no existe lanza ClienteNotFoundException")
    void crearPedido_cuandoClienteNoExiste_lanzaClienteNotFoundException() {
        // Arrange
        PedidoRequest request = PedidoRequest.builder()
                .clienteId(1L)
                .items(List.of(ItemPedidoRequest.builder().productoId(1L).cantidad(1).build()))
                .build();
        when(clienteRepository.findById(1L)).thenReturn(Optional.empty());

        // Act + Assert
        assertThatThrownBy(() -> pedidoService.crear(request))
                .isInstanceOf(ClienteNotFoundException.class);
        verify(pedidoRepository, never()).save(any());
    }

    @Test
    @DisplayName("crearPedido: cuando un producto no existe lanza ProductoNotFoundException")
    void crearPedido_cuandoProductoNoExiste_lanzaProductoNotFoundException() {
        // Arrange
        PedidoRequest request = PedidoRequest.builder()
                .clienteId(1L)
                .items(List.of(ItemPedidoRequest.builder().productoId(7L).cantidad(1).build()))
                .build();
        when(clienteRepository.findById(1L)).thenReturn(Optional.of(clienteValido()));
        when(productoRepository.findById(7L)).thenReturn(Optional.empty());

        // Act + Assert
        assertThatThrownBy(() -> pedidoService.crear(request))
                .isInstanceOf(ProductoNotFoundException.class);
        verify(pedidoRepository, never()).save(any());
    }

    @Test
    @DisplayName("crearPedido: cuando la cantidad es cero lanza IllegalArgumentException")
    void crearPedido_cuandoCantidadCero_lanzaIllegalArgument() {
        // Arrange
        PedidoRequest request = PedidoRequest.builder()
                .clienteId(1L)
                .items(List.of(ItemPedidoRequest.builder().productoId(1L).cantidad(0).build()))
                .build();
        when(clienteRepository.findById(1L)).thenReturn(Optional.of(clienteValido()));

        // Act + Assert
        assertThatThrownBy(() -> pedidoService.crear(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("mayor a cero");
        verify(pedidoRepository, never()).save(any());
    }

    @Test
    @DisplayName("listarPorCliente: cuando el cliente existe retorna sus pedidos")
    void listarPorCliente_cuandoClienteExiste_retornaPedidos() {
        // Arrange
        when(clienteRepository.existsById(1L)).thenReturn(true);
        when(pedidoRepository.findByClienteId(1L)).thenReturn(List.of(new Pedido(), new Pedido()));
        when(pedidoMapper.toResponse(any(Pedido.class)))
                .thenReturn(PedidoResponse.builder().build());

        // Act
        List<PedidoResponse> res = pedidoService.listarPorCliente(1L);

        // Assert
        assertThat(res).hasSize(2);
    }

    @Test
    @DisplayName("listarPorCliente: cuando el cliente no existe lanza ClienteNotFoundException")
    void listarPorCliente_cuandoClienteNoExiste_lanzaExcepcion() {
        // Arrange
        when(clienteRepository.existsById(99L)).thenReturn(false);

        // Act + Assert
        assertThatThrownBy(() -> pedidoService.listarPorCliente(99L))
                .isInstanceOf(ClienteNotFoundException.class);
        verify(pedidoRepository, never()).findByClienteId(anyLong());
    }
}
