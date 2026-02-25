package com.ventas.post.api.controller;



import com.ventas.post.api.exception.BadRequestException;
import com.ventas.post.api.model.AuthCredentials;
import com.ventas.post.api.model.Usuarios;
import com.ventas.post.api.repository.UsuarioRepository;
import com.ventas.post.api.security.TokenProvider;
import jakarta.persistence.EntityNotFoundException;
import lombok.AllArgsConstructor;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
@AllArgsConstructor
public class JWTController {

    @Autowired
    private AuthenticationManagerBuilder authenticationManagerBuilder;


    private final UsuarioRepository userRepository;

    private  final TokenProvider tokenProvider;
    private static final int MAX_LOGIN_ATTEMPTS = 3; // Número máximo de intentos de inicio de sesión permitidos

    @PostMapping("/authenticate")
    public ResponseEntity<AuthResponse> authenticate(@RequestBody AuthCredentials credentials) {
        try {
            UsernamePasswordAuthenticationToken authenticationToken = new UsernamePasswordAuthenticationToken(
                    credentials.getCorreo(),
                    credentials.getContrasena()
            );

            Authentication authentication = authenticationManagerBuilder.getObject().authenticate(authenticationToken);
            SecurityContextHolder.getContext().setAuthentication(authentication);
            String accessToken = tokenProvider.createToken(authentication);

            HttpHeaders headers = new HttpHeaders();
            headers.add(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken);

            Usuarios user = userRepository
                    .findOneByCorreo(credentials.getCorreo())
                    .orElseThrow(() -> new EntityNotFoundException("Usuario no encontrado"));

          /*  if (!user.getEstado().name().equals("ACTIVO")) {
                throw new BadRequestException("User is blocked");
            }*/

            // Reset the login attempts when successful login occurs
            user.setLogintiempos(0);
            userRepository.save(user);

            return ResponseEntity
                    .ok()
                    .headers(headers)
                    .body(new AuthResponse("true","logeado",accessToken));

        } catch (AuthenticationException e) {
            // Handle failed login attempts
            Usuarios user = userRepository
                    .findByCorreo(credentials.getCorreo())
                    .orElseThrow(() -> new EntityNotFoundException("Usuario no encontrado"));

            int loginAttempts = user.getLogintiempos();
            loginAttempts++;

            if (loginAttempts >= MAX_LOGIN_ATTEMPTS) {
                // user.setEstado(false); // Bloquear el usuario después de tres intentos fallidos
                userRepository.save(user);
            } else {
                user.setLogintiempos(loginAttempts);
                userRepository.save(user);
            }

            throw new BadRequestException("Credenciales inválidas. Intentos fallidos: " + loginAttempts);

        }
    }




    @Data
    @AllArgsConstructor
    static class AuthResponse {
        //        @NonNull
        private String success;
        private String message;
        private String access_token;


    }



}
