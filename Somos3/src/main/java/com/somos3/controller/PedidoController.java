/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.somos3.controller;

import com.somos3.domain.Pedido;
import com.somos3.service.PedidoService;
import java.security.Principal;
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
@RequestMapping("/pedidos")
public class PedidoController {

    private final PedidoService pedidoService;
    private final MessageSource messageSource;

    public PedidoController(PedidoService pedidoService, MessageSource messageSource) {
        this.pedidoService = pedidoService;
        this.messageSource = messageSource;
    }

    @GetMapping
    public String misPedidos(Principal principal, Model model) {
        model.addAttribute("pedidos", pedidoService.listarPedidosDeUsuario(principal.getName()));
        return "pedidos/listado";
    }

    @GetMapping("/{idPedido}")
    public String detalle(@PathVariable Integer idPedido, Principal principal,
                          Model model, RedirectAttributes flash) {
        // Solo encuentra el pedido si es de este usuario
        Optional<Pedido> pedido = pedidoService.buscarPedidoDeUsuario(idPedido, principal.getName());
        if (pedido.isEmpty()) {
            flash.addFlashAttribute("error",
                    messageSource.getMessage("pedido.noEncontrado", null, LocaleContextHolder.getLocale()));
            return "redirect:/pedidos";
        }
        model.addAttribute("pedido", pedido.get());
        model.addAttribute("volverUrl", "/pedidos");
        return "pedidos/detalle";
    }

    // Pantalla de "Pedido confirmado" (después de comprar)
    @GetMapping("/{idPedido}/confirmacion")
    public String confirmacion(@PathVariable Integer idPedido, Principal principal,
                               Model model, RedirectAttributes flash) {
        Optional<Pedido> pedido = pedidoService.buscarPedidoDeUsuario(idPedido, principal.getName());
        if (pedido.isEmpty()) {
            flash.addFlashAttribute("error",
                    messageSource.getMessage("pedido.noEncontrado", null, LocaleContextHolder.getLocale()));
            return "redirect:/pedidos";
        }
        model.addAttribute("pedido", pedido.get());
        return "pedidos/confirmacion";
    }
}
