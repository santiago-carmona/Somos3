/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.somos3.controller;

import com.somos3.domain.Pedido;
import com.somos3.service.PedidoService;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 *
 * @author santi
 */

@Controller
@RequestMapping("/admin/pedidos")
public class AdminPedidoController {

    private final PedidoService pedidoService;
    private final MessageSource messageSource;

    public AdminPedidoController(PedidoService pedidoService, MessageSource messageSource) {
        this.pedidoService = pedidoService;
        this.messageSource = messageSource;
    }

    @GetMapping
    public String listado(Model model) {
        List<Pedido> pedidos = pedidoService.listarTodos();
        BigDecimal montoTotal = pedidos.stream()
                .map(Pedido::getTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        model.addAttribute("pedidos", pedidos);
        model.addAttribute("totalPedidos", pedidos.size());
        model.addAttribute("montoTotal", montoTotal);
        return "admin/pedidos/listado";
    }

    @GetMapping("/reporte")
    public String reporte(Model model) {
        model.addAttribute("filas", pedidoService.reporteVentasPorProducto());
        return "admin/pedidos/reporte";
    }

    @GetMapping("/{idPedido}")
    public String detalle(@PathVariable Integer idPedido, Model model, RedirectAttributes flash) {
        Optional<Pedido> pedido = pedidoService.buscarPedido(idPedido);
        if (pedido.isEmpty()) {
            flash.addFlashAttribute("error",
                    messageSource.getMessage("pedido.noEncontrado", null, LocaleContextHolder.getLocale()));
            return "redirect:/admin/pedidos";
        }
        model.addAttribute("pedido", pedido.get());
        model.addAttribute("volverUrl", "/admin/pedidos");
        return "pedidos/detalle";
    }
}
