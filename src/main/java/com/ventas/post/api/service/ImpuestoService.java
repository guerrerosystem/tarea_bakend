package com.ventas.post.api.service;


import com.ventas.post.api.model.Impuesto;
import com.ventas.post.api.model.Usuarios;
import com.ventas.post.api.repository.ImpuestoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class ImpuestoService {

    @Autowired
    private ImpuestoRepository impuestoRepository;
    @Autowired
    private UsuarioService usuarioService;

    public List<Impuesto> listar() {
        return impuestoRepository.findAll();
    }

    public Optional<Impuesto> obtenerPorId(String id) {
        return impuestoRepository.findById(id);
    }

    public Impuesto registrar(Impuesto impuesto) {
        Usuarios usuarios=usuarioService.obtenerPersonalAutenticado();
        impuesto.setIdEmpresa(usuarios.getIdEmpresa());
        impuesto.setIdPadre(usuarios.getIdPadre());
        impuesto.setFechaRegistro(LocalDateTime.now());
        return impuestoRepository.save(impuesto);
    }

    public Impuesto actualizar(Impuesto impuesto) {
        return impuestoRepository.save(impuesto);
    }

    public boolean eliminar(String id) {
        if (impuestoRepository.existsById(id)) {
            impuestoRepository.deleteById(id);
            return true;
        }
        return false;
    }
}
