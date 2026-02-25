package com.ventas.post.api.repository;

import com.ventas.post.api.model.Proveedor;
import com.ventas.post.api.model.Venta;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProveedorRepository extends JpaRepository<Proveedor, String> {
    List<Proveedor> findByIdEmpresa(String idEmpresa);
}
