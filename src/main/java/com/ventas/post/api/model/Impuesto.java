package com.ventas.post.api.model;


import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Data
public class Impuesto {
    @Id
    private String id;

    @Column(name = "nombre")
    private String nombre;

    @Column(name = "tarifa", precision = 5, scale = 2, nullable = false)
    private BigDecimal porcentaje;

    @Column(name = "id_empresa")
    private String idEmpresa;

    private Integer idPadre;

    private LocalDateTime fechaRegistro;

    @PrePersist
    public void generarId() {
        if (this.id == null || this.id.isEmpty()) {
            this.id = UUID.randomUUID().toString().replace("-", "").toUpperCase();
        }
    }
}
