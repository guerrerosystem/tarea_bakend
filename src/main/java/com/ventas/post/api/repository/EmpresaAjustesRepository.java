package com.ventas.post.api.repository;

import com.ventas.post.api.model.EmpresaAjustes;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface EmpresaAjustesRepository
        extends JpaRepository<EmpresaAjustes, String> {

    Optional<EmpresaAjustes> findByIdEmpresa(String idEmpresa);

    boolean existsByIdEmpresa(String idEmpresa);
}
