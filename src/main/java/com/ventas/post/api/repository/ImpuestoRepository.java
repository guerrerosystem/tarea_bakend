package com.ventas.post.api.repository;


import com.ventas.post.api.model.Categoria;
import com.ventas.post.api.model.Impuesto;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ImpuestoRepository extends JpaRepository<Impuesto, String> {
    List<Impuesto> findByIdEmpresa(String idEmpresa);

}
