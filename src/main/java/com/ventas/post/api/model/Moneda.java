package com.ventas.post.api.model;


import jakarta.persistence.*;
import lombok.Data;

import java.util.UUID;

@Entity
@Data
public class Moneda {
    @Id

    private String id;

    private String nombre;

    private String codigo;

    private String simbolo;     // Ej: "S/", "US$"

    @Column(name = "tipo_cambio")
    private Double tipoCambio;

    private Boolean estado;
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
