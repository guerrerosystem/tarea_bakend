package com.ventas.post.api;

import com.ventas.post.api.config.AppProperties;
import com.ventas.post.api.model.Usuarios;
import com.ventas.post.api.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;
import org.springframework.context.annotation.Bean;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;

@SpringBootApplication

@EnableScheduling
public class Application extends SpringBootServletInitializer {

    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }

    @Override
    protected SpringApplicationBuilder configure(SpringApplicationBuilder builder) {
        return builder.sources(Application.class);
    }

    @Bean
    CommandLineRunner initAdmin(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder
    ) {
        return args -> {

            // 🔎 Verificar si ya existe un ADMIN
            if (!usuarioRepository.existsByRol("ADMIN")) {

                Usuarios admin = Usuarios.builder()
                        .nombres("Administrador")
                        .apellidos("Principal")
                        .correo("admin@admin.com")
                        .telefono("999999999")
                        .contrasena(passwordEncoder.encode("admin2026"))
                        .rol("ADMIN")
                        .estado(true)
                        .logintiempos(0)
                        .fechaRegistro(LocalDateTime.now())
                        .idEmpresa(null)
                        .idAlmacen(null)
                        .idFacturador(null)
                        .idPadre(null)
                        .build();

                usuarioRepository.save(admin);

                System.out.println("Usuario ADMIN creado al iniciar la aplicación");
            } else {
                System.out.println("ℹUsuario ADMIN ya existe");
            }
        };
    }

}
