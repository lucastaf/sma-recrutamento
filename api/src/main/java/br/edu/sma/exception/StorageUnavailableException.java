package br.edu.sma.exception;

/** Falha ao acessar o armazenamento de objetos (MinIO). */
public class StorageUnavailableException extends RuntimeException {
    public StorageUnavailableException(String message, Throwable cause) {
        super(message, cause);
    }
}
