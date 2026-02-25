package com.ventas.post.api.repository;


import com.ventas.post.api.model.Cliente;
import com.ventas.post.api.model.Usuarios;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.awt.print.Pageable;
import java.util.List;
import java.util.Optional;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuarios, String> {
    // Verifica si existe un usuario por correo
    boolean existsByCorreo(String correo);
    boolean existsByRol(String rol);



    Optional<Usuarios> findByCorreo(String correoElectronico);


    Optional<Usuarios> findOneByCorreo(String correo);


    List<Usuarios> findAll();


    Optional<Usuarios> findById(String id);

    Usuarios save(Usuarios usuario);


    void deleteById(String id);


}
