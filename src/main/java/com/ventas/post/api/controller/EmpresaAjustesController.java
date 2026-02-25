package com.ventas.post.api.controller;

import com.ventas.post.api.model.EmpresaAjustes;
import com.ventas.post.api.service.EmpresaAjustesService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/empresa-ajustes")
@RequiredArgsConstructor
public class EmpresaAjustesController {

    private final EmpresaAjustesService ajustesService;

    // ✅ Crear (solo 1 por empresa)
    @PostMapping
    public ResponseEntity<EmpresaAjustes> crear(
            @RequestBody EmpresaAjustes ajustes) {

        return ResponseEntity.ok(ajustesService.crear(ajustes));
    }

    // ✅ Obtener ajustes de la empresa logueada
    @GetMapping("/mi-empresa")
    public ResponseEntity<EmpresaAjustes> obtenerMiEmpresa() {

        return ResponseEntity.ok(
                ajustesService.obtenerPorEmpresa()
        );
    }

    // ✅ Actualizar
    @PutMapping("/{id}")
    public ResponseEntity<EmpresaAjustes> actualizar(
            @PathVariable String id,
            @RequestBody EmpresaAjustes ajustes) {

        return ResponseEntity.ok(
                ajustesService.actualizar(id, ajustes)
        );
    }

    // ✅ Eliminar
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable String id) {

        ajustesService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    // ⚠ Solo ADMIN del sistema
    @GetMapping
    public ResponseEntity<List<EmpresaAjustes>> listarTodos() {

        return ResponseEntity.ok(
                ajustesService.listarTodos()
        );
    }
}
