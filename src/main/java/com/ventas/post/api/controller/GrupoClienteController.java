package com.ventas.post.api.controller;


import com.ventas.post.api.model.GrupoCliente;
import com.ventas.post.api.service.GrupoClienteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/admin/grupos-clientes")
@CrossOrigin
public class GrupoClienteController {

    @Autowired
    private GrupoClienteService service;

    @GetMapping
    public Map<String, Object> listar() {
        return Map.of("success", true, "message", service.listar());
    }

    @GetMapping("/{id}")
    public Map<String, Object> obtenerPorId(@PathVariable String id) {
        return service.obtenerPorId(id)
                .<Map<String, Object>>map(gc -> Map.of("success", true, "message", gc))
                .orElse(Map.of("success", false, "message", "Grupo no encontrado"));
    }

    @PostMapping
    public Map<String, Object> registrar(@RequestBody GrupoCliente grupo) {
        service.registrar(grupo);
        return Map.of("success", true, "message", "Grupo registrado correctamente");
    }

    @PutMapping
    public Map<String, Object> actualizar(@RequestBody GrupoCliente grupo) {
        service.actualizar(grupo);
        return Map.of("success", true, "message", "Grupo actualizado correctamente");
    }

    @DeleteMapping("/{id}")
    public Map<String, Object> eliminar(@PathVariable String id) {
        return service.eliminar(id)
                ? Map.of("success", true, "message", "Grupo eliminado correctamente")
                : Map.of("success", false, "message", "No se encontró el grupo para eliminar");
    }
}
