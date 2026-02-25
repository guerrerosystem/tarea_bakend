package com.ventas.post.api.controller;

import com.ventas.post.api.annotation.DisableOnDemo;
import com.ventas.post.api.model.Dto.EmpresaDTO;
import com.ventas.post.api.model.Empresa;
import com.ventas.post.api.service.EmpresaService;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/admin/empresas")
@AllArgsConstructor
public class EmpresaController {

    private final EmpresaService empresaService;

    @GetMapping("/listar")
    public ResponseEntity<List<Empresa>> listar() {
        return ResponseEntity.ok(empresaService.listar());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Empresa> obtenerPorId(@PathVariable String id) {
        return ResponseEntity.ok(empresaService.obtenerPorId(id));
    }
    @DisableOnDemo
    @PostMapping
    public ResponseEntity<Map<String, Object>> registrar(@RequestBody Empresa empresa) {
        Map<String, Object> response = new HashMap<>();
        try {
            Empresa nueva = empresaService.registrar(empresa);
            response.put("success", true);
            response.put("message", "Empresa registrada correctamente");
            response.put("data", nueva);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    @DisableOnDemo
    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> actualizar(@PathVariable String id, @RequestBody Empresa empresa) {
        Map<String, Object> response = new HashMap<>();
        try {
            Empresa actualizada = empresaService.actualizar(id, empresa);
            response.put("success", true);
            response.put("message", "Empresa actualizada correctamente");
            response.put("data", actualizada);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    @DisableOnDemo
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> eliminar(@PathVariable String id) {
        Map<String, Object> response = new HashMap<>();
        try {
            empresaService.eliminar(id);
            response.put("success", true);
            response.put("message", "Empresa eliminada correctamente");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @GetMapping("/listar_empresas")
    public List<EmpresaDTO> listarEmpresas() {
        return empresaService.listarEmpresas();
    }
}