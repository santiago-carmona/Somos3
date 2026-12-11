package com.somos3.controller;

import com.somos3.service.ProductoService;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class IndexController {

    private static final List<String> DESTACADOS = List.of(
            "/img/camisas/camisa-02.jpg",
            "/img/tops/top-01.jpg",
            "/img/bodys/body-03.jpg",
            "/img/jeans/jean-04.jpg");

    private final ProductoService productoService;

    public IndexController(ProductoService productoService) {
        this.productoService = productoService;
    }

    @GetMapping("/")
    public String cargarPaginaInicio(Model model) {
        var activos = productoService.getProductos(true).stream()
                .filter(p -> p.getCategoria().isEstado())
                .filter(p -> p.getExistenciasTotal() > 0)
                .toList();

        var destacados = DESTACADOS.stream()
                .map(ruta -> activos.stream()
                        .filter(p -> ruta.equals(p.getRutaImagen()))
                        .findFirst())
                .flatMap(Optional::stream)
                .toList();

        model.addAttribute("productos", destacados);
        return "index";
    }
}