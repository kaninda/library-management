package com.aka.library.domain.exception;

public class LivreDejaExistantException extends RuntimeException {
    public LivreDejaExistantException(String message) {
        super(message);
    }
}
