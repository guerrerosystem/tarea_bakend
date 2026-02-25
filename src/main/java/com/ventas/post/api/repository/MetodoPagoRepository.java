package com.ventas.post.api.repository;


import com.ventas.post.api.model.MetodoPago;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface MetodoPagoRepository extends JpaRepository<MetodoPago, String> {
    List<MetodoPago> findByIdEmpresa(String idEmpresa);
    Optional<MetodoPago> findByIdAndIdEmpresa(String id, String idEmpresa);


}
