package com.ventas.post.api.repository;


import com.ventas.post.api.model.CarritoTemporalCompra;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CarritoTemporalCompraRepository extends JpaRepository<CarritoTemporalCompra, String> {
    List<CarritoTemporalCompra> findByIdUsuario(String idUsuario);
    Optional<CarritoTemporalCompra> findByIdUsuarioAndIdProducto(String idUsuario, String idProducto);


}