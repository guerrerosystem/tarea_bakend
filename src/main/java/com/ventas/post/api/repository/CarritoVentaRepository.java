package com.ventas.post.api.repository;


import com.ventas.post.api.model.CarritoVenta;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CarritoVentaRepository extends JpaRepository<CarritoVenta, String> {
    Optional<CarritoVenta> findByIdUsuario(String idUsuario);

    void deleteByIdUsuario(String idUsuario);
}
