package com.aka.library.infrastructure.adapter.in.web;

import com.aka.library.domain.exception.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(LivreIntrouvableException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ErreurResponse introuvable(LivreIntrouvableException e) {
        return erreur(HttpStatus.NOT_FOUND, e.getMessage());
    }

    @ExceptionHandler({
            LivreDejaExistantException.class,
            LivreNonDisponibleException.class,
            LivreNonEmprunteException.class,
            LivreNonRetirableException.class
    })
    @ResponseStatus(HttpStatus.CONFLICT)
    public ErreurResponse conflit(RuntimeException e) {
        return erreur(HttpStatus.CONFLICT, e.getMessage());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErreurResponse requeteInvalide(IllegalArgumentException e) {
        return erreur(HttpStatus.BAD_REQUEST, e.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErreurResponse validation(MethodArgumentNotValidException e) {
        String message = e.getBindingResult().getFieldErrors().stream()
                .map(champ -> champ.getField() + " : " + champ.getDefaultMessage())
                .collect(Collectors.joining(", "));
        return erreur(HttpStatus.BAD_REQUEST, message);
    }

    private ErreurResponse erreur(HttpStatus statut, String message) {
        return new ErreurResponse(statut.value(), statut.getReasonPhrase(), message, LocalDateTime.now());
    }
}
