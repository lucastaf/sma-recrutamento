package br.edu.sma.service;

import br.edu.sma.model.Candidate;
import br.edu.sma.model.CandidateStatus;
import br.edu.sma.repository.AnalysisRepository;
import br.edu.sma.repository.CandidateRepository;
import br.edu.sma.repository.ScheduleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Descobre, pelos dados persistidos, em que etapa cada candidatura EM_ANDAMENTO parou. Usado na inicialização
 * para retomar fluxos interrompidos, sem criar estados adicionais.
 */
@Service
public class RecoveryService {
    public enum Stage {
        /** Sem texto extraído: reexecutar a extração. */
        EXTRACT,
        /** Com texto e sem análise: reexecutar a análise. */
        ANALYZE,
        /** Aprovada na análise, sem entrevista: agendar. */
        SCHEDULE,
        /** Aprovada e já agendada: falta avisar o candidato e concluir. */
        NOTIFY_SCHEDULED,
        /** Reprovada na análise: falta avisar o candidato e concluir. */
        NOTIFY_REJECTED
    }

    public record Pending(Integer candidateId, Stage stage) {
    }

    private final CandidateRepository candidates;
    private final AnalysisRepository analyses;
    private final ScheduleRepository schedules;

    public RecoveryService(CandidateRepository candidates, AnalysisRepository analyses, ScheduleRepository schedules) {
        this.candidates = candidates;
        this.analyses = analyses;
        this.schedules = schedules;
    }

    @Transactional(readOnly = true)
    public List<Pending> pending() {
        List<Pending> result = new ArrayList<>();
        for (Candidate candidate : candidates.findByStatusOrderByAppliedAtAsc(CandidateStatus.EM_ANDAMENTO)) {
            Integer id = candidate.getId();
            String text = candidate.getCurriculumText();
            if (text == null || text.isBlank()) {
                result.add(new Pending(id, Stage.EXTRACT));
                continue;
            }
            var analysis = analyses.findById(id);
            if (analysis.isEmpty()) {
                result.add(new Pending(id, Stage.ANALYZE));
                continue;
            }
            boolean approved = analysis.get().getFinalScore()
                    .compareTo(BigDecimal.valueOf(candidate.getOpening().getMinScore())) > 0;
            if (!approved) {
                result.add(new Pending(id, Stage.NOTIFY_REJECTED));
            } else if (schedules.findByCandidateId(id).isPresent()) {
                result.add(new Pending(id, Stage.NOTIFY_SCHEDULED));
            } else {
                result.add(new Pending(id, Stage.SCHEDULE));
            }
        }
        return result;
    }
}
