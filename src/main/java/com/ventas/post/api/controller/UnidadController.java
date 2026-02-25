package com.ventas.post.api.controller;


import com.ventas.post.api.annotation.DisableOnDemo;
import com.ventas.post.api.model.Unidad;
import com.ventas.post.api.service.UnidadService;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@AllArgsConstructor
public class UnidadController {

    private final UnidadService unidadService;

    private Map<String, Object> buildResponse(boolean success, String message) {
     
}
