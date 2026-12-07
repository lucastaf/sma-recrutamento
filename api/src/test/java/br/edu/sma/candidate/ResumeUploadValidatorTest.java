package br.edu.sma.candidate;

import br.edu.sma.shared.error.RejectedFileException;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockMultipartFile;

import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ResumeUploadValidatorTest {
    private final ResumeUploadValidator validator = new ResumeUploadValidator();

    private static MockMultipartFile file(byte[] content) {
        return new MockMultipartFile("file", "cv.pdf", "application/pdf", content);
    }

    @Test
    void acceptsPdfUpToTwoMegabytes() {
        byte[] pdf = new byte[(int) ResumeUploadValidator.MAX_BYTES];
        System.arraycopy("%PDF-1.7".getBytes(StandardCharsets.US_ASCII), 0, pdf, 0, 8);

        assertThat(validator.validatedBytes(file(pdf))).hasSize(pdf.length);
    }

    @Test
    void rejectsFilesOverTwoMegabytes() {
        byte[] pdf = new byte[(int) ResumeUploadValidator.MAX_BYTES + 1];

        assertThatThrownBy(() -> validator.validatedBytes(file(pdf)))
                .isInstanceOfSatisfying(RejectedFileException.class,
                        e -> assertThat(e.status()).isEqualTo(HttpStatus.PAYLOAD_TOO_LARGE));
    }

    @Test
    void rejectsNonPdfContent() {
        assertThatThrownBy(() -> validator.validatedBytes(file("hello".getBytes(StandardCharsets.UTF_8))))
                .isInstanceOfSatisfying(RejectedFileException.class,
                        e -> assertThat(e.status()).isEqualTo(HttpStatus.UNSUPPORTED_MEDIA_TYPE));
    }
}
