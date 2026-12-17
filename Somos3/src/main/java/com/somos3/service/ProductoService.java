/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.somos3.service;

import com.somos3.domain.Producto;
import com.somos3.domain.ProductoTalla;
import com.somos3.exception.NegocioException;
import com.somos3.repository.CategoriaRepository;
import com.somos3.repository.ProductoRepository;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

/**
 *
 * @author santi
 */

@Service
public class ProductoService {

    private final ProductoRepository productoRepository;
    private final CategoriaRepository categoriaRepository;
    private final ImagenService imagenService;

    public ProductoService(ProductoRepository productoRepository,
                           CategoriaRepository categoriaRepository,
                           ImagenService imagenService) {
        this.productoRepository = productoRepository;
        this.categoriaRepository = categoriaRepository;
        this.imagenService = imagenService;
    }

    @Transactional(readOnly = true)
    public List<Producto> getProductos(boolean soloActivos) {
        if (soloActivos) {
            return productoRepository.findByEstadoTrue();
        }
        return productoRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<Producto> getProductosPorCategoria(Integer idCategoria) {
        return productoRepository.findByCategoria_IdCategoriaAndEstadoTrue(idCategoria);
    }

    @Transactional(readOnly = true)
    public Optional<Producto> getProducto(Integer idProducto) {
        return productoRepository.findById(idProducto);
    }

    @Transactional
    public void save(Producto formulario, MultipartFile imagenFile,
                     List<String> nombresTalla, List<Integer> existenciasTalla) {
        Producto producto;
        if (formulario.getIdProducto() != null) {
            producto = productoRepository.findById(formulario.getIdProducto())
                    .orElseThrow(() -> new IllegalArgumentException("El producto no existe."));
        } else {
            producto = new Producto();
        }
        producto.setNombre(formulario.getNombre());
        producto.setDescripcion(formulario.getDescripcion());
        producto.setPrecio(formulario.getPrecio());
        producto.setEstado(formulario.isEstado());

        BigDecimal oferta = formulario.getPrecioOferta();
        if (oferta != null && oferta.signum() <= 0) {
            oferta = null;
        }
        if (oferta != null && formulario.getPrecio() != null
                && oferta.compareTo(formulario.getPrecio()) >= 0) {
            throw new NegocioException("producto.error.oferta");
        }
        producto.setPrecioOferta(oferta);

        String etiqueta = formulario.getEtiqueta() == null
                ? "" : formulario.getEtiqueta().trim().toUpperCase(Locale.ROOT);
        producto.setEtiqueta(etiqueta.equals(Producto.ETIQUETA_NUEVO)
                || etiqueta.equals(Producto.ETIQUETA_TEMPORADA) ? etiqueta : null);
        if (formulario.getCategoria() == null || formulario.getCategoria().getIdCategoria() == null) {
            throw new IllegalArgumentException("La categoría es obligatoria.");
        }
        producto.setCategoria(categoriaRepository.getReferenceById(
                formulario.getCategoria().getIdCategoria()));

        sincronizarTallas(producto, nombresTalla, existenciasTalla);
        producto = productoRepository.save(producto);

        if (imagenFile != null && !imagenFile.isEmpty()) {
            try {
                String rutaImagen = imagenService.uploadImage(
                        imagenFile, "producto", producto.getIdProducto());
                producto.setRutaImagen(rutaImagen);
                productoRepository.save(producto);
            } catch (IOException e) {
                // si falla la subida, el registro queda guardado sin imagen nueva
            }
        }
    }

    private void sincronizarTallas(Producto producto, List<String> nombres, List<Integer> existencias) {
        Set<String> vistas = new HashSet<>();
        if (nombres != null) {
            for (int i = 0; i < nombres.size(); i++) {
                String nombre = nombres.get(i) == null ? "" : nombres.get(i).trim();
                if (nombre.isEmpty()) {
                    continue;
                }
                String clave = nombre.toLowerCase(Locale.ROOT);
                if (!vistas.add(clave)) {
                    continue; // talla repetida en el formulario, se conserva la primera
                }
                Integer valor = (existencias != null && i < existencias.size()) ? existencias.get(i) : null;
                int cantidad = valor == null ? 0 : Math.max(0, valor);

                ProductoTalla talla = producto.getTallas().stream()
                        .filter(t -> t.getTalla().toLowerCase(Locale.ROOT).equals(clave))
                        .findFirst()
                        .orElse(null);
                if (talla == null) {
                    talla = new ProductoTalla();
                    talla.setProducto(producto);
                    talla.setTalla(nombre.length() > 20 ? nombre.substring(0, 20) : nombre);
                    producto.getTallas().add(talla);
                }
                talla.setExistencias(cantidad);
            }
        }
        // orphanRemoval borra las tallas que el admin quitó
        producto.getTallas().removeIf(t -> !vistas.contains(t.getTalla().toLowerCase(Locale.ROOT)));
    }

    @Transactional
    public void delete(Integer idProducto) {
        if (!productoRepository.existsById(idProducto)) {
            throw new IllegalArgumentException("El producto con ID " + idProducto + " no existe.");
        }
        try {
            productoRepository.deleteById(idProducto);
            productoRepository.flush();
        } catch (DataIntegrityViolationException e) {
            throw new IllegalStateException("No se puede eliminar el producto. Tiene datos asociados.", e);
        }
    }
}
