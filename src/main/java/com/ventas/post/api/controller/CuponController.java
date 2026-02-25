package com.ventas.post.api.controller;



import com.ventas.post.api.model.Dto.CuponDTO;
import com.ventas.post.api.service.CuponService;
import com.ventas.post.api.service.UsuarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/admin/cupones")
public class CuponController {

    private final CuponService cuponService;
    private final UsuarioService authService;

    @GetMapping
    public List<CuponDTO> listar() {
        String empresaId = authService.obtenerPersonalAutenticado().getIdEmpresa();
        return cuponService.listarPorEmpresa(empresaId);
    }

    @GetMapping("/{id}")
    public CuponDTO obtener(@PathVariable String id) {
        String empresaId = authService.obtenerPersonalAutenticado().getIdEmpresa();
        return cuponService.obtenerPorId(id, empresaId);
    }

    @PostMapping
    public CuponDTO crear(@RequestBody CuponDTO dto) {
        dto.setEmpresaId(authService.obtenerPersonalAutenticado().getIdEmpresa());
        return cuponService.crear(dto);
    }

    @PutMapping("/{id}")
    public CuponDTO actualizar(@PathVariable String id, @RequestBody CuponDTO dto) {
        dto.setEmpresaId(authService.obtenerPersonalAutenticado().getIdEmpresa());
        return cuponService.actualizar(id, dto);
    }

    @DeleteMapping("/{id}")
    public void eliminar(@PathVariable String id) {
        String empresaId = authService.obtenerPersonalAutenticado().getIdEmpresa();
        cuponService.eliminar(id, empresaId);
    }
}

