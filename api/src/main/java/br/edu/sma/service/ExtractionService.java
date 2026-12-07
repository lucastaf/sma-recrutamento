package br.edu.sma.service;

import br.edu.sma.exception.ResourceNotFoundException;
import br.edu.sma.model.Candidate;
import br.edu.sma.repository.CandidateRepository;
import br.edu.sma.storage.StorageService;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.encryption.InvalidPasswordException;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

import java.io.IOException;

/** Extração determinística (Apache PDFBox, sem LLM) do texto do currículo guardado no MinIO. */
@Service
public class ExtractionService {
    /** Falha explícita: PDF inválido, protegido ou sem texto. */
    public static class ExtractionException extends Exception {
        public ExtractionException(String message, Throwable cause) {
            super(message, cause);
        }

        public ExtractionException(String message) {
            super(message);
        }
    }

    private final CandidateRepository candidates;
    private final StorageService storage;
    private final TransactionTemplate tx;

    public ExtractionService(CandidateRepository candidates, StorageService storage, TransactionTemplate tx) {
        this.candidates = candidates;
        this.storage = storage;
        this.tx = tx;
    }

    /** Extrai e persiste o texto. Se já foi extraído (retomada), devolve o texto salvo. */
    public String extractAndSave(Integer candidateId) throws ExtractionException {
        Candidate candidate = candidates.findById(candidateId)
                .orElseThrow(() -> new ResourceNotFoundException("Candidatura não encontrada: " + candidateId));
        if (candidate.getCurriculumText() != null && !candidate.getCurriculumText().isBlank()) {
            return candidate.getCurriculumText();
        }
        String text = extract(storage.get(candidate.getCurriculumPath()));
        tx.executeWithoutResult(status -> candidates.findById(candidateId)
                .ifPresent(c -> c.setCurriculumText(text)));
        return text;
    }

    public static String extract(byte[] pdf) throws ExtractionException {
        try (PDDocument document = Loader.loadPDF(pdf)) {
            if (document.isEncrypted()) {
                throw new ExtractionException("O PDF está protegido por senha.");
            }
            String text = new PDFTextStripper().getText(document).strip();
            if (text.isEmpty()) {
                throw new ExtractionException("O PDF não contém texto extraível.");
            }
            return text;
        } catch (InvalidPasswordException e) {
            throw new ExtractionException("O PDF está protegido por senha.", e);
        } catch (IOException e) {
            throw new ExtractionException("O arquivo não é um PDF legível.", e);
        }
    }
}
