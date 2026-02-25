package com.ventas.post.api.model;


import jakarta.persistence.*;
import lombok.Data;

import java.util.UUID;

@Entity
@Data
public class Proveedor {

    @Id
    private String id;

    private String nombre;

    private String imagen; // Puedes guardar como URL o base64

    @Column(name = "nombre_empresa")
    private String nombreEmpresa;

    private String ruc;
    private String email;
    private String telefono;
    private String direccion;
    private String ciudad;
    private Boolean estado;

    @Column(name = "codigo_postal")
    private String codigoPostal;

    private String pais;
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
