package br.edu.sma.service.exception;

/** Recurso não encontrado (404). */
public class NotFoundException extends RuntimeException {
    public NotFoundException(String message) {
        super(message);
    }
}
