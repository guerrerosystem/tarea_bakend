package com.ventas.post.api.service;

import com.ventas.post.api.model.Almacen;
import com.ventas.post.api.model.Caja;
import com.ventas.post.api.model.Dto.CajaAdminDTO;
import com.ventas.post.api.model.Empresa;
import com.ventas.post.api.model.Usuarios;
import com.ventas.post.api.repository.CajaRepository;
import com.ventas.post.api.repository.CompraRepository;
import com.ventas.post.api.repository.VentaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CajaService {

    private final CajaRepository cajaRepo;
    private final UsuarioService usuarioService;
    private final VentaRepository ventaRepo;
    private final CompraRepository ingresoRepo;
    private final EmpresaService empresaService;
    private final AlmacenService almacenService;


    public Caja abrirCaja(BigDecimal montoApertura) {
        Usuarios usuario = usuarioService.obtenerPersonalAutenticado();
        String idUsuario = usuario.getId();
        String idEmpresa = usuario.getIdEmpresa();
        String idAlmacen = usuario.getIdAlmacen(); // <- Lo obtenemos directamente

        // Verificamos si ya tiene una caja abierta
        Optional<Caja> cajaExistente = cajaRepo.findByIdUsuarioAndIdEmpresaAndEstado(idUsuario, idEmpresa, "abierta");
        if (cajaExistente.isPresent()) {
            throw new RuntimeException("Ya ti" +
                    "enes una caja abierta.");
        }

        // Crear nueva caja
        Caja nuevaCaja = Caja.builder()
                .idUsuario(idUsuario)
                .idAlmacen(idAlmacen)
                .idEmpresa(idEmpresa)
                .fechaApertura(LocalDateTime.now())
                .montoApertura(montoApertura)
                .totalVentas(BigDecimal.ZERO)
                .totalIngresos(BigDecimal.ZERO)
                .totalEgresos(BigDecimal.ZERO)
                .estado("ABIERTA")
                .build();

        return cajaRepo.save(nuevaCaja);
    }
    @Transactional
    public Caja cerrarCaja(BigDecimal montoCierre, String observaciones) {
        Usuarios usuario = usuarioService.obtenerPersonalAutenticado();
        String idUsuario = usuario.getId();
        String idEmpresa = usuario.getIdEmpresa();

        Caja caja = cajaRepo.findByIdUsuarioAndIdEmpresaAndEstado(idUsuario, idEmpresa, "ABIERTA")
                .orElseThrow(() -> new RuntimeException("No tienes una caja ABIERTA actualmente."));

        // Lógica de cálculo final, opcionalmente podrías obtener estos datos de otras tablas
        caja.setMontoCierre(montoCierre);
        caja.setFechaCierre(LocalDateTime.now());
        caja.setEstado("CERRADA");
        caja.setObservaciones(observaciones);

        // Aquí podrías sumar ventas, ingresos, egresos, si las tienes registradas
        // caja.setTotalVentas(...);
        // caja.setTotalIngresos(...);
        // caja.setTotalEgresos(...);

        return cajaRepo.save(caja);
    }



    public List<Caja> listarMisCajas() {
        Usuarios usuario = usuarioService.obtenerPersonalAutenticado();

        return cajaRepo
                .findByIdUsuarioAndIdEmpresaOrderByFechaAperturaDesc(
                        usuario.getId(),
                        usuario.getIdEmpresa()
                );
    }
    public List<CajaAdminDTO> listarCajasAdmin() {

        Usuarios admin = usuarioService.obtenerPersonalAutenticado();
        String idEmpresa = admin.getIdEmpresa();

        List<Caja> cajas = cajaRepo.findByIdEmpresaOrderByFechaAperturaDesc(idEmpresa);

        return cajas.stream().map(caja -> {

            Usuarios usuario = usuarioService.buscarPorId(caja.getIdUsuario());
            Empresa empresa = empresaService.buscarPorId(caja.getIdEmpresa());
            Almacen almacen = almacenService.buscarPorId(caja.getIdAlmacen());

            return new CajaAdminDTO(
                    caja.getId(),
                    empresa.getNombreComercial(),
                    usuario.getApellidos() + " " + usuario.getNombres(),
                    almacen.getNombre(),
                    caja.getFechaApertura(),
                    caja.getFechaCierre(),
                    caja.getMontoApertura(),
                    caja.getMontoCierre(),
                    caja.getTotalVentas(),
                    caja.getTotalIngresos(),
                    caja.getTotalEgresos(),
                    caja.getEstado()
            );
        }).toList();
    }



//
//    @Transactional
//    public Caja cerrarCaja(BigDecimal montoCierre, String observaciones) {
//        Usuarios usuario = usuarioService.obtenerPersonalAutenticado();
//        Long idUsuario = usuario.getId();
//        Long idEmpresa = usuario.getIdEmpresa();
//
//        Caja caja = cajaRepo.findByIdUsuarioAndIdEmpresaAndEstado(idUsuario, idEmpresa, "abierta")
//                .orElseThrow(() -> new RuntimeException("No tienes una caja abierta actualmente."));
//
//        LocalDateTime desde = caja.getFechaApertura();
//        LocalDateTime hasta = LocalDateTime.now();
//
//        // Cálculos
//        BigDecimal totalVentas = ventaRepo.totalVentasEnRango(idUsuario, idEmpresa, desde, hasta);
//        BigDecimal totalIngresos = ingresoRepo.totalIngresosEnRango(idUsuario, idEmpresa, desde, hasta);
//        BigDecimal totalEgresos = egresoRepo.totalEgresosEnRango(idUsuario, idEmpresa, desde, hasta);
//
//        caja.setFechaCierre(hasta);
//        caja.setMontoCierre(montoCierre);
//        caja.setTotalVentas(totalVentas);
//        caja.setTotalIngresos(totalIngresos);
//        caja.setTotalEgresos(totalEgresos);
//        caja.setObservaciones(observaciones);
//        caja.setEstado("cerrada");
//
//        return cajaRepo.save(caja);
//    }

}
