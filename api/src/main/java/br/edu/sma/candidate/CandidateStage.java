package br.edu.sma.candidate;

import br.edu.sma.analysis.CandidateAnalysis;
import br.edu.sma.interview.Interview;

/**
 * Agente com quem a candidatura está agora, derivado dos dados persistidos (não é gravado).
 * Cada etapa deixa um rastro no banco: texto extraído, análise gravada, entrevista criada.
 */
public enum CandidateStage {
    EXTRACTION,
    ANALYSIS,
    SCHEDULING,
    COMMUNICATION,
    DONE;

    public static CandidateStage of(Candidate candidate, CandidateAnalysis analysis, Interview interview) {
        if (candidate.getStatus() == CandidateStatus.CONCLUIDO) {
            return DONE;
        }
        if (!candidate.hasResumeText()) {
            return EXTRACTION;
        }
        if (analysis == null) {
            return ANALYSIS;
        }
        if (analysis.isApproved() && interview == null) {
            return SCHEDULING;
        }
        return COMMUNICATION;
    }
}
