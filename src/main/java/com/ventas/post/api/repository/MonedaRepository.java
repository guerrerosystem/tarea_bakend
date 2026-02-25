package com.ventas.post.api.repository;

import com.ventas.post.api.model.Moneda;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface MonedaRepository extends JpaRepository<Moneda, String> {
    Moneda findByEstadoTrue();


}