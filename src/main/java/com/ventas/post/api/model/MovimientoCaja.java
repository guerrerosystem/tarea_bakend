package com.ventas.post.api.model;


import lombok.*;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "movimiento_caja")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MovimientoCaja {

    @Id
    private String id;

    @Column(name = "id_caja", nullable = false)
    private String idCaja;

    @Column(name = "tipo_movimiento", length = 20, nullable = false)
    private String tipoMovimiento; // 'venta', 'ingreso', 'egreso'

    @Column(columnDefinition = "TEXT")
    private String descripcion;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal monto;

    @Column(name = "fecha_movimiento")
    private LocalDateTime fechaMovimiento;

    @Column(name = "id_usuario")
    private String idUsuario;

    @Column(name = "id_empresa")
    private String idEmpresa;

    @PrePersist
    public void generarId() {
        if (this.id == null || this.id.isEmpty()) {
            this.id = UUID.randomUUID().toString().replace("-", "").toUpperCase();
        }
    }
}
