package com.ventas.post.api.repository;


import com.ventas.post.api.model.Dto.VentaMensualDTO;
import com.ventas.post.api.model.Venta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface VentaRepository extends JpaRepository<Venta, String> {
    List<Venta> findByIdEmpresaOrderByIdDesc(String idEmpresa);
    List<Venta> findByIdEmpresa(String idEmpresa);
    @Query(value = """
        SELECT 
            EXTRACT(YEAR FROM v.fecha_venta) AS anio,
            EXTRACT(MONTH FROM v.fecha_venta) AS mes,
            COALESCE(SUM(v.total), 0) AS total_ventas
        FROM venta v
        WHERE v.id_empresa = :idEmpresa
          AND EXTRACT(YEAR FROM v.fecha_venta) BETWEEN :anioAnterior AND :anioActual
          AND v.anulada = false
        GROUP BY EXTRACT(YEAR FROM v.fecha_venta), EXTRACT(MONTH FROM v.fecha_venta)
        ORDER BY anio, mes
    """, nativeQuery = true)
    List<Object[]> obtenerVentasMensualesNativo(
            @Param("idEmpresa") String idEmpresa,
            @Param("anioAnterior") int anioAnterior,
            @Param("anioActual") int anioActual
    );

    List<Venta> findByIdEmpresaAndIdCajaAndAnuladaFalse(String idEmpresa, String idCaja);




}