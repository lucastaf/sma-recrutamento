package br.edu.sma.shared.error;

import org.springframework.http.HttpStatus;

/** Arquivo de currículo recusado no upload (tamanho ou formato). */
public class RejectedFileException extends RuntimeException {
    private final HttpStatus status;

    private RejectedFileException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    public static RejectedFileException tooLarge() {
        return new RejectedFileException(HttpStatus.PAYLOAD_TOO_LARGE, "O PDF deve ter no máximo 2 MB.");
    }

    public static RejectedFileException notPdf() {
        return new RejectedFileException(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "Envie o currículo em PDF.");
    }

    public static RejectedFileException empty() {
        return new RejectedFileException(HttpStatus.BAD_REQUEST, "O arquivo enviado está vazio.");
    }

    public HttpStatus status() {
        return status;
    }
}
