package com.ventas.post.api.model;


import jakarta.persistence.*;
import jakarta.persistence.criteria.CriteriaBuilder;
import lombok.Data;

import java.util.UUID;

@Entity
@Data
public class GrupoCliente {

    @Id
    private String id;

    @Column(name = "nombre")
    private String nombre;

    @Column(name = "porcentaje")
    private Double porcentaje; // Ejemplo: 10.0 para 10%
    @Column(name = "id_empresa")
    private String idEmpresa;

    private Integer idPadre;

    @PrePersist
    public void generarId() {
        if (this.id == null || this.id.isEmpty()) {
            this.id = UUID.randomUUID().toString().replace("-", "").toUpperCase();
        }
    }
}
