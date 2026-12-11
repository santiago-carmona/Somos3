/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.somos3.repository;

import com.somos3.domain.ProductoTalla;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 *
 * @author santi
 */

@Repository
public interface ProductoTallaRepository extends JpaRepository<ProductoTalla, Integer> {

    Optional<ProductoTalla> findByProducto_IdProductoAndTalla(Integer idProducto, String talla);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT t FROM ProductoTalla t WHERE t.producto.idProducto = :idProducto AND t.talla = :talla")
    Optional<ProductoTalla> buscarParaActualizar(@Param("idProducto") Integer idProducto,
                                                 @Param("talla") String talla);
}
