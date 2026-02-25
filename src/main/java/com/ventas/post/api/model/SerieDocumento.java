package com.ventas.post.api.model;


import jakarta.persistence.*;
import lombok.Data;

import java.util.UUID;

@Entity
@Table(name = "serie_documento")
@Data
public class SerieDocumento {

    @Id

    private String id;

    @Column(name = "tipo_documento", nullable = false)
    private String tipoDocumento;

    @Column(nullable = false)
    private String serie;

    @Column(name = "numero_actual", nullable = false)
    private Integer numeroActual = 0;

    @Column(name = "id_facturador", nullable = false)
    private String idFacturador;

    @Column(name = "id_empresa", nullable = false)
    private String idEmpresa;

    @PrePersist
    public void generarId() {
        if (this.id == null || this.id.isEmpty()) {
            this.id = UUID.randomUUID().toString().replace("-", "").toUpperCase();
        }
    }
}
