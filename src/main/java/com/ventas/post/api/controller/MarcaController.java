package com.ventas.post.api.controller;

import com.ventas.post.api.annotation.DisableOnDemo;
import com.ventas.post.api.model.Marca;
import com.ventas.post.api.service.MarcaService;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/marca")
@AllArgsConstructor
public class MarcaController {

    private final MarcaService marcaService;

    private Map<String, Object> buildResponse(boolean success, String message) {
        Map<String, Object> res = new HashMap<>();
        res.put("success", success);
        res.put("message", message);
        return res;
    }
    @DisableOnDemo
    @PostMapping
    public ResponseEntity<?> registrar(@RequestBody Marca marca) {
        marcaService.registrar(marca);
        return ResponseEntity.ok(buildResponse(true, "Marca registrada correctamente"));
    }

    @GetMapping
    public ResponseEntity<List<Marca>> listar() {
        return ResponseEntity.ok(marcaService.listar());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> obtenerPorId(@PathVariable String id) {
        return marcaService.obtenerPorId(id)
                .map(marca -> ResponseEntity.ok(marca))
                .orElseGet(() -> ResponseEntity.status(404).body((Marca) buildResponse(false, "Marca no encontrada")));
    }
    @DisableOnDemo
    @PutMapping("/{id}")
    public ResponseEntity<?> actualizar(@PathVariable String id, @RequestBody Marca marca) {
        Marca actualizada = marcaService.actualizar(id, marca);
        if (actualizada != null) {
            return ResponseEntity.ok(buildResponse(true, "Marca actualizada correctamente"));
        } else {
            return ResponseEntity.status(404).body(buildResponse(false, "Marca no encontrada"));
        }
    }
    @DisableOnDemo
    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminar(@PathVariable String id) {
        boolean eliminado = marcaService.eliminar(id);
        if (eliminado) {
            return ResponseEntity.ok(buildResponse(true, "Marca eliminada correctamente"));
        } else {
            return ResponseEntity.status(404).body(buildResponse(false, "Marca no encontrada"));
        }
    }
    }