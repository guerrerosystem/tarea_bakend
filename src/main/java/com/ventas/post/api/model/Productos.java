package com.ventas.post.api.model;

import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;
import java.util.UUID;

@Entity
@Data
public class Productos {
    @Id
    private String id;
    private String nombre;
    private String codigo;
    private String tipo;
    @Column( name = "simbologia_codigo_barras",columnDefinition = "LONGTEXT")
    private String simbologiaCodigoBarras;
    private String idMarca;
    private String idCategoria;
    private String idUnidad;
    private String idUnidadCompra;
    private String idUnidadVenta;
    @Column(precision = 10, scale = 2)
    private BigDecimal costo;
    @Column(precision = 10, scale = 2)
    private BigDecimal precio;
    @Column(precision = 10, scale = 2)
    private BigDecimal cantidad;
    @Column(name = "cantidad_alerta", precision = 10, scale = 2)
    private BigDecimal cantidadAlerta;
    private Boolean promocion;
    @Column(name = "precio_promocion", precision = 10, scale = 2)
    private BigDecimal precioPromocion;

    private Date fechaInicio;
    private Date ultimaFecha;

    private String metodoImpuesto;

    private String imagen;
    private String archivo;

    private Boolean esVariante;
    private Boolean esLote;
    private Boolean esPrecioDiferencial;
    private Boolean destacado;

    private String listaProductos;
    private String listaCantidades;
    private String listaPrecios;
    private String detallesProducto;

    private Boolean estaActivo;
    private Date creadoEn;

    @Column(name = "id_empresa")
    private String idEmpresa;

    @Column(name = "id_impuesto")
    private String idImpuesto;

    private Integer idPadre;

    @PrePersist
    public void generarId() {
        if (this.id == null || this.id.isEmpty()) {
            this.id = UUID.randomUUID().toString().replace("-", "").toUpperCase();
        }
    }

}