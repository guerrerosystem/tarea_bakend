package com.ventas.post.api.service;


import com.ventas.post.api.model.Cliente;
import com.ventas.post.api.model.Empresa;
import com.ventas.post.api.model.Facturador;
import com.ventas.post.api.model.Usuarios;
import com.ventas.post.api.repository.FacturadorRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class FacturadorService {

    @Autowired
    private FacturadorRepository repository;
    @Autowired
    private UsuarioService usuarioService;


    public List<Facturador> listar() {
        // Obtener usuario autenticado
        Usuarios usuario = usuarioService.obtenerPersonalAutenticado();
        String idEmpresa = usuario.getIdEmpresa();

        // Retornar solo los clientes de su empresa
        return repository.findByIdEmpresa(idEmpresa);
    }


    public Facturador obtenerPorId(String id) {
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Empresa no encontrada con ID: " + id));
    }
    public Facturador registrar(Facturador facturador) {
        Usuarios usuarios = usuarioService.obtenerPersonalAutenticado();
        facturador.setIdEmpresa(usuarios.getIdEmpresa());
        facturador.setIdPadre(usuarios.getIdPadre());
        return repository.save(facturador);
    }

    public Facturador actualizarFacturador(String id, Facturador facturadorActualizado) {
        Usuarios usuarios = usuarioService.obtenerPersonalAutenticado();

        Facturador facturadorExistente = obtenerPorId(id);

        facturadorExistente.setNombre(facturadorActualizado.getNombre());
        facturadorExistente.setImagen(facturadorActualizado.getImagen());
        facturadorExistente.setRuc(facturadorActualizado.getRuc());
        facturadorExistente.setEmail(facturadorActualizado.getEmail());
        facturadorExistente.setTelefono(facturadorActualizado.getTelefono());
        facturadorExistente.setDireccion(facturadorActualizado.getDireccion());
        facturadorExistente.setCiudad(facturadorActualizado.getCiudad());
        facturadorExistente.setEstado(facturadorActualizado.getEstado());
        facturadorExistente.setPais(facturadorActualizado.getPais());
        facturadorExistente.setIdEmpresa(usuarios.getIdEmpresa());

        return repository.save(facturadorExistente);
    }


    public boolean eliminar(String id) {
        if (repository.existsById(id)) {
            repository.deleteById(id);
            return true;
        }
        return false;
    }
}
