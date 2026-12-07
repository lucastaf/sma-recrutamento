package br.edu.sma.extraction;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.encryption.InvalidPasswordException;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Component;

import java.io.IOException;

/** Extração determinística de texto com Apache PDFBox, sem LLM. */
@Component
public class PdfTextExtractor {

    public String extract(byte[] pdf) {
        try (PDDocument document = Loader.loadPDF(pdf)) {
            if (document.isEncrypted() && !document.getCurrentAccessPermission().canExtractContent()) {
                throw new ResumeExtractionException("O PDF está protegido e não permite extrair o texto.");
            }
            String text = new PDFTextStripper().getText(document).strip();
            if (text.isEmpty()) {
                throw new ResumeExtractionException(
                        "O PDF não contém texto extraível (pode ser uma imagem escaneada).");
            }
            return text;
        } catch (InvalidPasswordException exception) {
            throw new ResumeExtractionException("O PDF está protegido por senha.", exception);
        } catch (IOException exception) {
            throw new ResumeExtractionException("O arquivo não é um PDF válido.", exception);
        }
    }
}
