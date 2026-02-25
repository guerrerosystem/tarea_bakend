package com.ventas.post.api.repository;

import com.ventas.post.api.model.CarritoTemporal;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface CarritoTemporalRepository extends JpaRepository<CarritoTemporal, String> {
    List<CarritoTemporal> findByIdUsuario(String idUsuario);
    Optional<CarritoTemporal> findByIdUsuarioAndIdProducto(String idUsuario, String idProducto);
    // Para limpieza automática
    List<CarritoTemporal> findByFechaAgregadoBefore(LocalDateTime fechaLimite);

}