package com.ventas.post.api.controller;

import com.ventas.post.api.service.FileStorageService;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/imagenes")
public class FileController {

    private final FileStorageService fileStorageService;

    public FileController(FileStorageService fileStorageService) {
        this.fileStorageService = fileStorageService;
    }

    // ✅ Endpoint para subir imagen
    @PostMapping("/subir")
    public ResponseEntity<Map<String, Object>> subirImagen(@RequestParam("file") MultipartFile file) {
        String nombreArchivo = fileStorageService.storeFile(file);
        Map<String, Object> response = new HashMap<>();
        response.put("nombreImagen", nombreArchivo);
        return ResponseEntity.ok(response);
    }

    // ✅ Endpoint para mostrar imagen




}
