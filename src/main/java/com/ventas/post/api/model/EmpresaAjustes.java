package com.ventas.post.api.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "empresa_ajustes")
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class EmpresaAjustes {

    @Id
    private String id;

    @Column(name = "id_empresa", nullable = false, unique = true)
    private String idEmpresa;

    // 👇 MISMO NOMBRE QUE EL FRONT
    @Column(name = "id_cliente_defecto")
    private String idClientePorDefecto;

    @Column(name = "id_usuario_venta_defecto")
    private String idUsuarioVentaRapida;

    @Column(name = "id_almacen_defecto")
    private String idAlmacenDefecto;

    @Column(name = "id_facturador_defecto")
    private String idFacturadorDefecto;

    // 👇 MISMO NOMBRE QUE EL FRONT
    @Column(name = "id_metodo_pago_defecto")
    private String idMetodoPagoPorDefecto;

    @Column(name = "id_impuesto_defecto")
    private String idImpuestos;

    @Column(name = "simbolo_moneda", length = 10)
    private String simboloMoneda;

    @Column(name = "fecha_registro", columnDefinition = "DATETIME DEFAULT CURRENT_TIMESTAMP")
    private LocalDateTime fechaRegistro;

    @PrePersist
    public void generarId() {
        if (this.id == null || this.id.isEmpty()) {
            this.id = UUID.randomUUID()
                    .toString()
                    .replace("-", "")
                    .toUpperCase();
        }
        if (this.fechaRegistro == null) {
            this.fechaRegistro = LocalDateTime.now();
        }
    }
}

