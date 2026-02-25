package com.ventas.post.api.model;

import jakarta.persistence.*;
import lombok.Data;

import java.util.UUID;

@Entity
@Data
public class Almacen {
    @Id
    private String id;

    private String nombre;

    private String tipo;

    private String telefono;

    private String email;

    private String direccion;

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
