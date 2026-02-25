package com.ventas.post.api.repository;


import com.ventas.post.api.model.Almacen;
import com.ventas.post.api.model.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AlmacenRepository extends JpaRepository<Almacen, String> {
    List<Almacen> findByIdEmpresa(String idEmpresa);
}
