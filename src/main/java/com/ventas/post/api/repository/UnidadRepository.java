package com.ventas.post.api.repository;


import com.ventas.post.api.model.MetodoPago;
import com.ventas.post.api.model.Unidad;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UnidadRepository extends JpaRepository<Unidad, String> {
    List<Unidad> findByIdEmpresa(String idEmpresa);

}
