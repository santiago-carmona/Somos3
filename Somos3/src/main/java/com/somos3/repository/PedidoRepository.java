/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.somos3.repository;

import com.somos3.domain.Pedido;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 *
 * @author santi
 */

@Repository
public interface PedidoRepository extends JpaRepository<Pedido, Integer> {

    List<Pedido> findByUsuarioCorreoOrderByFechaPedidoDesc(String correo);

    List<Pedido> findAllByOrderByFechaPedidoDesc();

    @Query("SELECT p FROM Pedido p "
            + "LEFT JOIN FETCH p.detalles d "
            + "LEFT JOIN FETCH d.producto "
            + "WHERE p.idPedido = :idPedido AND p.usuario.correo = :correo")
    Optional<Pedido> buscarConDetallePorUsuario(@Param("idPedido") Integer idPedido,
                                                @Param("correo") String correo);

    @Query("SELECT p FROM Pedido p "
            + "LEFT JOIN FETCH p.detalles d "
            + "LEFT JOIN FETCH d.producto "
            + "WHERE p.idPedido = :idPedido")
    Optional<Pedido> buscarConDetalle(@Param("idPedido") Integer idPedido);
}
