package com.examen.pedidos.service;

import com.examen.pedidos.dto.request.ProductoRequest;
import com.examen.pedidos.dto.response.ProductoResponse;
import com.examen.pedidos.entity.Producto;
import com.examen.pedidos.mapper.ProductoMapper;
import com.examen.pedidos.repository.ProductoRepository;
import com.examen.pedidos.service.impl.ProductoServiceImpl;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductoServiceImplTest {

    @Mock private ProductoRepository productoRepository;
    @Mock private ProductoMapper productoMapper;
    @InjectMocks private ProductoServiceImpl productoService;

    @Test
    @DisplayName("crear: guarda el producto y retorna la respuesta")
    void crear_guardaProducto() {
        // Arrange
        ProductoRequest req = ProductoRequest.builder()
                .nombre("Teclado").precio(BigDecimal.TEN).stock(5).build();
        when(productoMapper.toEntity(req)).thenReturn(new Producto());
        when(productoRepository.save(any(Producto.class))).thenAnswer(i -> i.getArgument(0));
        when(productoMapper.toResponse(any(Producto.class)))
                .thenReturn(ProductoResponse.builder().id(1L).nombre("Teclado").build());

        // Act
        ProductoResponse res = productoService.crear(req);

        // Assert
        assertThat(res.getNombre()).isEqualTo("Teclado");
        verify(productoRepository).save(any(Producto.class));
    }

    @Test
    @DisplayName("listar: retorna todos los productos mapeados")
    void listar_retornaProductos() {
        // Arrange
        when(productoRepository.findAll()).thenReturn(List.of(new Producto(), new Producto()));
        when(productoMapper.toResponse(any(Producto.class)))
                .thenReturn(ProductoResponse.builder().build());

        // Act
        List<ProductoResponse> res = productoService.listar();

        // Assert
        assertThat(res).hasSize(2);
    }
}
