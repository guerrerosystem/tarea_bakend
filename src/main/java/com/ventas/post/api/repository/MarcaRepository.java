package com.ventas.post.api.repository;

import com.ventas.post.api.model.Impuesto;
import com.ventas.post.api.model.Marca;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MarcaRepository extends JpaRepository<Marca, String> {
    List<Marca> findByIdEmpresa(String idEmpresa);


}