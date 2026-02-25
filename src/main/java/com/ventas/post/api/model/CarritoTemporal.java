package com.ventas.post.api.model;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "carrito_temporal")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CarritoTemporal {

    @Id
    private String id;

    @Column(name = "id_usuario", nullable = false)
    private String idUsuario;

    @Column(name = "id_producto", nullable = false)
    private String idProducto;


    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal cantidad;


    @Column(name = "precio_unitario", nullable = false, precision = 10, scale = 2)
    private BigDecimal precioUnitario;

    @Column(name = "id_caja", nullable = false)
    private String idCaja;

    @Column(name = "fecha_agregado")
    private LocalDateTime fechaAgregado = LocalDateTime.now();

//    @ManyToOne
//    @JoinColumn(name = "cupon_id")
//    private Cupon cupon;


    @PrePersist
    public void generarId() {
        if (this.id == null || this.id.isEmpty()) {
            this.id = UUID.randomUUID().toString().replace("-", "").toUpperCase();
        }
    }
}
