package br.edu.sma.extraction;

import br.edu.sma.candidate.Candidate;
import br.edu.sma.candidate.CandidateRepository;
import br.edu.sma.shared.error.NotFoundException;
import br.edu.sma.storage.ResumeStorage;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Lê o PDF original do MinIO, extrai o texto e o persiste antes de qualquer análise. */
@Service
public class ResumeExtractionService {
    private final CandidateRepository candidates;
    private final ResumeStorage storage;
    private final PdfTextExtractor extractor;

    public ResumeExtractionService(CandidateRepository candidates, ResumeStorage storage,
                                   PdfTextExtractor extractor) {
        this.candidates = candidates;
        this.storage = storage;
        this.extractor = extractor;
    }

    /** @throws ResumeExtractionException quando o PDF é inválido, protegido ou não tem texto */
    @Transactional
    public void extractAndStore(Integer candidateId) {
        Candidate candidate = candidates.findById(candidateId)
                .orElseThrow(() -> new NotFoundException("Candidatura não encontrada: " + candidateId));
        if (candidate.getResumeObjectKey() == null) {
            throw new ResumeExtractionException("A candidatura não tem currículo armazenado.");
        }
        String text = extractor.extract(storage.load(candidate.getResumeObjectKey()));
        candidate.recordResumeText(text);
    }
}
