package com.ventas.post.api.repository;

import com.ventas.post.api.model.Productos;
import com.ventas.post.api.model.Venta;
import lombok.extern.java.Log;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import javax.swing.*;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface ProductoRepository extends JpaRepository<Productos, String> {
    Optional<Productos> findByCodigo(String codigo);
    List<Productos> findByCodigoContainingIgnoreCaseOrNombreContainingIgnoreCase(String codigo, String nombre);
    List<Productos> findByIdEmpresa(String idEmpresa);
    long countByIdEmpresaAndCantidadLessThan(String idEmpresa, BigDecimal cantidad);

    List<Productos> findByIdEmpresaAndIdCategoria(String idEmpresa, String idCategoria);

    List<Productos> findByIdEmpresaAndIdMarca(String idEmpresa, String idMarca);

   // List<Productos> findByIdEmpresaAndDestacadoTrue(String idEmpresa);
   List<Productos> findByIdEmpresaAndDestacado(
           String idEmpresa,
           Boolean destacado
   );

    Optional<Productos> findByCodigoAndIdEmpresa(String codigo, String idEmpresa);

    Optional<Productos> findByNombreAndIdEmpresa(String nombre, String idEmpresa);







}