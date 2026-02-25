package com.ventas.post.api.repository;

import com.ventas.post.api.model.Almacen;
import com.ventas.post.api.model.Caja;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CajaRepository extends JpaRepository<Caja, String> {
    Optional<Caja> findByIdUsuarioAndIdEmpresaAndEstado(String idUsuario, String idEmpresa, String estado);
    List<Caja> findByIdEmpresa(String idEmpresa);
    List<Caja> findByIdUsuarioAndIdEmpresaOrderByFechaAperturaDesc(
            String idUsuario,
            String idEmpresa
    );

    List<Caja> findByIdEmpresaOrderByFechaAperturaDesc(String idEmpresa);

}