package com.examen.pedidos.repository;

import com.examen.pedidos.entity.Pedido;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {

    /** Lista los pedidos de un cliente. @EntityGraph evita el problema N+1 al traer los detalles. */
    @EntityGraph(attributePaths = "detalles")
    List<Pedido> findByClienteId(Long clienteId);
}
