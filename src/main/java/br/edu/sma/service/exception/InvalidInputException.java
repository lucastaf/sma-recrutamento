package br.edu.sma.service.exception;

/** Entrada inválida (400). */
public class InvalidInputException extends RuntimeException {
    public InvalidInputException(String message) {
        super(message);
    }
}
