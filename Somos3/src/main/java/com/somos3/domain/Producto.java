/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.somos3.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/**
 *
 * @author santi
 */

@Data
@Entity
@Table(name = "PRODUCTO")
public class Producto implements Serializable {

    private static final long serialVersionUID = 1L;

    public static final int UMBRAL_STOCK_BAJO = 5;
    public static final String ETIQUETA_NUEVO = "NUEVO";
    public static final String ETIQUETA_TEMPORADA = "TEMPORADA";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_producto")
    private Integer idProducto;

    @Column(nullable = false, length = 150)
    @NotBlank(message = "El nombre no puede estar vacío.")
    @Size(max = 150, message = "El nombre no puede tener más de 150 caracteres.")
    private String nombre;

    @Column(length = 500)
    @Size(max = 500, message = "La descripción no puede tener más de 500 caracteres.")
    private String descripcion;

    @Column(nullable = false, precision = 10, scale = 2)
    @NotNull(message = "El precio no puede estar vacío.")
    @DecimalMin(value = "0.01", message = "El precio debe ser mayor a 0.")
    private BigDecimal precio;

    @Column(name = "precio_oferta", precision = 10, scale = 2)
    @DecimalMin(value = "0.01", message = "El precio de oferta debe ser mayor a 0.")
    private BigDecimal precioOferta;

    @Column(length = 20)
    private String etiqueta;

    @Column(name = "ruta_imagen", length = 1024)
    private String rutaImagen;

    @Column(name = "estado")
    private boolean estado;

    @ManyToOne
    @JoinColumn(name = "id_categoria", nullable = false)
    private Categoria categoria;

    @OneToMany(mappedBy = "producto", cascade = CascadeType.ALL, orphanRemoval = true,
            fetch = FetchType.EAGER)
    @OrderBy("idProductoTalla ASC")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private List<ProductoTalla> tallas = new ArrayList<>();

    public boolean isEnOferta() {
        return precioOferta != null && precioOferta.signum() > 0 && precioOferta.compareTo(precio) < 0;
    }

    public BigDecimal getPrecioActual() {
        return isEnOferta() ? precioOferta : precio;
    }

    public int getPorcentajeDescuento() {
        if (!isEnOferta()) {
            return 0;
        }
        return precio.subtract(precioOferta).multiply(BigDecimal.valueOf(100))
                .divide(precio, 0, RoundingMode.HALF_UP).intValue();
    }

    public int getExistenciasTotal() {
        return tallas.stream().mapToInt(ProductoTalla::getExistencias).sum();
    }

    public int getMaxExistenciasPorTalla() {
        return tallas.stream().mapToInt(ProductoTalla::getExistencias).max().orElse(0);
    }

    public String getTallasTexto() {
        return tallas.stream().map(ProductoTalla::getTalla).collect(Collectors.joining(", "));
    }

    public String getNivelStock() {
        int total = getExistenciasTotal();
        if (total <= 0) {
            return "agotado";
        }
        return total <= UMBRAL_STOCK_BAJO ? "bajo" : "disponible";
    }
}