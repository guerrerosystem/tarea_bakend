package com.ventas.post.api.controller;


import com.ventas.post.api.annotation.DisableOnDemo;
import com.ventas.post.api.model.Proveedor;
import com.ventas.post.api.service.ProveedorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/admin/proveedores")
@CrossOrigin
public class ProveedorController {

    @Autowired
    private ProveedorService service;

    @GetMapping
    public List<Proveedor> listar() {
        return service.listar();
    }


    @DisableOnDemo
    @PostMapping
    public Map<String, Object> registrar(@RequestBody Proveedor proveedor) {
        service.registrar(proveedor);
        return Map.of("success", true, "message", "Proveedor registrado correctamente");
    }

    @DisableOnDemo
    @PutMapping("/{id}")
    public ResponseEntity<Proveedor> actualizarProveedor(@PathVariable String id, @RequestBody Proveedor proveedor) {
        Proveedor actualizado = service.actualizarProveedor(id, proveedor);
        return ResponseEntity.ok(actualizado);
    }

    @DisableOnDemo
    @DeleteMapping("/{id}")
    public Map<String, Object> eliminar(@PathVariable String id) {
        return service.eliminar(id)
                ? Map.of("success", true, "message", "Proveedor eliminado correctamente")
                : Map.of("success", false, "message", "No se encontró el proveedor para eliminar");
    }
}
