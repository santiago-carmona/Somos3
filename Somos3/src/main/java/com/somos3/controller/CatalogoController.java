package com.somos3.controller;

import com.somos3.domain.Categoria;
import com.somos3.domain.Producto;
import com.somos3.service.CategoriaService;
import com.somos3.service.ProductoService;
import java.util.Optional;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/catalogo")
public class CatalogoController {

    private final CategoriaService categoriaService;
    private final ProductoService productoService;

    public CatalogoController(CategoriaService categoriaService, ProductoService productoService) {
        this.categoriaService = categoriaService;
        this.productoService = productoService;
    }

    // Catálogo general, donde todos los productos estan activos 
    @GetMapping({"", "/", "/listado"})
    public String listado(@RequestParam(required = false) String filtro, Model model) {
        var productos = productoService.getProductos(true).stream()
                .filter(p -> p.getCategoria().isEstado());
        String tituloClave = "catalogo.titulo";
        if ("ofertas".equals(filtro)) {
            productos = productos.filter(Producto::isEnOferta);
            tituloClave = "index.ofertas";
        } else if ("nuevo".equals(filtro)) {
            productos = productos.filter(p -> Producto.ETIQUETA_NUEVO.equals(p.getEtiqueta()));
            tituloClave = "index.nuevo";
        } else if ("temporada".equals(filtro)) {
            productos = productos.filter(p -> Producto.ETIQUETA_TEMPORADA.equals(p.getEtiqueta()));
            tituloClave = "index.temporada";
        }
        model.addAttribute("productos", productos.toList());
        model.addAttribute("tituloClave", tituloClave);
        return "catalogo/listado";
    }

    // Pantalla con las categorías con su imagen
    @GetMapping("/categorias")
    public String categorias(Model model) {
        model.addAttribute("categorias", categoriaService.getCategorias(true));
        return "catalogo/categorias";
    }

    // Productos de una sola categoría
    @GetMapping("/categoria/{idCategoria}")
    public String porCategoria(@PathVariable("idCategoria") Integer idCategoria, Model model) {
        Optional<Categoria> categoria = categoriaService.getCategoria(idCategoria);
        if (categoria.isEmpty() || !categoria.get().isEstado()) {
            return "redirect:/catalogo/categorias";
        }
        model.addAttribute("categoria", categoria.get());
        model.addAttribute("productos", productoService.getProductosPorCategoria(idCategoria));
        return "catalogo/categoria";
    }

    // Pantalla de un producto
    @GetMapping("/producto/{idProducto}")
    public String detalleProducto(@PathVariable("idProducto") Integer idProducto, Model model) {
        Optional<Producto> producto = productoService.getProducto(idProducto);
        if (producto.isEmpty() || !producto.get().isEstado()
                || !producto.get().getCategoria().isEstado()) {
            return "redirect:/catalogo/listado";
        }
        model.addAttribute("producto", producto.get());
        return "catalogo/producto";
    }
}
