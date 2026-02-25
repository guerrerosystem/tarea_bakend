package com.ventas.post.api.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Empresa {

    @Id
    private String idEmpresa;

    @Column(nullable = false, unique = true, length = 11)
    private String ruc;

    @Column(nullable = false, length = 100)
    private String razonSocial;

    @Column(length = 100)
    private String nombreComercial;

    @Column(length = 150)
    private String direccion;

    @Column(length = 15)
    private String telefono;

    @Column(length = 100)
    private String email;

    @Column(length = 100)
    private String representanteLegal;

    @Column
    private Boolean estado = true;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime fechaRegistro;

    private Integer llaves;
    @Column(name = "id_padre")
    private Integer idpadre;
    @PrePersist
    public void generarId() {
        if (this.idEmpresa == null) {
            this.idEmpresa = UUID.randomUUID().toString().replace("-", "").toUpperCase();
        }
    }
}
