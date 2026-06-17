package com.examen.pedidos.controller;

import com.examen.pedidos.dto.request.ClienteRequest;
import com.examen.pedidos.dto.response.ClienteResponse;
import com.examen.pedidos.response.BaseResponse;
import com.examen.pedidos.service.ClienteService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/clientes")
@RequiredArgsConstructor
public class ClienteController {

    private final ClienteService clienteService;

    @PostMapping
    public ResponseEntity<BaseResponse<ClienteResponse>> crear(@Valid @RequestBody ClienteRequest request) {
        ClienteResponse response = clienteService.crear(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(BaseResponse.<ClienteResponse>builder()
                        .codigo(HttpStatus.CREATED.value())
                        .mensaje("Cliente creado correctamente")
                        .objeto(response)
                        .build());
    }

    @GetMapping("/{id}")
    public ResponseEntity<BaseResponse<ClienteResponse>> obtenerPorId(@PathVariable Long id) {
        ClienteResponse response = clienteService.obtenerPorId(id);
        return ResponseEntity.ok(BaseResponse.ok("Cliente encontrado", response));
    }
}
