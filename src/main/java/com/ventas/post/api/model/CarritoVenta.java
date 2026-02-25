package com.ventas.post.api.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "carrito_venta")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CarritoVenta {

    @Id
    private String id;

    private String idUsuario;

    private String idCaja;

    private BigDecimal subtotal;

    private BigDecimal descuento;

    private BigDecimal impuesto;

    private BigDecimal total;

    private String idCupon;

    private String idEmpresa;

    private LocalDateTime fechaCreacion;

    @PrePersist
    public void generarId() {
        if (this.id == null || this.id.isEmpty()) {
            this.id = UUID.randomUUID().toString().replace("-", "").toUpperCase();
        }
    }
}
