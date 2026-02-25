package com.ventas.post.api.model;


import jakarta.persistence.*;
import lombok.Data;

import java.util.UUID;

@Entity
@Data
@Table(name = "clientes")
public class Cliente {

    @Id
    private String id;
    private String nombres;
    private String apellidos;
    private String dni;
    private String ruc;
    private String direccion;
    private String correo;
    private String telefono;

    @Column(name = "tipo_cliente")
    private String tipoCliente; // NATURAL o JURIDICO

    @Column(name = "id_empresa")
    private String idEmpresa;

    private Boolean activo = true;

    @Column(name = "fecha_registro", updatable = false)
    private java.time.LocalDateTime fechaRegistro = java.time.LocalDateTime.now();

    private Integer idPadre;

    @PrePersist
    public void generarId() {
        if (this.id == null || this.id.isEmpty()) {
            this.id = UUID.randomUUID().toString().replace("-", "").toUpperCase();
        }
    }
}
