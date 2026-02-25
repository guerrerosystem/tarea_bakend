package com.ventas.post.api.model;


import jakarta.persistence.*;
import lombok.Data;

import java.util.UUID;

@Entity
@Data
@Table(name = "metodo_pago")
public class MetodoPago {

    @Id

    private String id;

    private String nombre;

    private String descripcion;

    private Boolean estado = true;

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
