/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.somos3.service;

import com.somos3.domain.LineaCarrito;
import com.somos3.domain.Producto;
import com.somos3.domain.ProductoTalla;
import com.somos3.exception.NegocioException;
import com.somos3.repository.ProductoRepository;
import com.somos3.repository.ProductoTallaRepository;
import jakarta.servlet.http.HttpSession;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;

/**
 *
 * @author santi
 */

@Service
public class CarritoService {

    public static final String ATRIBUTO_SESION = "carritoSomos3";

    private final ProductoRepository productoRepository;
    private final ProductoTallaRepository tallaRepository;
    private final EnvioService envioService;

    public CarritoService(ProductoRepository productoRepository,
                          ProductoTallaRepository tallaRepository,
                          EnvioService envioService) {
        this.productoRepository = productoRepository;
        this.tallaRepository = tallaRepository;
        this.envioService = envioService;
    }

    @SuppressWarnings("unchecked")
    public List<LineaCarrito> obtenerLineas(HttpSession sesion) {
        List<LineaCarrito> lineas = (List<LineaCarrito>) sesion.getAttribute(ATRIBUTO_SESION);
        if (lineas == null) {
            lineas = new ArrayList<>();
            sesion.setAttribute(ATRIBUTO_SESION, lineas);
        }
        return lineas;
    }

    public void agregar(HttpSession sesion, Integer idProducto, String talla, int cantidad) {
        if (cantidad < 1) {
            throw new NegocioException("carrito.error.cantidad");
        }
        if (talla == null || talla.isBlank()) {
            throw new NegocioException("carrito.error.talla");
        }
        Producto producto = buscarDisponible(idProducto);
        ProductoTalla pt = buscarTalla(idProducto, talla.trim());
        List<LineaCarrito> lineas = obtenerLineas(sesion);
        LineaCarrito linea = buscarLinea(lineas, idProducto, pt.getTalla());

        int cantidadNueva = (linea == null ? 0 : linea.getCantidad()) + cantidad;
        validarExistencias(producto, pt, cantidadNueva);

        if (linea == null) {
            lineas.add(new LineaCarrito(producto.getIdProducto(), pt.getTalla(), producto.getNombre(),
                    producto.getPrecioActual(), producto.getRutaImagen(), cantidad));
        } else {
            linea.setCantidad(cantidadNueva);
            linea.setPrecioUnitario(producto.getPrecioActual()); // por si el precio u oferta cambió
        }
        sesion.setAttribute(ATRIBUTO_SESION, lineas);
    }

    public void cambiarCantidad(HttpSession sesion, Integer idProducto, String talla, int cantidad) {
        if (cantidad <= 0) {
            quitar(sesion, idProducto, talla);
            return;
        }
        List<LineaCarrito> lineas = obtenerLineas(sesion);
        LineaCarrito linea = buscarLinea(lineas, idProducto, talla);
        if (linea == null) {
            throw new NegocioException("carrito.error.noEnCarrito");
        }
        Producto producto = buscarDisponible(idProducto);
        validarExistencias(producto, buscarTalla(idProducto, linea.getTalla()), cantidad);
        linea.setCantidad(cantidad);
        linea.setPrecioUnitario(producto.getPrecioActual());
        sesion.setAttribute(ATRIBUTO_SESION, lineas);
    }

    public void quitar(HttpSession sesion, Integer idProducto, String talla) {
        List<LineaCarrito> lineas = obtenerLineas(sesion);
        lineas.removeIf(l -> l.getIdProducto().equals(idProducto) && l.getTalla().equalsIgnoreCase(talla));
        sesion.setAttribute(ATRIBUTO_SESION, lineas);
    }

    public void vaciar(HttpSession sesion) {
        sesion.removeAttribute(ATRIBUTO_SESION);
    }

    public BigDecimal calcularSubtotal(List<LineaCarrito> lineas) {
        return lineas.stream()
                .map(LineaCarrito::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal calcularEnvio(List<LineaCarrito> lineas) {
        return envioService.calcular(calcularSubtotal(lineas));
    }

    private LineaCarrito buscarLinea(List<LineaCarrito> lineas, Integer idProducto, String talla) {
        return lineas.stream()
                .filter(l -> l.getIdProducto().equals(idProducto) && l.getTalla().equalsIgnoreCase(talla))
                .findFirst()
                .orElse(null);
    }

    private Producto buscarDisponible(Integer idProducto) {
        Producto producto = productoRepository.findById(idProducto)
                .orElseThrow(() -> new NegocioException("carrito.error.noDisponible"));
        if (!producto.isEstado() || !producto.getCategoria().isEstado()) {
            throw new NegocioException("carrito.error.noDisponible");
        }
        return producto;
    }

    private ProductoTalla buscarTalla(Integer idProducto, String talla) {
        return tallaRepository.findByProducto_IdProductoAndTalla(idProducto, talla)
                .orElseThrow(() -> new NegocioException("carrito.error.noDisponible"));
    }

    private void validarExistencias(Producto producto, ProductoTalla pt, int cantidadSolicitada) {
        if (cantidadSolicitada > pt.getExistencias()) {
            throw new NegocioException("carrito.error.existencias",
                    producto.getNombre() + " (" + pt.getTalla() + ")", String.valueOf(pt.getExistencias()));
        }
    }
}
