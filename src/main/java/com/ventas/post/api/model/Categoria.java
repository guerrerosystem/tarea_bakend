package com.ventas.post.api.model;


import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Categoria {

    @Id
    private String id;

    private String nombre;

    private String imagen;

    private Long padreId;

    private LocalDateTime fechaRegistro;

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
