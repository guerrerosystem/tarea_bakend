package com.ventas.post.api.controller;

import com.ventas.post.api.model.Caja;
import com.ventas.post.api.model.Dto.AbrirCajaRequest;
import com.ventas.post.api.model.Dto.CajaAdminDTO;
import com.ventas.post.api.model.Dto.CerrarCajaRequest;
import com.ventas.post.api.model.Usuarios;
import com.ventas.post.api.repository.CajaRepository;
import com.ventas.post.api.service.CajaService;
import com.ventas.post.api.service.UsuarioService;
import com.ventas.post.api.service.VentaService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/admin/caja")
@RequiredArgsConstructor
public class CajaController {

    private final CajaService cajaService;
    private final UsuarioService usuarioService;
    private final CajaRepository cajaRepo;
    private final VentaService ventaService;


    @PostMapping("/abrir")
    public ResponseEntity<?> abrirCaja(@RequestBody AbrirCajaRequest request) {
        try {
            Caja caja = cajaService.abrirCaja(request.getMontoApertura());
            return ResponseEntity.ok(Map.of("success", true, "message", "Caja abierta correctamente", "data", caja));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    @PostMapping("/cerrar")
    public ResponseEntity<?> cerrarCaja(@RequestBody CerrarCajaRequest request) {
        try {
            Caja cajaCerrada = cajaService.cerrarCaja(
                    request.getMontoCierre(),
                    request.getObservaciones()
            );

            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Caja cerrada correctamente",
                    "data", cajaCerrada
            ));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", e.getMessage()
            ));
        }
    }


    @GetMapping("/mis-cajas")
    public List<Caja> misCajas() {
        return cajaService.listarMisCajas();
    }


    @GetMapping("/listar_cajas_empresa")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<CajaAdminDTO>> listarCajasAdmin() {

        List<CajaAdminDTO> cajas = cajaService.listarCajasAdmin();
        return ResponseEntity.ok(cajas);
    }

    @GetMapping("/estado")
    public ResponseEntity<?> verificarEstadoCaja() {
        Usuarios usuario = usuarioService.obtenerPersonalAutenticado();
        String idUsuario = usuario.getId();
        String idEmpresa = usuario.getIdEmpresa();

        Optional<Caja> cajaAbierta = cajaRepo.findByIdUsuarioAndIdEmpresaAndEstado(idUsuario, idEmpresa, "ABIERTA");

        return cajaAbierta.<ResponseEntity<?>>map(caja -> ResponseEntity.ok(Map.of(
                "success", true,
                "tieneCajaAbierta", true,
                "mensaje", "Tienes una caja abierta",
                "idCaja", caja.getId()
        ))).orElseGet(() -> ResponseEntity.ok(Map.of(
                "success", true,
                "tieneCajaAbierta", false,
                "mensaje", "No tienes caja abierta"
        )));
    }

    @GetMapping("/{idCaja}/resumen-ventas")
    public ResponseEntity<Map<String, BigDecimal>> obtenerResumenVentasPorCaja(
            @PathVariable String idCaja
    ) {
        Map<String, BigDecimal> resumen = ventaService.resumenVentasPorMetodo(idCaja);
        return ResponseEntity.ok(resumen);
    }
}
