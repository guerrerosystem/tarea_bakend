package com.ventas.post.api.service;


import com.ventas.post.api.model.Cliente;
import com.ventas.post.api.model.Proveedor;
import com.ventas.post.api.model.Usuarios;
import com.ventas.post.api.repository.ProveedorRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class ProveedorService {

    @Autowired
    private ProveedorRepository repository;
    @Autowired
    private UsuarioService usuarioService;



    public List<Proveedor> listar() {
        // Obtener usuario autenticado
        Usuarios usuario = usuarioService.obtenerPersonalAutenticado();
        String idEmpresa = usuario.getIdEmpresa();

        // Retornar solo los clientes de su empresa
        return repository.findByIdEmpresa(idEmpresa);
    }


    public Proveedor obtenerPorId(String id) {
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Cliente no encontrado con ID: " + id));
    }

    public Proveedor registrar(Proveedor proveedor) {
        Usuarios usuarios = usuarioService.obtenerPersonalAutenticado();
        proveedor.setIdEmpresa(usuarios.getIdEmpresa());
        proveedor.setIdPadre(usuarios.getIdPadre());
        return repository.save(proveedor);
    }

    public Proveedor actualizar(Proveedor proveedor) {
        return repository.save(proveedor);
    }

    public Proveedor actualizarProveedor(String id, Proveedor proveedorActualizado) {
        Usuarios usuarios = usuarioService.obtenerPersonalAutenticado();
        Proveedor proveedorExistente = obtenerPorId(id);

        proveedorExistente.setNombre(proveedorActualizado.getNombre());
        proveedorExistente.setNombreEmpresa(proveedorActualizado.getNombreEmpresa());
        proveedorExistente.setRuc(proveedorActualizado.getRuc());
        proveedorExistente.setEmail(proveedorActualizado.getEmail());
        proveedorExistente.setTelefono(proveedorActualizado.getTelefono());
        proveedorExistente.setDireccion(proveedorActualizado.getDireccion());
        proveedorExistente.setCiudad(proveedorActualizado.getCiudad());
        proveedorExistente.setEstado(proveedorActualizado.getEstado());
        proveedorExistente.setPais(proveedorActualizado.getPais());
        proveedorExistente.setIdEmpresa(usuarios.getIdEmpresa());


        return repository.save(proveedorExistente);
    }


    public boolean eliminar(String id) {
        if (repository.existsById(id)) {
            repository.deleteById(id);
            return true;
        }
        return false;
    }
}
