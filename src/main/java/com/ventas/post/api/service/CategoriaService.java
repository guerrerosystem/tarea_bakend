package com.ventas.post.api.service;


import com.ventas.post.api.model.Categoria;
import com.ventas.post.api.model.Cliente;
import com.ventas.post.api.model.Usuarios;
import com.ventas.post.api.repository.CategoriaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class CategoriaService {

    @Autowired
    private CategoriaRepository categoriaRepository;
    @Autowired
    private UsuarioService usuarioService;

    public Categoria registrar(Categoria categoria) {
        String idEmpresa = usuarioService.obtenerPersonalAutenticado().getIdEmpresa();
        Integer idPadre =usuarioService.obtenerPersonalAutenticado().getIdPadre();
        Optional<Categoria> existente = categoriaRepository.findByNombreAndIdEmpresa(categoria.getNombre(), idEmpresa);
        if (existente.isPresent()) {
            throw new RuntimeException("Ya existe una categoría con ese nombre para esta Tienda");
        }

        categoria.setFechaRegistro(LocalDateTime.now());
        categoria.setEstado(true);
        categoria.setIdEmpresa(idEmpresa);
        categoria.setIdPadre(idPadre);
        return categoriaRepository.save(categoria);
    }


    public Categoria editar(String id, Categoria categoria) {
        String idEmpresa = usuarioService.obtenerPersonalAutenticado().getIdEmpresa();

        // Validar duplicidad (otra categoría con mismo nombre y misma empresa)
        Optional<Categoria> duplicada = categoriaRepository
                .findByNombreAndIdEmpresaAndIdNot(categoria.getNombre(), idEmpresa, id);

        if (duplicada.isPresent()) {
            throw new RuntimeException("Ya existe otra categoría con ese nombre para esta empresa");
        }
        return categoriaRepository.findById(id).map(c -> {
            c.setNombre(categoria.getNombre());
            c.setImagen(categoria.getImagen());
            c.setPadreId(categoria.getPadreId());
            // c.setEstado(categoria.getEstado());
            return categoriaRepository.save(c);
        }).orElseThrow(() -> new RuntimeException("Categoría no encontrada"));
    }


    public List<Categoria> listar() {
        // Obtener usuario autenticado
        Usuarios usuario = usuarioService.obtenerPersonalAutenticado();
        String idEmpresa = usuario.getIdEmpresa();

        // Retornar solo los clientes de su empresa
        return categoriaRepository.findByIdEmpresa(idEmpresa);
    }

    public Optional<Categoria> buscarPorId(String id) {
        return categoriaRepository.findById(id);
    }

    public void eliminar(String id) {
        categoriaRepository.deleteById(id);
    }
    }