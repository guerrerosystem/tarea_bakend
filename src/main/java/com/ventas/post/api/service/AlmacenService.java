package com.ventas.post.api.service;


import com.ventas.post.api.model.Almacen;
import com.ventas.post.api.model.Categoria;
import com.ventas.post.api.model.Cliente;
import com.ventas.post.api.model.Usuarios;
import com.ventas.post.api.repository.AlmacenRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class AlmacenService {

    @Autowired
    private AlmacenRepository almacenRepository;
    @Autowired
    private UsuarioService usuarioService;



    public List<Almacen> listar() {
        // Obtener usuario autenticado
        Usuarios usuario = usuarioService.obtenerPersonalAutenticado();
        String idEmpresa = usuario.getIdEmpresa();

        // Retornar solo los clientes de su empresa
        return almacenRepository.findByIdEmpresa(idEmpresa);
    }
    public Almacen buscarPorId(String id) {
        return almacenRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Almacén no encontrado"));
    }


    public Almacen obtenerPorId(String id) {
        return almacenRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Cliente no encontrado con ID: " + id));
    }

    public Almacen registrar(Almacen almacen) {
        String idEmpresa = usuarioService.obtenerPersonalAutenticado().getIdEmpresa();
        Integer idPadre =usuarioService.obtenerPersonalAutenticado().getIdPadre();
        almacen.setIdEmpresa(idEmpresa);
        almacen.setIdPadre(idPadre);
        return almacenRepository.save(almacen);
    }

    public Almacen actualizar(Almacen almacen) {
        return almacenRepository.save(almacen);
    }

    public Almacen actualizar(String id, Almacen almacenActualizado) {
        Almacen almacenExistente = obtenerPorId(id);

        almacenExistente.setNombre(almacenActualizado.getNombre());
        almacenExistente.setTipo(almacenActualizado.getTipo());
        almacenExistente.setTelefono(almacenActualizado.getTelefono());
        almacenExistente.setEmail(almacenActualizado.getEmail());
        almacenExistente.setDireccion(almacenActualizado.getDireccion());
        return almacenRepository.save(almacenExistente);
    }


    public boolean eliminar(String id) {
        if (almacenRepository.existsById(id)) {
            almacenRepository.deleteById(id);
            return true;
        }
        return false;
    }
}
