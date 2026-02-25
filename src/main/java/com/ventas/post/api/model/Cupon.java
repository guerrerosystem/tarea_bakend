package com.ventas.post.api.model;

import com.ventas.post.api.model.emuns.TipoDescuento;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;


@Data
@Entity
@Table(name = "cupones")
public class Cupon  {
    @Id
    private String id;
    @Column(nullable = false, unique = true)
    private String codigo;

    @Column(nullable = false)
    private BigDecimal descuento;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 15)
    private TipoDescuento tipo; // FIJO | PORCENTAJE

    @Column(nullable = false)
    private Boolean activo;

    private LocalDateTime vencimiento;

    // 🔢 CONTROL DE USOS (CLAVE)
    @Column(nullable = false)
    private Integer maxUsos;      // Ej: 10 veces

    @Column(nullable = false)
    private Integer usosActuales; // inicia en 0

    // -------- RELACIONES --------
    @ManyToOne(optional = false)
    @JoinColumn(name = "empresa_id")
    private Empresa empresa;


@PrePersist
public void generarId() {
    if (this.id == null || this.id.isEmpty()) {
        this.id = UUID.randomUUID().toString().replace("-", "").toUpperCase();
    }
}
}