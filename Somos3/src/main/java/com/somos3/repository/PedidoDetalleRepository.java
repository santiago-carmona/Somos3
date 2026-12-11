/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.somos3.repository;

import com.somos3.domain.PedidoDetalle;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

/**
 *
 * @author santi
 */

@Repository
public interface PedidoDetalleRepository extends JpaRepository<PedidoDetalle, Integer> {

    @Query(nativeQuery = true, value
            = "SELECT p.nombre AS nombre, "
            + "SUM(d.cantidad) AS unidades, "
            + "SUM(d.cantidad * d.precio_unitario) AS monto "
            + "FROM PEDIDODETALLE d "
            + "JOIN PRODUCTO p ON p.id_producto = d.id_producto "
            + "GROUP BY p.id_producto, p.nombre "
            + "ORDER BY monto DESC")
    List<Object[]> reporteVentasPorProducto();
}
