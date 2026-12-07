package br.edu.sma.exception;

/** O arquivo enviado excede o limite permitido (2 MB por currículo). */
public class PayloadTooLargeException extends RuntimeException {
    public PayloadTooLargeException(String message) {
        super(message);
    }
}
