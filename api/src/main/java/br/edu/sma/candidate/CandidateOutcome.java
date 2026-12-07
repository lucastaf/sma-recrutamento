package br.edu.sma.candidate;

import br.edu.sma.analysis.CandidateAnalysis;
import br.edu.sma.interview.Interview;

/**
 * Resultado do processo, derivado dos dados já persistidos. Não é gravado no banco:
 * o único status persistido da candidatura é em andamento/concluído.
 */
public enum CandidateOutcome {
    PROCESSING,
    EXTRACTION_FAILED,
    ANALYSIS_FAILED,
    NOT_ADVANCED,
    INTERVIEW_SCHEDULED,
    INTERVIEW_LIMIT_REACHED;

    public static CandidateOutcome of(Candidate candidate, CandidateAnalysis analysis, Interview interview) {
        if (interview != null) {
            return INTERVIEW_SCHEDULED;
        }
        if (candidate.getStatus() == CandidateStatus.EM_ANDAMENTO) {
            return PROCESSING;
        }
        if (!candidate.hasResumeText()) {
            return EXTRACTION_FAILED;
        }
        if (analysis == null) {
            return ANALYSIS_FAILED;
        }
        return analysis.isApproved() ? INTERVIEW_LIMIT_REACHED : NOT_ADVANCED;
    }
}
