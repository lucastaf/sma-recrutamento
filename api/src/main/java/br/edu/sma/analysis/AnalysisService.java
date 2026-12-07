package br.edu.sma.analysis;

import br.edu.sma.candidate.Candidate;
import br.edu.sma.candidate.CandidateRepository;
import br.edu.sma.opening.Opening;
import br.edu.sma.shared.error.NotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Executa os três modelos (textual, LLM e embeddings), persiste o resultado e decide se a candidatura
 * segue para entrevista. As chamadas aos modelos ficam fora da transação para não segurar conexão.
 */
@Service
public class AnalysisService {
    private static final Logger log = LoggerFactory.getLogger(AnalysisService.class);

    private final CandidateRepository candidates;
    private final CandidateAnalysisRepository analyses;
    private final TextMatchScorer textScorer;
    private final LlmResumeScorer llmScorer;
    private final EmbeddingSimilarityScorer embeddingScorer;
    private final TransactionTemplate transactions;
    private final Clock clock;

    public AnalysisService(CandidateRepository candidates, CandidateAnalysisRepository analyses,
                           TextMatchScorer textScorer, LlmResumeScorer llmScorer,
                           EmbeddingSimilarityScorer embeddingScorer, TransactionTemplate transactions, Clock clock) {
        this.candidates = candidates;
        this.analyses = analyses;
        this.textScorer = textScorer;
        this.llmScorer = llmScorer;
        this.embeddingScorer = embeddingScorer;
        this.transactions = transactions;
        this.clock = clock;
    }

    /** @throws AnalysisException quando algum modelo falha; nada é persistido nesse caso */
    public CandidateAnalysis analyze(Integer candidateId) {
        AnalysisInput input = transactions.execute(status -> loadInput(candidateId));

        TextMatchScorer.Result text = textScorer.score(input.resumeText(), input.requisites());
        LlmResumeScorer.Result llm;
        double embedding;
        try {
            llm = llmScorer.score(input.resumeText(), input.openingText());
            embedding = embeddingScorer.score(input.resumeText(), input.openingText());
        } catch (AnalysisException exception) {
            throw exception;
        } catch (RuntimeException exception) {
            throw new AnalysisException("Falha ao executar os modelos de análise: " + exception.getMessage(), exception);
        }

        Scores scores = new Scores(text.score(), llm.score(), embedding);
        CandidateAnalysis analysis = new CandidateAnalysis(candidateId, scores, input.minScore(), llm.rationale(),
                text.matchedRequisites(), Instant.now(clock));
        log.info("Análise da candidatura {}: textual={} llm={} embeddings={} final={} (mínimo {})", candidateId,
                analysis.getTextScore(), analysis.getLlmScore(), analysis.getEmbeddingScore(),
                analysis.getFinalScore(), input.minScore());
        return transactions.execute(status -> analyses.save(analysis));
    }

    private AnalysisInput loadInput(Integer candidateId) {
        Candidate candidate = candidates.findById(candidateId)
                .orElseThrow(() -> new NotFoundException("Candidatura não encontrada: " + candidateId));
        if (!candidate.hasResumeText()) {
            throw new AnalysisException("A candidatura " + candidateId + " ainda não tem texto extraído.");
        }
        Opening opening = candidate.getOpening();
        List<TextMatchScorer.WeightedRequisite> requisites = opening.getRequisites().stream()
                .map(requisite -> new TextMatchScorer.WeightedRequisite(requisite.getText(), requisite.getWeight()))
                .toList();
        return new AnalysisInput(candidate.getResumeText(), describe(opening), requisites, opening.getMinScore());
    }

    /** Texto da vaga usado no LLM e nos embeddings: título, descrição e requisitos com pesos. */
    static String describe(Opening opening) {
        String requisites = opening.getRequisites().stream()
                .map(requisite -> "- " + requisite.getText() + " (peso " + requisite.getWeight() + ")")
                .collect(Collectors.joining("\n"));
        return "Vaga: " + opening.getTitle() + "\n\nDescrição:\n" + opening.getDescription()
                + "\n\nRequisitos:\n" + requisites;
    }

    private record AnalysisInput(String resumeText, String openingText,
                                 List<TextMatchScorer.WeightedRequisite> requisites, int minScore) {}
}
