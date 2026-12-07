package br.edu.sma.service.exception;

/** Estado atual não permite a operação (409). */
public class ConflictException extends RuntimeException {
    public ConflictException(String message) {
        super(message);
    }
}
