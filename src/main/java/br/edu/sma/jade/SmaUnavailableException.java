package br.edu.sma.jade;

/** O SMA (container JADE) não está disponível para receber eventos. */
public class SmaUnavailableException extends RuntimeException {
    public SmaUnavailableException(String message) {
        super(message);
    }
}
