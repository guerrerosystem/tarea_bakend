package com.ventas.post.api.service;


import com.ventas.post.api.model.Moneda;
import com.ventas.post.api.model.Usuarios;
import com.ventas.post.api.repository.MonedaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class MonedaService {

    @Autowired
    private MonedaRepository monedaRepository;
    @Autowired
    private UsuarioService usuarioService;

    public List<Moneda> listar() {
        return monedaRepository.findAll();
    }

    public Optional<Moneda> obtenerPorId(String id) {
        return monedaRepository.findById(id);
    }

    public Moneda registrar(Moneda moneda) {
        Usuarios usuarios=usuarioService.obtenerPersonalAutenticado();
        moneda.setIdEmpresa(usuarios.getIdEmpresa());
        moneda.setIdPadre(usuarios.getIdPadre());
        return monedaRepository.save(moneda);
    }

    public Moneda actualizar(Moneda moneda) {
        return monedaRepository.save(moneda);
    }

    public boolean eliminar(String id) {
        if (monedaRepository.existsById(id)) {
            monedaRepository.deleteById(id);
            return true;
        }
        return false;
    }


    public String obtenerSimboloMonedaActiva() {
        Moneda monedaActiva = monedaRepository.findByEstadoTrue();
        return monedaActiva != null ? monedaActiva.getSimbolo() : "$ ";
    }

    public Moneda obtenerMonedaActiva() {
        return monedaRepository.findByEstadoTrue();
    }
}
