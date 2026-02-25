package com.ventas.post.api.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.UUID;

@Entity
@Table(name = "carrito_temporal_compra")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CarritoTemporalCompra {

    @Id
    private String id;

    @Column(name = "id_usuario", nullable = false)
    private String idUsuario;

    @Column(name = "id_producto", nullable = false)
    private String idProducto;

    // ✅ Cambiar de Integer a BigDecimal para permitir decimales (ej. 1.5 kg)
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal cantidad;

    // ✅ Cambiar de Double a BigDecimal para evitar errores de precisión
    @Column(name = "precio_unitario", nullable = false, precision = 10, scale = 2)
    private BigDecimal precioUnitario;

    @Column(name = "fecha_agregado")
    private LocalDateTime fechaAgregado = LocalDateTime.now();

    @PrePersist
    public void generarId() {
        if (this.id == null || this.id.isEmpty()) {
            this.id = UUID.randomUUID().toString().replace("-", "").toUpperCase();
        }
    }
}
