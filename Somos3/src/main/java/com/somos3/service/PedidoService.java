/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.somos3.service;

import com.somos3.domain.LineaCarrito;
import com.somos3.domain.Pedido;
import com.somos3.domain.PedidoDetalle;
import com.somos3.domain.Producto;
import com.somos3.domain.ProductoTalla;
import com.somos3.domain.Usuario;
import com.somos3.exception.NegocioException;
import com.somos3.repository.PedidoDetalleRepository;
import com.somos3.repository.PedidoRepository;
import com.somos3.repository.ProductoTallaRepository;
import com.somos3.repository.UsuarioRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 *
 * @author santi
 */

@Service
public class PedidoService {

    public static final String ESTADO_PENDIENTE = "Pendiente";

    public static final String PAGO_EFECTIVO = "EFECTIVO";
    public static final String PAGO_TARJETA = "TARJETA";
    public static final List<String> METODOS_PAGO = List.of(PAGO_EFECTIVO, PAGO_TARJETA);

    private final PedidoRepository pedidoRepository;
    private final PedidoDetalleRepository detalleRepository;
    private final ProductoTallaRepository tallaRepository;
    private final UsuarioRepository usuarioRepository;
    private final EnvioService envioService;

    public PedidoService(PedidoRepository pedidoRepository,
                         PedidoDetalleRepository detalleRepository,
                         ProductoTallaRepository tallaRepository,
                         UsuarioRepository usuarioRepository,
                         EnvioService envioService) {
        this.pedidoRepository = pedidoRepository;
        this.detalleRepository = detalleRepository;
        this.tallaRepository = tallaRepository;
        this.usuarioRepository = usuarioRepository;
        this.envioService = envioService;
    }

    // Todo en una sola transacción: si algo falla (ej. sin existencias), no se guarda nada
    @Transactional
    public Pedido confirmarPedido(List<LineaCarrito> lineas, String correo, String metodoPago) {
        if (lineas == null || lineas.isEmpty()) {
            throw new NegocioException("carrito.error.vacio");
        }
        String metodo = metodoPago == null ? "" : metodoPago.trim().toUpperCase(Locale.ROOT);
        if (!METODOS_PAGO.contains(metodo)) {
            throw new NegocioException("carrito.error.metodoPago");
        }
        Usuario usuario = usuarioRepository.findByCorreo(correo)
                .orElseThrow(() -> new NegocioException("carrito.error.usuario"));

        Pedido pedido = new Pedido();
        pedido.setUsuario(usuario);
        pedido.setFechaPedido(LocalDateTime.now());
        pedido.setEstado(ESTADO_PENDIENTE);
        pedido.setMetodoPago(metodo);

        BigDecimal subtotal = BigDecimal.ZERO;
        for (LineaCarrito linea : lineas) {
            // Se bloquea primero la fila de la talla para leer las existencias 
            ProductoTalla pt = tallaRepository
                    .buscarParaActualizar(linea.getIdProducto(), linea.getTalla())
                    .orElseThrow(() -> new NegocioException("carrito.error.noDisponible"));
            Producto producto = pt.getProducto();

            if (!producto.isEstado() || !producto.getCategoria().isEstado()) {
                throw new NegocioException("carrito.error.noDisponible");
            }
            if (linea.getCantidad() > pt.getExistencias()) {
                throw new NegocioException("carrito.error.existencias",
                        producto.getNombre() + " (" + pt.getTalla() + ")",
                        String.valueOf(pt.getExistencias()));
            }

            // Descuenta el stock de esa talla
            pt.setExistencias(pt.getExistencias() - linea.getCantidad());
            tallaRepository.save(pt);

            // Se guarda el precio actual de la BD
            PedidoDetalle detalle = new PedidoDetalle();
            detalle.setPedido(pedido);
            detalle.setProducto(producto);
            detalle.setTalla(pt.getTalla());
            detalle.setCantidad(linea.getCantidad());
            detalle.setPrecioUnitario(producto.getPrecioActual());
            pedido.getDetalles().add(detalle);

            subtotal = subtotal.add(detalle.getSubtotal());
        }
        BigDecimal envio = envioService.calcular(subtotal);
        pedido.setSubtotal(subtotal);
        pedido.setCostoEnvio(envio);
        pedido.setTotal(subtotal.add(envio));
        return pedidoRepository.save(pedido);
    }

    @Transactional(readOnly = true)
    public List<Pedido> listarPedidosDeUsuario(String correo) {
        return pedidoRepository.findByUsuarioCorreoOrderByFechaPedidoDesc(correo);
    }

    @Transactional(readOnly = true)
    public Optional<Pedido> buscarPedidoDeUsuario(Integer idPedido, String correo) {
        return pedidoRepository.buscarConDetallePorUsuario(idPedido, correo);
    }

    @Transactional(readOnly = true)
    public List<Pedido> listarTodos() {
        return pedidoRepository.findAllByOrderByFechaPedidoDesc();
    }

    @Transactional(readOnly = true)
    public Optional<Pedido> buscarPedido(Integer idPedido) {
        return pedidoRepository.buscarConDetalle(idPedido);
    }

    @Transactional(readOnly = true)
    public List<Object[]> reporteVentasPorProducto() {
        return detalleRepository.reporteVentasPorProducto();
    }
}
