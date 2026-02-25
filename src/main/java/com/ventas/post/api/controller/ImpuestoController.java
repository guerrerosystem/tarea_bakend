package com.ventas.post.api.controller;

import com.ventas.post.api.model.Categoria;
import com.ventas.post.api.model.Impuesto;
import com.ventas.post.api.service.ImpuestoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/admin/impuestos")
@CrossOrigin
public class ImpuestoController {

    @Autowired
    private ImpuestoService impuestoService;



    @GetMapping
    public List<Impuesto> listar() {
        return impuestoService.listar();
    }


    @GetMapping("/{id}")
    public Map<String, Object> obtenerPorId(@PathVariable String id) {
        return impuestoService.obtenerPorId(id)
                .<Map<String, Object>>map(impuesto -> Map.of("success", true, "message", impuesto))
                .orElse(Map.of("success", false, "message", "Impuesto no encontrado"));
    }

    @PostMapping
    public Map<String, Object> registrar(@RequestBody Impuesto impuesto) {
        impuestoService.registrar(impuesto);
        return Map.of("success", true, "message", "Impuesto registrado correctamente");
    }

    @PutMapping
    public Map<String, Object> actualizar(@RequestBody Impuesto impuesto) {
        impuestoService.actualizar(impuesto);
        return Map.of("success", true, "message", "Impuesto actualizado correctamente");
    }

    @DeleteMapping("/{id}")
    public Map<String, Object> eliminar(@PathVariable String id) {
        boolean eliminado = impuestoService.eliminar(id);
        return eliminado
                ? Map.of("success", true, "message", "Impuesto eliminado correctamente")
                : Map.of("success", false, "message", "No se encontró el impuesto para eliminar");
    }
}
