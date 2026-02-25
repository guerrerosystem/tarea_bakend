package com.ventas.post.api.controller;

import com.ventas.post.api.model.Dto.*;
import com.ventas.post.api.model.Venta;
import com.ventas.post.api.service.VentaService;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/venta")
public class VentaController {
    @Autowired
    private  VentaService ventaService;



//    @PostMapping
//    public ResponseEntity<Map<String, Object>> registrarVenta(
//            @RequestParam String idCliente,
//            @RequestParam(required = false) String observacion,
//            @RequestParam String metodoPago,
//            @RequestParam(required = false) BigDecimal pagoCliente,
//            @RequestParam BigDecimal vueltoCliente
//    ) {
//
//        Map<String, Object> response = new HashMap<>();
//
//        try {
//            String idVenta = ventaService.registrarVenta(
//                    idCliente,
//                    observacion,
//                    metodoPago,
//                    pagoCliente,
//                    vueltoCliente
//            );
//
//            response.put("success", true);
//            response.put("message", "Venta registrada correctamente");
//            response.put("idVenta", idVenta);
//
//            return ResponseEntity.ok(response);
//
//        } catch (RuntimeException e) {
//            response.put("success", false);
//            response.put("message", e.getMessage());
//            return ResponseEntity.badRequest().body(response);
//
//        } catch (Exception e) {
//            response.put("success", false);
//            response.put("message", "Error interno al registrar la venta");
//            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
//        }
//    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> registrarVenta(
            @RequestParam String idCliente,
            @RequestParam(required = false) String observacion,
            @RequestParam String metodoPago,
            @RequestParam(required = false) BigDecimal pagoCliente,
            @RequestParam BigDecimal vueltoCliente
    ) {

        Map<String, Object> response = new HashMap<>();

        try {

            // ✅ RECIBIMOS EL ID
            String idVenta = ventaService.registrarVenta(
                    idCliente,
                    observacion,
                    metodoPago,
                    pagoCliente,
                    vueltoCliente
            );

            response.put("success", true);
            response.put("message", "Venta registrada correctamente");
            response.put("idVenta", idVenta);

            return ResponseEntity.ok(response);

        } catch (RuntimeException e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);

        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Error interno al registrar la venta");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }



    @GetMapping
    public ResponseEntity<List<VentaPlanoDTO>> listarVentas() {
        return ResponseEntity.ok(ventaService.listarVentasPlanas());
    }

    @GetMapping("/listar")
    public ResponseEntity<?> listarVendidos() {
        return ResponseEntity.ok(ventaService.listarVentasDTO());
    }


    @GetMapping("/listar_ventas_pendientes")
    public List<VentaDTO> listar_ventas_pendientes() {
        return ventaService.listarVentasConPagosPendientesDTO();
    }

    @GetMapping("/detalle/{idVenta}")
    public ResponseEntity<VentaDetalleDTO> obtenerDetalleVenta(@PathVariable String idVenta) {
        VentaDetalleDTO detalle = ventaService.obtenerDetalleVentaPorId(idVenta);
        return ResponseEntity.ok(detalle);
    }


    @PutMapping("/{id}/pago_vuleto")
    public ResponseEntity<Map<String, String>> actualizarClientePagoYVuelto(
            @PathVariable String id,
            @RequestBody ClientePagoVueltoDTO dto) {
        try {
            ventaService.actualizarClientePagoYVuelto(id, dto);
            return ResponseEntity.ok(Map.of("mensaje", "Pago actualizado correctamente"));
        } catch (EntityNotFoundException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("mensaje", ex.getMessage()));
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("mensaje", "Error inesperado al actualizar el pago"));
        }
    }

    @PutMapping("/{id}/anular")
    public ResponseEntity<Map<String, Object>> anularVenta(
            @PathVariable String id,
            @RequestBody Map<String, String> body
    ) {
        Map<String, Object> response = new HashMap<>();
        try {
            String motivo = body.get("motivo"); // Se espera {"motivo": "cliente se equivocó"}
            if (motivo == null || motivo.trim().isEmpty()) {
                response.put("success", false);
                response.put("message", "Debe ingresar un motivo para anular la venta.");
                return ResponseEntity.badRequest().body(response);
            }

            ventaService.anularVenta(id, motivo);
            response.put("success", true);
            response.put("message", "Venta anulada correctamente.");
            return ResponseEntity.ok(response);

        } catch (RuntimeException e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    @GetMapping("/dashboard")
    public ResponseEntity<DashboardVentaDTO> obtenerDashboard() {
        DashboardVentaDTO resumen = ventaService.obtenerResumenDashboard();
        return ResponseEntity.ok(resumen);
    }
    @GetMapping("/ventas-mensuales")
    public ResponseEntity<List<VentaMensualDTO>> obtenerVentasMensuales() {
        List<VentaMensualDTO> data = ventaService.obtenerComparativoVentasNativo();
        return ResponseEntity.ok(data);
    }



}

