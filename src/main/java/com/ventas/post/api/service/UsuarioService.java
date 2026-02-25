package com.ventas.post.api.service;

import com.ventas.post.api.model.Dto.ClienteBusquedaDTO;
import com.ventas.post.api.model.Dto.UsuarioDTO;
import com.ventas.post.api.model.Empresa;
import com.ventas.post.api.model.Usuarios;
import com.ventas.post.api.repository.EmpresaRepository;
import com.ventas.post.api.repository.UsuarioRepository;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmpresaRepository empresaRepository;
    private final EmpresaService empresaService;

    public String obtenerUsuarioAutenticado() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication.getName();
    }

    public Usuarios obtenerPersonalAutenticado() {
        String correo = obtenerUsuarioAutenticado();
        return usuarioRepository.findByCorreo(correo)
                .orElseThrow(() -> new RuntimeException("No se encontró el personal con el username: " + correo));
    }
    public Usuarios buscarPorId(String id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
    }


    // Obtener todos los usuarios
    public List<Usuarios> getAllUsuarios() {
        return usuarioRepository.findAll();
    }

    // Obtener un usuario por ID
    public Usuarios getUsuarioById(String id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado con ID: " + id));
    }

    // Crear un nuevo usuario con validación de duplicidad
    public Usuarios createUsuario(Usuarios usuario) {
      //  Usuarios usuarios = usuarioService.obtenerPersonalAutenticado();

        String correo = usuario.getCorreo().trim();
        if (usuarioRepository.existsByCorreo(correo)) {
            throw new RuntimeException("Ya existe un usuario con ese correo");
        }
        Empresa empresa = empresaRepository.findById(usuario.getIdEmpresa())
                .orElseThrow(() -> new RuntimeException("Empresa no encontrada con ID: " + usuario.getIdEmpresa()));

        usuario.setCorreo(correo);
        usuario.setContrasena(passwordEncoder.encode(usuario.getContrasena()));
        usuario.setEstado(true);
        usuario.setLogintiempos(0);
        usuario.setFechaRegistro(LocalDateTime.now());
        usuario.setIdPadre(empresa.getIdpadre());
      //  usuario.setIdEmpresa(usuarios.getIdEmpresa());

        return usuarioRepository.save(usuario);
    }



    // Actualizar un usuario existente con validación de duplicidad
    public Usuarios updateUsuario(String id, Usuarios usuarioDetails) {
        Usuarios usuario = getUsuarioById(id);

        if (usuarioRepository.findByCorreo(usuarioDetails.getCorreo()).isPresent() &&
                !usuarioDetails.getCorreo().equals(usuario.getCorreo())) {
            throw new RuntimeException("Ya existe un usuario con ese correo");
        }

        usuario.setApellidos(usuarioDetails.getApellidos());
        usuario.setNombres(usuarioDetails.getNombres());
        usuario.setTelefono(usuarioDetails.getTelefono());
        usuario.setCorreo(usuarioDetails.getCorreo());
        usuario.setContrasena(usuarioDetails.getContrasena());
        usuario.setRol(usuarioDetails.getRol());
        usuario.setEstado(usuarioDetails.getEstado());
        usuario.setLogintiempos(usuarioDetails.getLogintiempos());
        usuario.setIdAlmacen(usuarioDetails.getIdAlmacen());
        usuario.setIdFacturador(usuarioDetails.getIdFacturador());
        usuario.setIdEmpresa(usuarioDetails.getIdEmpresa());

        return usuarioRepository.save(usuario);
    }

    // Eliminar un usuario por ID
    public void deleteUsuario(String id) {
        Usuarios usuario = getUsuarioById(id);
        usuarioRepository.delete(usuario);
    }


//    public UsuarioDTO obtenerUsuarioAutenticadoDTO() {
//        Usuarios usuario = obtenerPersonalAutenticado();
//
//        UsuarioDTO dto = new UsuarioDTO();
//        dto.setId(usuario.getId());
//        dto.setNombres(usuario.getNombres());
//        dto.setApellidos(usuario.getApellidos());
//        dto.setCorreo(usuario.getCorreo());
//        dto.setRol(usuario.getRol());
//
//        return dto;
//    }
public UsuarioDTO obtenerUsuarioAutenticadoDTO() {
    Usuarios usuario = obtenerPersonalAutenticado();

    UsuarioDTO dto = new UsuarioDTO();
    dto.setId(usuario.getId());
    dto.setNombres(usuario.getNombres());
    dto.setApellidos(usuario.getApellidos());
    dto.setCorreo(usuario.getCorreo());
    dto.setRol(usuario.getRol());

    String nombreEmpresa = empresaService.obtenerNombrePorId(
            usuario.getIdEmpresa()
    );

    dto.setNombreEmpresa(nombreEmpresa);

    return dto;
}



}