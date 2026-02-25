package com.ventas.post.api.controller;

import com.ventas.post.api.model.CarritoTemporalCompra;
import com.ventas.post.api.model.Compra;

import com.ventas.post.api.model.Dto.CompraDTO;
import com.ventas.post.api.model.Dto.CompraDetalleDTO;
import com.ventas.post.api.service.CompraService;
import com.ventas.post.api.service.VentaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/compras")
public class CompraController {

    @Autowired
    private CompraService compraService;





    @PostMapping
    public ResponseEntity<Map<String, Object>> registrarVenta(
            @RequestParam(required = true) String idProveedor,
            @RequestParam(required = true) String idAlmacen,
            @RequestParam(required = false) String observacion,
            @RequestParam(required = true) String metodoPago,
            @RequestParam(required = true) BigDecimal pagoCliente,
            @RequestParam(required = true) BigDecimal vueltoCliente

    ) {

        Map<String, Object> response = new HashMap<>();

        try {
            compraService.registrarCompra(idProveedor,idAlmacen, observacion, metodoPago,pagoCliente,vueltoCliente);
            response.put("success", true);
            response.put("message", "compra registrada correctamente");

            return ResponseEntity.ok(response);

        } catch (RuntimeException e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);

        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Error interno al registrar la venta");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @GetMapping("/detalle/{idCompra}")
    public ResponseEntity<CompraDetalleDTO> obtenerDetalleCompra(@PathVariable String idCompra) {
        CompraDetalleDTO detalle = compraService.obtenerDetalleCompraPorId(idCompra);
        return ResponseEntity.ok(detalle);
    }


    /*   @GetMapping
    public ResponseEntity<List<VentaPlanoDTO>> listarVentas() {
        return ResponseEntity.ok(ventaService.listarVentasPlanas());
    }
*/
    @GetMapping("/listar")
    public List<CompraDTO> listarVendidos() {
        return compraService.listarVentasDTO();
    }

   /* @GetMapping("/detalle/{idVenta}")
    public ResponseEntity<VentaDetalleDTO> obtenerDetalleVenta(@PathVariable Long idVenta) {
        VentaDetalleDTO detalle = compraService.obtenerDetalleVentaPorId(idVenta);
        return ResponseEntity.ok(detalle);
    }*/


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

            compraService.anularCompra(id, motivo);
            response.put("success", true);
            response.put("message", "Venta anulada correctamente.");
            return ResponseEntity.ok(response);

        } catch (RuntimeException e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

}
