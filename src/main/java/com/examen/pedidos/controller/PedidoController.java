package com.examen.pedidos.controller;

import com.examen.pedidos.dto.request.PedidoRequest;
import com.examen.pedidos.dto.response.PedidoResponse;
import com.examen.pedidos.response.BaseResponse;
import com.examen.pedidos.service.PedidoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/pedidos")
@RequiredArgsConstructor
public class PedidoController {

    private final PedidoService pedidoService;

    @PostMapping
    public ResponseEntity<BaseResponse<PedidoResponse>> crear(@Valid @RequestBody PedidoRequest request) {
        PedidoResponse response = pedidoService.crear(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(BaseResponse.<PedidoResponse>builder()
                        .codigo(HttpStatus.CREATED.value())
                        .mensaje("Pedido creado correctamente")
                        .objeto(response)
                        .build());
    }

    @GetMapping("/{id}")
    public ResponseEntity<BaseResponse<PedidoResponse>> obtenerPorId(@PathVariable Long id) {
        PedidoResponse response = pedidoService.obtenerPorId(id);
        return ResponseEntity.ok(BaseResponse.ok("Pedido encontrado", response));
    }

    @GetMapping("/cliente/{clienteId}")
    public ResponseEntity<BaseResponse<List<PedidoResponse>>> listarPorCliente(@PathVariable Long clienteId) {
        List<PedidoResponse> pedidos = pedidoService.listarPorCliente(clienteId);
        return ResponseEntity.ok(BaseResponse.ok("Pedidos del cliente " + clienteId, pedidos));
    }
}
