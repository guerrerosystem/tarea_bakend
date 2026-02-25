package com.ventas.post.api.repository;


import com.ventas.post.api.model.Facturador;
import com.ventas.post.api.model.Venta;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FacturadorRepository extends JpaRepository<Facturador, String> {
    List<Facturador> findByIdEmpresa(String idEmpresa);
}
