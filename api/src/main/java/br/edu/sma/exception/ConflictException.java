package br.edu.sma.exception;

/** Operação incompatível com o estado atual do recurso (ex.: vaga fechada). */
public class ConflictException extends RuntimeException {
    public ConflictException(String message) {
        super(message);
    }
}
