package br.edu.sma.shared.error;

/** Operação válida em formato, mas proibida pelas regras de negócio (HTTP 409). */
public class BusinessRuleException extends RuntimeException {
    public BusinessRuleException(String message) {
        super(message);
    }
}
