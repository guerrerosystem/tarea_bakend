package com.ventas.post.api.controller;


import com.ventas.post.api.annotation.DisableOnDemo;
import com.ventas.post.api.model.Moneda;
import com.ventas.post.api.service.MonedaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/admin/monedas")
@CrossOrigin
public class MonedaController {

    @Autowired
    private MonedaService monedaService;

    @GetMapping
    public Map<String, Object> listar() {
        List<Moneda> lista = monedaService.listar();
        return Map.of("success", true, "message", lista);
    }

    @GetMapping("/{id}")
    public Map<String, Object> obtenerPorId(@PathVariable String id) {
        return monedaService.obtenerPorId(id)
                .<Map<String, Object>>map(moneda -> Map.of("success", true, "message", moneda))
                .orElse(Map.of("success", false, "message", "Moneda no encontrada"));
    }
    @DisableOnDemo
    @PostMapping
    public Map<String, Object> registrar(@RequestBody Moneda moneda) {
        monedaService.registrar(moneda);
        return Map.of("success", true, "message", "Moneda registrada correctamente");
    }
    @DisableOnDemo
    @PutMapping
    public Map<String, Object> actualizar(@RequestBody Moneda moneda) {
        monedaService.actualizar(moneda);
        return Map.of("success", true, "message", "Moneda actualizada correctamente");
    }
    @DisableOnDemo
    @DeleteMapping("/{id}")
    public Map<String, Object> eliminar(@PathVariable String id) {
        boolean eliminado = monedaService.eliminar(id);
        return eliminado
                ? Map.of("success", true, "message", "Moneda eliminada correctamente")
                : Map.of("success", false, "message", "No se encontró la moneda para eliminar");
    }
}
