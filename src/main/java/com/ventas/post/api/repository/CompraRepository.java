package com.ventas.post.api.repository;


import com.ventas.post.api.model.Compra;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CompraRepository extends JpaRepository<Compra, String> {
    List<Compra> findByIdEmpresa(String idEmpresa);

}