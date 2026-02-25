package com.ventas.post.api.controller;


import com.ventas.post.api.annotation.DisableOnDemo;
import com.ventas.post.api.model.Almacen;
import com.ventas.post.api.model.Cliente;
import com.ventas.post.api.service.AlmacenService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/admin/almacenes")
@CrossOrigin
public class AlmacenController {

    @Autowired
    private AlmacenService almacenService;

    @GetMapping
    public List<Almacen> listar() {
        return almacenService.listar();
    }



    @DisableOnDemo
    @PostMapping
    public Map<String, Object> registrar(@RequestBody Almacen almacen) {
        almacenService.registrar(almacen);
        return Map.of("success", true, "message", "Almacén registrado correctamente");
    }

    @DisableOnDemo
    @PutMapping
    public Map<String, Object> actualizar(@RequestBody Almacen almacen) {
        almacenService.actualizar(almacen);
        return Map.of("success", true, "message", "Almacén actualizado correctamente");
    }
    @DisableOnDemo
    @PutMapping("/{id}")
    public ResponseEntity<Almacen> actualizarCliente(@PathVariable String id, @RequestBody Almacen almacen) {
        return ResponseEntity.ok(almacenService.actualizar(id, almacen));
    }

    @DisableOnDemo
    @DeleteMapping("/{id}")
    public Map<String, Object> eliminar(@PathVariable String id) {
        boolean eliminado = almacenService.eliminar(id);
        return eliminado
                ? Map.of("success", true, "message", "Almacén eliminado correctamente")
                : Map.of("success", false, "message", "No se encontró el almacén para eliminar");
    }
}
