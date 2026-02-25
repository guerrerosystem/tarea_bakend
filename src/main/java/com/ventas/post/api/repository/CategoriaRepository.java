package com.ventas.post.api.repository;

import com.ventas.post.api.model.Caja;
import com.ventas.post.api.model.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository

public interface CategoriaRepository extends JpaRepository<Categoria, String> {
    List<Categoria> findByIdEmpresa(String idEmpresa);
    Optional<Categoria> findByNombreAndIdEmpresa(String nombre, String idEmpresa);
    Optional<Categoria> findByNombreAndIdEmpresaAndIdNot(String nombre, String idEmpresa, String id);


}