package com.ventas.post.api.model;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "detalle_venta")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DetalleVenta {

    @Id
    private String id;

    @ManyToOne
    @JoinColumn(name = "id_venta", nullable = false)
    private Venta venta;

    @Column(name = "id_producto", nullable = false)
    private String idProducto;


    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal cantidad;


    @Column(name = "precio_unitario", nullable = false, precision = 10, scale = 2)
    private BigDecimal precioUnitario;


    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal subtotal;


    @Column(precision = 10, scale = 2)
    private BigDecimal impuesto;


    @Column(precision = 5, scale = 2)
    private BigDecimal porcentajeImpuesto;

    @PrePersist
    public void generarId() {
        if (this.id == null || this.id.isEmpty()) {
            this.id = UUID.randomUUID().toString().replace("-", "").toUpperCase();
        }
    }

}
