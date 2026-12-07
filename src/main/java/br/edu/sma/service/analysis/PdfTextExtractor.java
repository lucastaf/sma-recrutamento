package br.edu.sma.service.analysis;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Component;

@Component
public class PdfTextExtractor implements ITextExtractor {
    private static final byte[] MAGIC = "%PDF".getBytes(StandardCharsets.US_ASCII);

    @Override
    public String extensao() {
        return "pdf";
    }

    @Override
    public boolean conteudoValido(byte[] conteudo) {
        return conteudo.length >= MAGIC.length && Arrays.equals(Arrays.copyOf(conteudo, MAGIC.length), MAGIC);
    }

    @Override
    public String extrair(byte[] conteudo) throws ResumeAnalysisException {
        try (PDDocument doc = Loader.loadPDF(conteudo)) {
            return new PDFTextStripper().getText(doc).strip();
        } catch (IOException e) {
            throw new ResumeAnalysisException("não foi possível ler o PDF: " + e.getMessage(), e);
        }
    }

    @Override
    public String contentType() {
        return "application/pdf";
    }
}
