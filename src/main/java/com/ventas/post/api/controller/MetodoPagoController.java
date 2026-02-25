package com.ventas.post.api.controller;

import com.ventas.post.api.annotation.DisableOnDemo;
import com.ventas.post.api.model.MetodoPago;
import com.ventas.post.api.service.MetodoPagoService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/metodopago")
public class MetodoPagoController {

    private final MetodoPagoService service;

    public MetodoPagoController(MetodoPagoService service) {
        this.service = service;
    }

    @GetMapping
    public List<MetodoPago> listar() {
        return service.listarTodos();
    }

    @GetMapping("/empresa/{idEmpresa}")
    public List<MetodoPago> listarPorEmpresa(@PathVariable String idEmpresa) {
        return service.listarPorEmpresa(idEmpresa);
    }
    @DisableOnDemo
    @PostMapping
    public MetodoPago registrar(@RequestBody MetodoPago metodoPago) {
        return service.guardar(metodoPago);
    }
    @DisableOnDemo

    @PutMapping("/{id}")
    public MetodoPago actualizar(@PathVariable String id, @RequestBody MetodoPago nuevo) {
        return service.obtenerPorId(id).map(actual -> {
            actual.setNombre(nuevo.getNombre());
            actual.setDescripcion(nuevo.getDescripcion());
            actual.setEstado(nuevo.getEstado());
            actual.setIdEmpresa(nuevo.getIdEmpresa());
            return service.guardar(actual);
        }).orElseThrow(() -> new RuntimeException("Método de pago no encontrado"));
    }

    @DisableOnDemo
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> eliminar(@PathVariable String id) {
        service.eliminar(id);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "El método de pago fue eliminado correctamente.");

        return ResponseEntity.ok(response); // HTTP 200
    }

}
