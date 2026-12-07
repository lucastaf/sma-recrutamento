package br.edu.sma.service.exception;

/** Recurso expirado ou já utilizado (410). */
public class GoneException extends RuntimeException {
    public GoneException(String message) {
        super(message);
    }
}
