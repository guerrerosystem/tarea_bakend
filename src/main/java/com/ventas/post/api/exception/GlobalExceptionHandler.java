package com.ventas.post.api.exception;



import com.ventas.post.api.model.Dto.RespuestaDTO;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import javax.naming.AuthenticationException;

@RestControllerAdvice
public class GlobalExceptionHandler {

@ExceptionHandler(SuccessException.class)
public ResponseEntity<RespuestaDTO> handleSuccessException(SuccessException ex) {
    RespuestaDTO respuesta = new RespuestaDTO(
            "SUCCESS",
            ex.getStatusCode(),
            ex.getMessage()
    );

    return ResponseEntity.ok(respuesta);
}

    // =========================
    // 🚫 MODO DEMO
    // =========================
    @ExceptionHandler(DemoModeException.class)
    public ResponseEntity<RespuestaDTO> handleDemoModeException(DemoModeException ex) {
        RespuestaDTO respuesta = new RespuestaDTO(
                "DEMO_MODE",
                HttpStatus.FORBIDDEN.value(),
                ex.getMessage()
        );

        return ResponseEntity
                .status(HttpStatus.FORBIDDEN)
                .body(respuesta);
    }

    // =========================
    // NOT FOUND (404)
    // =========================
    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<RespuestaDTO> handleEntityNotFound(EntityNotFoundException ex) {
        RespuestaDTO respuesta = new RespuestaDTO(
                "ERROR",
                HttpStatus.NOT_FOUND.value(),
                ex.getMessage()
        );

        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(respuesta);
    }

    // =========================
    //  BAD REQUEST (400)

    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<RespuestaDTO> handleBadRequest(BadRequestException ex) {
        RespuestaDTO respuesta = new RespuestaDTO(
                "ERROR",
                HttpStatus.BAD_REQUEST.value(),
                ex.getMessage()
        );

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(respuesta);
    }

    // =========================
    // AUTH / LOGIN (401)
    // =========================
    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<RespuestaDTO> handleAuthentication(AuthenticationException ex) {
        RespuestaDTO respuesta = new RespuestaDTO(
                "UNAUTHORIZED",
                HttpStatus.UNAUTHORIZED.value(),
                "Credenciales inválidas"
        );

        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(respuesta);
    }


    // =========================
    // 💥 ERROR GENERAL (500)
    // =========================
    @ExceptionHandler(Exception.class)
    public ResponseEntity<RespuestaDTO> handleGeneric(Exception ex) {

        // 🔥 LOG REAL PARA TI
        ex.printStackTrace();

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new RespuestaDTO(
                        "ERROR",
                        500,
                        ex.getMessage() // 👈 EN DEV
                        // "Error interno del servidor" // 👈 EN PROD
                ));
    }
}
