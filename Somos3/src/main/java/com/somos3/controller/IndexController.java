package com.somos3.controller;

import com.somos3.domain.Producto;
import com.somos3.service.CategoriaService;
import com.somos3.service.ProductoService;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;


@Controller
public class IndexController {

    private static final int POR_SECCION = 4;

    private final ProductoService productoService;
    private final CategoriaService categoriaService;

    public IndexController(ProductoService productoService, CategoriaService categoriaService) {
        this.productoService = productoService;
        this.categoriaService = categoriaService;
    }

    @GetMapping("/")
    public String cargarPaginaInicio(Model model) {
        List<Producto> activos = productoService.getProductos(true).stream()
                .filter(p -> p.getCategoria().isEstado())
                .toList();

        model.addAttribute("categorias", categoriaService.getCategorias(true));
        model.addAttribute("ofertas", activos.stream().filter(Producto::isEnOferta).limit(POR_SECCION).toList());
        model.addAttribute("nuevos", conEtiqueta(activos, Producto.ETIQUETA_NUEVO));
        model.addAttribute("temporada", conEtiqueta(activos, Producto.ETIQUETA_TEMPORADA));
        model.addAttribute("productos", activos.stream().limit(POR_SECCION).toList());
        return "index";
    }

    private List<Producto> conEtiqueta(List<Producto> productos, String etiqueta) {
        return productos.stream()
                .filter(p -> etiqueta.equals(p.getEtiqueta()))
                .limit(POR_SECCION)
                .toList();
    }
}