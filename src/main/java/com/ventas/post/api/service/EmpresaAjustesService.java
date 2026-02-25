package com.ventas.post.api.service;

import com.ventas.post.api.model.EmpresaAjustes;
import com.ventas.post.api.model.Usuarios;
import com.ventas.post.api.repository.EmpresaAjustesRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EmpresaAjustesService {

    private final EmpresaAjustesRepository ajustesRepository;
    private final UsuarioService usuarioService;

    // 🔹 Crear ajustes (solo 1 por empresa)
    public EmpresaAjustes crear(EmpresaAjustes ajustes) {

        Usuarios usuario = usuarioService.obtenerPersonalAutenticado();
        String idEmpresa = usuario.getIdEmpresa();

        if (ajustesRepository.existsByIdEmpresa(idEmpresa)) {
            throw new RuntimeException("La empresa ya tiene configuración creada");
        }

        ajustes.setIdEmpresa(idEmpresa);

        return ajustesRepository.save(ajustes);
    }

    // 🔹 Obtener ajustes por empresa (el más usado)
    public EmpresaAjustes obtenerPorEmpresa() {

        Usuarios usuario = usuarioService.obtenerPersonalAutenticado();
        String idEmpresa = usuario.getIdEmpresa();

        return ajustesRepository.findByIdEmpresa(idEmpresa)
                .orElseThrow(() ->
                        new RuntimeException("La empresa no tiene configuración registrada"));
    }

    // 🔹 Actualizar ajustes (no se puede cambiar empresa)
    public EmpresaAjustes actualizar(String id, EmpresaAjustes nuevosDatos) {

        EmpresaAjustes actual = ajustesRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Configuración no encontrada"));

        // 🔒 NO permitir cambiar empresa
        nuevosDatos.setIdEmpresa(actual.getIdEmpresa());
        nuevosDatos.setId(actual.getId());
        nuevosDatos.setFechaRegistro(actual.getFechaRegistro());

        return ajustesRepository.save(nuevosDatos);
    }

    // 🔹 Eliminar ajustes (caso raro, pero posible)
    public void eliminar(String id) {

        EmpresaAjustes ajustes = ajustesRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Configuración no encontrada"));

        ajustesRepository.delete(ajustes);
    }

    // 🔹 Listar (solo para admin / soporte)
    public List<EmpresaAjustes> listarTodos() {
        return ajustesRepository.findAll();
    }
}
