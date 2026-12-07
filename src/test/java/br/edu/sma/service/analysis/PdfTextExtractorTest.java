package br.edu.sma.service.analysis;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;

class PdfTextExtractorTest {
    private final PdfTextExtractor extractor = new PdfTextExtractor();

    @Test
    void extraiTextoDoCurriculoDeExemplo() throws Exception {
        byte[] pdf = Files.readAllBytes(Path.of("exemplos/curriculos/ana-ribeiro.pdf"));

        assertThat(extractor.conteudoValido(pdf)).isTrue();
        assertThat(extractor.extrair(pdf)).contains("Ana Ribeiro", "ana.ribeiro@exemplo.com", "Spring Boot", "EXPERIÊNCIA");
    }

    @Test
    void recusaArquivoQueNaoEPdf() {
        assertThat(extractor.conteudoValido("MZ não é pdf".getBytes())).isFalse();
    }
}
