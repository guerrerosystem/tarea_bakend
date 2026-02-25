package com.ventas.post.api.config;

import com.ventas.post.api.exception.BadRequestException;
import com.ventas.post.api.exception.MediaFileNotFoundException;
import com.ventas.post.api.exception.SuccessException;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@RestControllerAdvice
public class RestExeptionHandler {
    @Autowired
 private MessageSource messageSource;
    @ExceptionHandler(MethodArgumentNotValidException.class)
   ProblemDetail handleValidationError(MethodArgumentNotValidException exception){
        ProblemDetail problemDetail =ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);
        problemDetail.setTitle("Unprocessable Entity");
        problemDetail.setType(URI.create(""));
        problemDetail.setDetail("Este entidad no puede ser procesado porque tiene errores");

        List<FieldError> fieldErrors =exception.getFieldErrors();
        List<String> errors=new ArrayList<>();

        for (FieldError fe: fieldErrors){
            String message =messageSource.getMessage(fe, Locale.getDefault());
            errors.add(message);
        }
        problemDetail.setProperty("errors",errors);
        return problemDetail;
   }
   @ExceptionHandler(BadRequestException.class)
    ProblemDetail handleBadRequestException(BadRequestException exception){
       ProblemDetail problemDetail =ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);
       problemDetail.setTitle("Bad Request");
       problemDetail.setType(URI.create(""));
       problemDetail.setDetail(exception.getMessage());

       return problemDetail;

   }

    @ExceptionHandler(EntityNotFoundException.class)
    ProblemDetail handleEntityNotFoundException(EntityNotFoundException exception){
        ProblemDetail problemDetail =ProblemDetail.forStatus(HttpStatus.NOT_FOUND);
        problemDetail.setTitle("Not Found");
        problemDetail.setType(URI.create(""));
        problemDetail.setDetail(exception.getMessage());

        return problemDetail;

    }
    @ResponseStatus(HttpStatus.NOT_FOUND)
    @ExceptionHandler(MediaFileNotFoundException.class)
    void handleMediaFileNotFoundException() {
    }

    @ExceptionHandler(SuccessException.class)
    @ResponseStatus(HttpStatus.OK)
    ResponseEntity<ProblemDetail> handleSuccessException(SuccessException exception) {
        ProblemDetail problemDetail = ProblemDetail.forStatus(HttpStatus.OK);
        problemDetail.setTitle("Success");
        problemDetail.setType(URI.create(""));
        problemDetail.setDetail(exception.getMessage());

        return ResponseEntity.ok(problemDetail);
    }
}
