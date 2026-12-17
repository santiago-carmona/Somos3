/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.somos3.controller;

import com.somos3.domain.LineaCarrito;
import com.somos3.domain.Pedido;
import com.somos3.exception.NegocioException;
import com.somos3.service.CarritoService;
import com.somos3.service.PedidoService;
import jakarta.servlet.http.HttpSession;
import java.math.BigDecimal;
import java.security.Principal;
import java.util.List;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 *
 * @author santi
 */

@Controller
@RequestMapping("/carrito")
public class CarritoController {

    private final CarritoService carritoService;
    private final PedidoService pedidoService;
    private final MessageSource messageSource;

    public CarritoController(CarritoService carritoService, PedidoService pedidoService,
                             MessageSource messageSource) {
        this.carritoService = carritoService;
        this.pedidoService = pedidoService;
        this.messageSource = messageSource;
    }

    @GetMapping("/ver")
    public String ver(HttpSession sesion, Model model) {
        List<LineaCarrito> lineas = carritoService.obtenerLineas(sesion);
        BigDecimal subtotal = carritoService.calcularSubtotal(lineas);
        BigDecimal envio = carritoService.calcularEnvio(lineas);
        model.addAttribute("lineas", lineas);
        model.addAttribute("subtotal", subtotal);
        model.addAttribute("envio", envio);
        model.addAttribute("total", subtotal.add(envio));
        return "carrito/ver";
    }

    @PostMapping("/agregar")
    public String agregar(@RequestParam Integer idProducto,
                          @RequestParam(required = false) String talla,
                          @RequestParam(defaultValue = "1") int cantidad,
                          HttpSession sesion, RedirectAttributes flash) {
        try {
            carritoService.agregar(sesion, idProducto, talla, cantidad);
            flash.addFlashAttribute("todoOk", texto("carrito.agregado"));
        } catch (NegocioException e) {
            flash.addFlashAttribute("error", texto(e));
        }
        return "redirect:/catalogo/producto/" + idProducto;
    }

    @PostMapping("/cambiar")
    public String cambiar(@RequestParam Integer idProducto, @RequestParam String talla,
                          @RequestParam int cantidad,
                          HttpSession sesion, RedirectAttributes flash) {
        try {
            carritoService.cambiarCantidad(sesion, idProducto, talla, cantidad);
            flash.addFlashAttribute("todoOk", texto("carrito.actualizado"));
        } catch (NegocioException e) {
            flash.addFlashAttribute("error", texto(e));
        }
        return "redirect:/carrito/ver";
    }

    @PostMapping("/quitar")
    public String quitar(@RequestParam Integer idProducto, @RequestParam String talla, HttpSession sesion,
                         RedirectAttributes flash) {
        carritoService.quitar(sesion, idProducto, talla);
        flash.addFlashAttribute("todoOk", texto("carrito.quitado"));
        return "redirect:/carrito/ver";
    }

    @PostMapping("/confirmar")
    public String confirmar(@RequestParam(required = false) String metodoPago,
                            HttpSession sesion, Principal principal, RedirectAttributes flash) {
        try {
            Pedido pedido = pedidoService.confirmarPedido(
                    carritoService.obtenerLineas(sesion), principal.getName(), metodoPago);
            carritoService.vaciar(sesion);
            return "redirect:/pedidos/" + pedido.getIdPedido() + "/confirmacion";
        } catch (NegocioException e) {
            flash.addFlashAttribute("error", texto(e));
            return "redirect:/carrito/ver";
        }
    }

    private String texto(String clave, Object... args) {
        return messageSource.getMessage(clave, args, LocaleContextHolder.getLocale());
    }

    private String texto(NegocioException e) {
        return texto(e.getClave(), e.getArgs());
    }
}
