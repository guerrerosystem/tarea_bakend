package com.ventas.post.api.repository;


import com.ventas.post.api.model.SerieDocumento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SerieDocumentoRepository extends JpaRepository<SerieDocumento, String> {
    Optional<SerieDocumento> findByTipoDocumentoAndIdFacturadorAndIdEmpresa(String tipoDocumento, String idFacturador, String idEmpresa);
}
