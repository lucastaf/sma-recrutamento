package br.edu.sma.candidate;

import br.edu.sma.shared.error.RejectedFileException;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

/** Valida no backend o limite de 2 MB e que o arquivo é de fato um PDF (assinatura %PDF-). */
@Component
public class ResumeUploadValidator {
    public static final long MAX_BYTES = 2L * 1024 * 1024;
    private static final byte[] PDF_SIGNATURE = "%PDF-".getBytes(StandardCharsets.US_ASCII);

    public byte[] validatedBytes(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw RejectedFileException.empty();
        }
        if (file.getSize() > MAX_BYTES) {
            throw RejectedFileException.tooLarge();
        }
        byte[] bytes = read(file);
        if (!isPdf(bytes)) {
            throw RejectedFileException.notPdf();
        }
        return bytes;
    }

    static boolean isPdf(byte[] bytes) {
        return bytes.length >= PDF_SIGNATURE.length
                && Arrays.equals(Arrays.copyOf(bytes, PDF_SIGNATURE.length), PDF_SIGNATURE);
    }

    private static byte[] read(MultipartFile file) {
        try {
            return file.getBytes();
        } catch (IOException exception) {
            throw new UncheckedIOException("Falha ao ler o arquivo enviado.", exception);
        }
    }
}
