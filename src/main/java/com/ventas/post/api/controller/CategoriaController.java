package com.ventas.post.api.controller;

import com.ventas.post.api.annotation.DisableOnDemo;
import com.ventas.post.api.model.Categoria;
import com.ventas.post.api.service.CategoriaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/categorias")
public class CategoriaController {

    @Autowired
    private CategoriaService categoriaService;
    @DisableOnDemo
    @PostMapping
    public ResponseEntity<?> registrar(@RequestBody Categoria categoria) {
        try {
            Categoria nueva = categoriaService.registrar(categoria);
            return ResponseEntity.ok(nueva); // Si quieres devolver el objeto completo
        } catch (RuntimeException ex) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", ex.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    @DisableOnDemo
    @PutMapping("/{id}")
    public ResponseEntity<?> editar(@PathVariable String id, @RequestBody Categoria categoria) {
        try {
            Categoria actualizada = categoriaService.editar(id, categoria);
            return ResponseEntity.ok(actualizada); // También puedes devolver Map si quieres
        } catch (RuntimeException ex) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", ex.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    @DisableOnDemo
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> eliminar(@PathVariable String id) {
        categoriaService.eliminar(id);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Categoría eliminada correctamente");

        return ResponseEntity.ok(response);
    }


    @GetMapping
    public List<Categoria> listar() {
        return categoriaService.listar();
    }

    @GetMapping("/{id}")
    public Categoria obtenerPorId(@PathVariable String id) {
        return categoriaService.buscarPorId(id)
                .orElseThrow(() -> new RuntimeException("Categoría no encontrada"));
    }




}