package com.ventas.post.api.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.UUID;

// Compra.java

@Entity
@Table(name = "compra")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Compra {


    @Id

    private String id;

    @Column(name = "id_usuario", nullable = false)
    private String idUsuario;

    @Column(name = "id_proveedor", nullable = false)
    private String idProveedor;

    @Column(name = "fecha_compra")
    private LocalDateTime fechaCompra = LocalDateTime.now();

    @Column(name = "tipo_documento")
    private String tipoDocumento;

    @Column(precision = 10, scale = 2)
    private BigDecimal cantidad;

    @Column
    private String serie;

    @Column(name = "numero_documento")
    private String numeroDocumento;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal total;

    @Column(name = "descuento_total", precision = 10, scale = 2)
    private BigDecimal descuentoTotal;

    @Column(name = "pago_cliente", precision = 10, scale = 2)
    private BigDecimal clientePago;

    @Column(name = "vuelto_cliente", precision = 10, scale = 2)
    private BigDecimal vuelto;

    @Column(name = "impuesto_total", precision = 10, scale = 2)
    private BigDecimal impuestoTotal;

    @Column(name = "id_cupon")
    private String idCupon;

    @Column(nullable = false)
    private Boolean anulada = false;

    @Column(columnDefinition = "TEXT")
    private String observacion;

    @Column(name = "id_empresa")
    private String idEmpresa;

    @Column(name = "id_facturador")
    private String idFacturador;

    @Column(name = "id_metodo_pago")
    private String idMetodoPago;

    @Column(name = "id_almacen")
    private String idAlmacen;

    private Integer idPadre;

    @OneToMany(mappedBy = "compra", cascade = CascadeType.ALL)
    private List<DetalleCompra> detalles;

    @PrePersist
    public void generarId() {
        if (this.id == null || this.id.isEmpty()) {
            this.id = UUID.randomUUID().toString().replace("-", "").toUpperCase();
        }
    }

}