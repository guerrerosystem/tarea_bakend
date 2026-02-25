package com.ventas.post.api.service;

import com.ventas.post.api.model.MetodoPago;
import com.ventas.post.api.model.Usuarios;
import com.ventas.post.api.repository.MetodoPagoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class MetodoPagoService {
    @Autowired
    private  MetodoPagoRepository repository;
    @Autowired
    private UsuarioService usuarioService;



    public List<MetodoPago> listarTodos() {
        return repository.findAll();
    }

    public List<MetodoPago> listarPorEmpresa(String idEmpresa) {
        return repository.findByIdEmpresa(idEmpresa);
    }

    public MetodoPago guardar(MetodoPago metodo) {
        Usuarios usuarios = usuarioService.obtenerPersonalAutenticado();
        metodo.setIdEmpresa(usuarios.getIdEmpresa());
        metodo.setIdPadre(usuarios.getIdPadre());
        return repository.save(metodo);
    }
    // Nuevo método: obtener por ID y empresa
    public MetodoPago obtenerPorIdYEmpresa(String idMetodoPago) {
        Usuarios usuario = usuarioService.obtenerPersonalAutenticado();
        String idEmpresa = usuario.getIdEmpresa();

        return repository.findByIdAndIdEmpresa(idMetodoPago, idEmpresa)
                .orElseThrow(() ->
                        new RuntimeException("Método de pago no encontrado o no pertenece a la empresa")
                );
    }
    public Optional<MetodoPago> obtenerPorId(String id) {
        return repository.findById(id);
    }
//    public MetodoPago obtenerPorId(String id) {
//
//        Usuarios usuario = usuarioService.obtenerPersonalAutenticado();
//        String idEmpresa = usuario.getIdEmpresa();
//
//        return repository.findByIdAndIdEmpresa(id, idEmpresa)
//                .orElseThrow(() ->
//                        new RuntimeException("Método de pago no encontrado o no pertenece a la empresa")
//                );
//    }


    public void eliminar(String id) {
        repository.deleteById(id);
    }
}
