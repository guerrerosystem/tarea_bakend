package com.ventas.post.api.service;


import com.ventas.post.api.model.GrupoCliente;
import com.ventas.post.api.model.Usuarios;
import com.ventas.post.api.repository.GrupoClienteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class GrupoClienteService {

    @Autowired
    private GrupoClienteRepository repository;
    @Autowired
    private UsuarioService usuarioService;

    public List<GrupoCliente> listar() {
        return repository.findAll();
    }

    public Optional<GrupoCliente> obtenerPorId(String id) {
        return repository.findById(id);
    }

    public GrupoCliente registrar(GrupoCliente grupo) {
        Usuarios usuarios = usuarioService.obtenerPersonalAutenticado();
        grupo.setIdEmpresa(usuarios.getIdEmpresa());
        grupo.setIdPadre(usuarios.getIdPadre());
        return repository.save(grupo);
    }

    public GrupoCliente actualizar(GrupoCliente grupo) {
        return repository.save(grupo);
    }

    public boolean eliminar(String id) {
        if (repository.existsById(id)) {
            repository.deleteById(id);
            return true;
        }
        return false;
    }
}
