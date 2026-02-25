package com.ventas.post.api.controller;


import com.ventas.post.api.model.CarritoTemporalCompra;
import com.ventas.post.api.model.Dto.CarritoCompraDTO;
import com.ventas.post.api.service.CarritoTemporalCompraService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/compra/carrito")
public class CarritoCompraController {

    private final CarritoTemporalCompraService service;

    public CarritoCompraController(CarritoTemporalCompraService service) {
        this.service = service;
    }

    // Agregar un producto al carrito temporal
    @PostMapping("/agregar")
    public ResponseEntity<Map<String, Object>> agregarItem(@RequestBody CarritoTemporalCompra item) {
        Map<String, Object> response = new HashMap<>();
        try {
            CarritoTemporalCompra agregado = service.agregarItem(item);
            response.put("message", "Item agregado al carrito correctamente");
            response.put("data", agregado); // si deseas retornar el item agregado
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            response.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }
    }


    // Listar productos del carrito temporal por usuario
    @GetMapping("/listar")
    public List<CarritoCompraDTO> listarItemsConProducto() {
        return service.listarItemsPorUsuarioDTO();
    }


    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminarItem(@PathVariable String id) {
        try {
            service.eliminarItem(id);
            return ResponseEntity.ok().body(Map.of("success", true, "message", "Ítem eliminado"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("success", false, "message", "Error al eliminar ítem"));
        }
    }

    @DeleteMapping("/cancelar")
    public ResponseEntity<Map<String, Object>> cancelarVenta() {
        try {
            service.cancelarCompra();
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Venta cancelada y carrito vaciado correctamente.");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Error al cancelar la venta: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @PutMapping("/actualizar-cantidad/{id}")
    public ResponseEntity<?> actualizarCantidad(@PathVariable String id, @RequestBody Map<String, Object> payload) {
        try {
            BigDecimal nuevaCantidad = new BigDecimal(payload.get("cantidad").toString());
            CarritoTemporalCompra actualizado = service.actualizarCantidad(id, nuevaCantidad);

            Map<String, Object> response = new HashMap<>();
            response.put("mensaje", "Cantidad actualizada correctamente");

            return ResponseEntity.ok(response);

        } catch (RuntimeException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("mensaje", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        }
    }

}
