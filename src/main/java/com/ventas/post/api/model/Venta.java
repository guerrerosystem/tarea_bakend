package com.ventas.post.api.model;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "venta")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Venta {

    @Id
    private String id;
    @PrePersist
    public void generarId() {
        if (this.id == null || this.id.isEmpty()) {
            this.id = UUID.randomUUID().toString().replace("-", "").toUpperCase();
        }
    }

    @Column(name = "id_usuario", nullable = false)
    private String idUsuario;

    @Column(name = "id_cliente")
    private String idCliente;


    @Column(name = "id_caja", nullable = false)
    private String idCaja;

    @Column(name = "fecha_venta")
    private LocalDateTime fechaVenta = LocalDateTime.now();

    @Column(name = "tipo_documento", length = 20)
    private String tipoDocumento; // ej: "boleta" o "factura"

    @Column(name = "serie", length = 10)
    private String serie; // ej: "B001", "F001"

    @Column(name = "numero_documento", length = 8)
    private String numeroDocumento; // ej: "00000001"

    @Column(nullable = false)
    private BigDecimal total;

    @Column(name = "descuento_total")
    private BigDecimal descuentoTotal;

    @Column(name = "pago_cliente")
    private BigDecimal clientePago;

    @Column(name = "vuelto_cliente")
    private BigDecimal vuelto;

    @Column(name = "impuesto_total")
    private BigDecimal impuestoTotal;

    @Column(name = "id_cupon")
    private String  idCupon;

    @Column(nullable = false)
    private Boolean anulada = false;

    @Column(columnDefinition = "TEXT")
    private String observacion;

    @Column(name = "id_empresa")
    private String idEmpresa;

    @Column(name = "id_facturador")
    private String idFacturdor;

    @Column(name = "id_metodo_pago")
    private String idMetodoPago;

    @OneToMany(mappedBy = "venta", cascade = CascadeType.ALL)
    private List<DetalleVenta> detalles;


}
