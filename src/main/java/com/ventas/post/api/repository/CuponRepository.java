package com.ventas.post.api.repository;



import com.ventas.post.api.model.Cupon;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CuponRepository extends JpaRepository<Cupon, String> {

    Optional<Cupon> findByCodigoAndActivoTrue(String codigo);

    List<Cupon> findByEmpresaIdEmpresa(String empresaId);

   // Optional<Cupon> findByCodigoAndEmpresaId(String codigo, String empresaId);
    Optional<Cupon> findByCodigoAndEmpresaIdEmpresa(String codigo, String idEmpresa);




}
