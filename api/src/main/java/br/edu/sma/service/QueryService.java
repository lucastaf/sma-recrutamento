package br.edu.sma.service;

import br.edu.sma.dto.AnalysisResponse;
import br.edu.sma.dto.CandidateDetail;
import br.edu.sma.dto.CandidateListItem;
import br.edu.sma.dto.ScheduleItem;
import br.edu.sma.dto.ScheduleSummary;
import br.edu.sma.exception.ResourceNotFoundException;
import br.edu.sma.model.Analysis;
import br.edu.sma.model.Candidate;
import br.edu.sma.model.Schedule;
import br.edu.sma.repository.AnalysisRepository;
import br.edu.sma.repository.CandidateRepository;
import br.edu.sma.repository.OpeningRepository;
import br.edu.sma.repository.ScheduleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/** Consultas de leitura que montam os DTOs de candidaturas e agenda. */
@Service
@Transactional(readOnly = true)
public class QueryService {
    private final CandidateRepository candidates;
    private final OpeningRepository openings;
    private final AnalysisRepository analyses;
    private final ScheduleRepository schedules;

    public QueryService(CandidateRepository candidates, OpeningRepository openings, AnalysisRepository analyses,
                        ScheduleRepository schedules) {
        this.candidates = candidates;
        this.openings = openings;
        this.analyses = analyses;
        this.schedules = schedules;
    }

    public List<CandidateListItem> listCandidates(Integer openingId) {
        if (!openings.existsById(openingId)) {
            throw new ResourceNotFoundException("Vaga não encontrada: " + openingId);
        }
        List<Candidate> list = candidates.findByOpeningIdOrderByAppliedAtDesc(openingId);
        List<Integer> ids = list.stream().map(Candidate::getId).toList();
        Map<Integer, Analysis> analysisById = analyses.findByCandidateIdIn(ids).stream()
                .collect(Collectors.toMap(Analysis::getCandidateId, Function.identity()));
        Map<Integer, Schedule> scheduleByCandidate = schedules.findByCandidateIdIn(ids).stream()
                .collect(Collectors.toMap(s -> s.getCandidate().getId(), Function.identity()));
        return list.stream().map(c -> new CandidateListItem(c.getId(), c.getName(), c.getEmail(), c.getStatus(),
                c.getAppliedAt(),
                analysisById.containsKey(c.getId()) ? analysisById.get(c.getId()).getFinalScore() : null,
                scheduleByCandidate.containsKey(c.getId()) ? scheduleByCandidate.get(c.getId()).getId() : null))
                .toList();
    }

    public CandidateDetail candidateDetail(Integer id) {
        Candidate c = candidates.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Candidatura não encontrada: " + id));
        AnalysisResponse analysis = analyses.findById(id)
                .map(a -> new AnalysisResponse(a.getTextualScore(), a.getLlmScore(), a.getEmbeddingScore(),
                        a.getFinalScore(), a.getLlmJustification()))
                .orElse(null);
        ScheduleSummary schedule = schedules.findByCandidateId(id)
                .map(s -> new ScheduleSummary(s.getId(), s.getScheduleTime(), s.isDone()))
                .orElse(null);
        return new CandidateDetail(c.getId(), c.getOpening().getId(), c.getOpening().getTitle(), c.getName(),
                c.getEmail(), c.getStatus(), c.getAppliedAt(), c.getCurriculumText(), analysis, schedule);
    }

    public List<ScheduleItem> listSchedules() {
        return schedules.findAllWithDetails().stream().map(QueryService::toItem).toList();
    }

    public static ScheduleItem toItem(Schedule s) {
        return new ScheduleItem(s.getId(), s.getScheduleTime(), s.isDone(), s.getCandidate().getId(),
                s.getCandidate().getName(), s.getOpening().getId(), s.getOpening().getTitle());
    }
}
