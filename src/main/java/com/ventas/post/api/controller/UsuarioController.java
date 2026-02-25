package com.ventas.post.api.controller;


import com.ventas.post.api.annotation.DisableOnDemo;
import com.ventas.post.api.model.Dto.UsuarioDTO;
import com.ventas.post.api.model.Usuarios;
import com.ventas.post.api.service.UsuarioService;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@AllArgsConstructor
@RestController
@RequestMapping("/api/admin/usuarios")
public class UsuarioController {

    @Autowired
    private UsuarioService usuarioService;

    // Obtener todos los usuarios
    @GetMapping("/listar")
    public List<Usuarios> getAllUsuarios() {
        return usuarioService.getAllUsuarios();
    }

    // Obtener un usuario por ID
    @GetMapping("/{id}")
    public ResponseEntity<Usuarios> getUsuarioById(@PathVariable String id) {
        Usuarios usuario = usuarioService.getUsuarioById(id);
        return ResponseEntity.ok(usuario);
    }

    // Crear un nuevo usuario
    @DisableOnDemo
    @PostMapping
    public ResponseEntity<Map<String, Object>> registrarUsuario(@RequestBody Usuarios usuario) {
        Map<String, Object> response = new HashMap<>();
        try {
            Usuarios nuevoUsuario = usuarioService.createUsuario(usuario);
            response.put("message", "Usuario registrado exitosamente");

            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {

            response.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        } catch (Exception e) {

            response.put("message", "Error interno al registrar el usuario");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }



}

