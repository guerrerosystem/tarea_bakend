package com.ventas.post.api.service;


import com.ventas.post.api.model.Categoria;
import com.ventas.post.api.model.Unidad;
import com.ventas.post.api.model.Usuarios;
import com.ventas.post.api.repository.UnidadRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class UnidadService {

    @Autowired
    private UnidadRepository unidadRepository;
    @Autowired
    private UsuarioService usuarioService;



//    public Unidad registrar(Unidad unidad) {
//        Usuarios usuarios = usuarioService.obtenerPersonalAutenticado();
//
//        unidad.setOperador("*");
//        unidad.setUnidadBase("NA");
//        unidad.setValorOperacion(0.0);
//        unidad.setIdEmpresa(usuarios.getIdEmpresa());
//        return unidadRepository.save(unidad);
//    }
public Unidad registrar(Unidad unidad) {
    Usuarios usuarios = usuarioService.obtenerPersonalAutenticado();

    // ─────────────────────────────
    // VALIDACIONES
    // ─────────────────────────────
    if (unidad.getOperador() == null ||
            (!unidad.getOperador().equals("*") && !unidad.getOperador().equals("/"))) {
        throw new RuntimeException("Operador solo puede ser '*' o '/'.");
    }

    if (unidad.getValorOperacion() == null || unidad.getValorOperacion() <= 0) {
        throw new RuntimeException("Valor de operación debe ser mayor a 0.");
    }

    if (unidad.getNombre() == null || unidad.getNombre().isEmpty()) {
        throw new RuntimeException("El nombre de la unidad es obligatorio.");
    }

    if (unidad.getCodigo() == null || unidad.getCodigo().isEmpty()) {
        throw new RuntimeException("El código de la unidad es obligatorio.");
    }

    // Si es unidad base (unidadBase = "N/A"), se fuerza operador y valor
    if ("N/A".equalsIgnoreCase(unidad.getUnidadBase())) {
        unidad.setOperador("*");
        unidad.setValorOperacion(1.0);
    }

    // Asignar empresa
    unidad.setIdEmpresa(usuarios.getIdEmpresa());
    unidad.setFechaRegistro(LocalDate.now());

    return unidadRepository.save(unidad);
}



    public List<Unidad> listar() {
        // Obtener usuario autenticado
        Usuarios usuario = usuarioService.obtenerPersonalAutenticado();
        String idEmpresa = usuario.getIdEmpresa();

        // Retornar solo los clientes de su empresa
        return unidadRepository.findByIdEmpresa(idEmpresa);
    }

    public Optional<Unidad> obtenerPorId(String id) {
        return unidadRepository.findById(id);
    }

//    public Unidad actualizar(String id, Unidad unidad) {
//        Usuarios usuarios = usuarioService.obtenerPersonalAutenticado();
//        Optional<Unidad> opUnidad = unidadRepository.findById(id);
//        if (opUnidad.isPresent()) {
//            Unidad u = opUnidad.get();
//            u.setCodigo(unidad.getCodigo());
//            u.setNombre(unidad.getNombre());
//            u.setIdEmpresa(usuarios.getIdEmpresa());
//            return unidadRepository.save(u);
//        }
//        return null;
//    }
public Unidad actualizar(String id, Unidad unidad) {
    Usuarios usuarios = usuarioService.obtenerPersonalAutenticado();
    Optional<Unidad> opUnidad = unidadRepository.findById(id);

    if (opUnidad.isEmpty()) {
        return null;
    }

    // VALIDACIÓN
    if (!unidad.getOperador().equals("*") && !unidad.getOperador().equals("/")) {
        throw new RuntimeException("Operador solo puede ser '*' o '/'.");
    }

    if (unidad.getValorOperacion() <= 0) {
        throw new RuntimeException("Valor de operación debe ser mayor a 0.");
    }

    Unidad u = opUnidad.get();
    u.setCodigo(unidad.getCodigo());
    u.setNombre(unidad.getNombre());
    u.setUnidadBase(unidad.getUnidadBase());
    u.setOperador(unidad.getOperador());
    u.setValorOperacion(unidad.getValorOperacion());
    u.setIdEmpresa(usuarios.getIdEmpresa());

    return unidadRepository.save(u);
}


    public boolean eliminar(String id) {
        if (unidadRepository.existsById(id)) {
            unidadRepository.deleteById(id);
            return true;
        }
        return false;
    }
}
