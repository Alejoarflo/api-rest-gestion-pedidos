package com.examen.pedidos.service;

import com.examen.pedidos.dto.request.ClienteRequest;
import com.examen.pedidos.dto.response.ClienteResponse;
import com.examen.pedidos.entity.Cliente;
import com.examen.pedidos.exception.ClienteNotFoundException;
import com.examen.pedidos.mapper.ClienteMapper;
import com.examen.pedidos.repository.ClienteRepository;
import com.examen.pedidos.service.impl.ClienteServiceImpl;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ClienteServiceImplTest {

    @Mock private ClienteRepository clienteRepository;
    @Mock private ClienteMapper clienteMapper;
    @InjectMocks private ClienteServiceImpl clienteService;

    private ClienteRequest request() {
        return ClienteRequest.builder()
                .nombre("Juan").apellido("Perez")
                .dni("12345678").correo("juan@gmail.com").build();
    }

    @Test
    @DisplayName("crear: con datos validos guarda el cliente y asigna fechaRegistro")
    void crear_cuandoDatosValidos_guardaCliente() {
        // Arrange
        ClienteRequest req = request();
        when(clienteRepository.existsByDni("12345678")).thenReturn(false);
        when(clienteRepository.existsByCorreo("juan@gmail.com")).thenReturn(false);
        when(clienteMapper.toEntity(req)).thenReturn(Cliente.builder().dni("12345678").build());
        when(clienteRepository.save(any(Cliente.class))).thenAnswer(i -> i.getArgument(0));
        when(clienteMapper.toResponse(any(Cliente.class)))
                .thenReturn(ClienteResponse.builder().id(1L).build());

        // Act
        ClienteResponse res = clienteService.crear(req);

        // Assert
        assertThat(res).isNotNull();
        ArgumentCaptor<Cliente> captor = ArgumentCaptor.forClass(Cliente.class);
        verify(clienteRepository).save(captor.capture());
        assertThat(captor.getValue().getFechaRegistro()).isNotNull();
    }

    @Test
    @DisplayName("crear: cuando el dni ya existe lanza IllegalArgumentException y no guarda")
    void crear_cuandoDniDuplicado_lanzaExcepcion() {
        // Arrange
        ClienteRequest req = request();
        when(clienteRepository.existsByDni("12345678")).thenReturn(true);

        // Act + Assert
        assertThatThrownBy(() -> clienteService.crear(req))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("dni");
        verify(clienteRepository, never()).save(any());
    }

    @Test
    @DisplayName("obtenerPorId: cuando existe retorna el cliente")
    void obtenerPorId_cuandoExiste_retornaCliente() {
        // Arrange
        when(clienteRepository.findById(1L)).thenReturn(Optional.of(new Cliente()));
        when(clienteMapper.toResponse(any())).thenReturn(ClienteResponse.builder().id(1L).build());

        // Act
        ClienteResponse res = clienteService.obtenerPorId(1L);

        // Assert
        assertThat(res.getId()).isEqualTo(1L);
    }

    @Test
    @DisplayName("obtenerPorId: cuando no existe lanza ClienteNotFoundException")
    void obtenerPorId_cuandoNoExiste_lanzaExcepcion() {
        // Arrange
        when(clienteRepository.findById(99L)).thenReturn(Optional.empty());

        // Act + Assert
        assertThatThrownBy(() -> clienteService.obtenerPorId(99L))
                .isInstanceOf(ClienteNotFoundException.class);
    }
}
