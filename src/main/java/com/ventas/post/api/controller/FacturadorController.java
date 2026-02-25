package com.ventas.post.api.controller;


import com.ventas.post.api.annotation.DisableOnDemo;
import com.ventas.post.api.model.Facturador;
import com.ventas.post.api.repository.FacturadorRepository;
import com.ventas.post.api.service.FacturadorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/admin/facturadores")
@CrossOrigin
public class FacturadorController {

    @Autowired
    private FacturadorService service;
    @Autowired
    private FacturadorRepository repository;

    @GetMapping
    public List<Facturador> listar() {
        return service.listar();
    }



    @DisableOnDemo
    @PostMapping
    public Map<String, Object> registrar(@RequestBody Facturador facturador) {
        service.registrar(facturador);
        return Map.of("success", true, "message", "Facturador registrado correctamente");
    }
    @DisableOnDemo
    @PutMapping("/{id}")
    public ResponseEntity<Facturador> actualizarFacturador(@PathVariable String id, @RequestBody Facturador facturador) {
        Facturador actualizado = service.actualizarFacturador(id, facturador);
        return ResponseEntity.ok(actualizado);
    }


//    @DeleteMapping("/{id}")
//    public Map<String, Object> eliminar(@PathVariable String id) {
//        return service.eliminar(id)
//                ? Map.of("success", true, "message", "Facturador eliminado correctamente")
//                : Map.of("success", false, "message", "No se encontró el facturador para eliminar");
//    }
@DisableOnDemo
@DeleteMapping("/{id}")
public Map<String, Object> eliminar(@PathVariable String id) {

    System.out.println("ID RECIBIDO: [" + id + "]");
    System.out.println("EXISTE EN BD: " + repository.existsById(id));

    return service.eliminar(id)
            ? Map.of("success", true, "message", "Proveedor eliminado correctamente")
            : Map.of("success", false, "message", "No se encontró el proveedor para eliminar");
}

}
