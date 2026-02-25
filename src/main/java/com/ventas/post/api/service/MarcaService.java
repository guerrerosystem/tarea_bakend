package com.ventas.post.api.service;

import com.ventas.post.api.model.Almacen;
import com.ventas.post.api.model.Marca;
import com.ventas.post.api.model.Usuarios;
import com.ventas.post.api.repository.MarcaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
@Service
public class MarcaService {
    @Autowired
    private MarcaRepository marcaRepository;
    @Autowired
    private UsuarioService usuarioService;

    public Marca registrar(Marca marca) {
        Usuarios usuarios = usuarioService.obtenerPersonalAutenticado();
        marca.setFechaRegistro(LocalDateTime.now());
        marca.setIdEmpresa(usuarios.getIdEmpresa());
        marca.setIdPadre(usuarios.getIdPadre());
        return marcaRepository.save(marca);
    }


    public List<Marca> listar() {
        // Obtener usuario autenticado
        Usuarios usuario = usuarioService.obtenerPersonalAutenticado();
        String idEmpresa = usuario.getIdEmpresa();

        // Retornar solo los clientes de su empresa
        return marcaRepository.findByIdEmpresa(idEmpresa);
    }

    public Optional<Marca> obtenerPorId(String id) {
        return marcaRepository.findById(id);
    }

    public Marca actualizar(String id, Marca marca) {
        Usuarios usuarios = usuarioService.obtenerPersonalAutenticado();
        Optional<Marca> opMarca = marcaRepository.findById(id);
        if (opMarca.isPresent()) {
            Marca m = opMarca.get();
            m.setNombre(marca.getNombre());
            m.setImagen(marca.getImagen());
            m.setIdEmpresa(usuarios.getIdEmpresa());
            return marcaRepository.save(m);
        }
        return null;
    }

    public boolean eliminar(String id) {
        if (marcaRepository.existsById(id)) {
            marcaRepository.deleteById(id);
            return true;
        }
        return false;
    }
}
