package com.ventas.post.api.repository;

import com.ventas.post.api.model.Cliente;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;


import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
public interface ClienteRepository extends JpaRepository<Cliente, String> {
    // Puedes agregar métodos personalizados si los necesitas
    List<Cliente> findByIdEmpresa(String idEmpresa);

    @Query("""
        SELECT c FROM Cliente c
        WHERE c.idEmpresa = :idEmpresa
          AND c.activo = true
          AND (
            LOWER(c.nombres) LIKE LOWER(CONCAT('%', :filtro, '%'))
            OR LOWER(c.apellidos) LIKE LOWER(CONCAT('%', :filtro, '%'))
            OR c.dni LIKE CONCAT('%', :filtro, '%')
            OR c.ruc LIKE CONCAT('%', :filtro, '%')
          )
        ORDER BY c.nombres
    """)
    Page<Cliente> buscarPorEmpresa(
            @Param("idEmpresa") String idEmpresa,
            @Param("filtro") String filtro,
            Pageable pageable
    );
    Optional<Cliente> findByIdAndIdEmpresa(String id, String idEmpresa);
}