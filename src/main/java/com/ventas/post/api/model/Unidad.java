package com.ventas.post.api.model;


import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "unidad")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Unidad {

    @Id

    private String id;

    @Column(nullable = false, length = 50)
    private String codigo;

    @Column(nullable = false, length = 100)
    private String nombre;

    @Column(name = "unidad_base")
    private String unidadBase;

    private String operador;

    @Column(name = "valor_operacion")
    private Double valorOperacion;

    @Column(name = "id_empresa")
    private String idEmpresa;

    private LocalDate fechaRegistro;

    @PrePersist
    public void generarId() {
        if (this.id == null || this.id.isEmpty()) {
            this.id = UUID.randomUUID().toString().replace("-", "").toUpperCase();
        }
    }

}
