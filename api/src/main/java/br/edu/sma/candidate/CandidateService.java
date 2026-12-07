package br.edu.sma.candidate;

import br.edu.sma.analysis.CandidateAnalysis;
import br.edu.sma.analysis.CandidateAnalysisRepository;
import br.edu.sma.candidate.CandidateDtos.AnalysisView;
import br.edu.sma.candidate.CandidateDtos.ApplicationForm;
import br.edu.sma.candidate.CandidateDtos.CandidateDetail;
import br.edu.sma.candidate.CandidateDtos.CandidateSummary;
import br.edu.sma.candidate.CandidateDtos.InterviewSlotView;
import br.edu.sma.candidate.CandidateDtos.NotificationView;
import br.edu.sma.candidate.CandidateDtos.OpeningRef;
import br.edu.sma.interview.Interview;
import br.edu.sma.interview.InterviewRepository;
import br.edu.sma.notification.NotificationRepository;
import br.edu.sma.opening.Opening;
import br.edu.sma.opening.OpeningService;
import br.edu.sma.shared.BusinessTime;
import br.edu.sma.shared.error.BusinessRuleException;
import br.edu.sma.shared.error.NotFoundException;
import br.edu.sma.storage.ResumeStorage;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class CandidateService {
    private final OpeningService openingService;
    private final CandidateRepository candidates;
    private final CandidateAnalysisRepository analyses;
    private final InterviewRepository interviews;
    private final NotificationRepository notifications;
    private final ResumeUploadValidator uploadValidator;
    private final ResumeStorage storage;
    private final ApplicationEventPublisher events;
    private final Clock clock;

    public CandidateService(OpeningService openingService, CandidateRepository candidates,
                            CandidateAnalysisRepository analyses, InterviewRepository interviews,
                            NotificationRepository notifications, ResumeUploadValidator uploadValidator,
                            ResumeStorage storage, ApplicationEventPublisher events, Clock clock) {
        this.openingService = openingService;
        this.candidates = candidates;
        this.analyses = analyses;
        this.interviews = interviews;
        this.notifications = notifications;
        this.uploadValidator = uploadValidator;
        this.storage = storage;
        this.events = events;
        this.clock = clock;
    }

    /**
     * Cria a candidatura para obter o id, salva o PDF no MinIO como {id}_{nome} e agenda o início do fluxo
     * dos agentes para depois do commit. Uma falha no upload desfaz a candidatura.
     */
    @Transactional
    public CandidateSummary apply(Integer openingId, ApplicationForm form) {
        return apply(openingId, form.name(), form.email(), uploadValidator.validatedBytes(form.file()));
    }

    /** Caminho comum à API e ao seed de demonstração; o PDF já deve ter sido validado. */
    @Transactional
    public CandidateSummary apply(Integer openingId, String name, String email, byte[] pdf) {
        Opening opening = openingService.require(openingId);
        if (!opening.isOpen()) {
            throw new BusinessRuleException("A vaga está fechada e não recebe novos currículos.");
        }

        Candidate candidate = candidates.saveAndFlush(new Candidate(opening, name, email, Instant.now(clock)));
        String objectKey = ResumeStorage.objectKeyFor(candidate.getId(), candidate.getName());
        storage.store(objectKey, pdf);
        candidate.attachResume(objectKey);

        events.publishEvent(new CandidateAppliedEvent(candidate.getId()));
        return toSummary(candidate, null, null);
    }

    @Transactional(readOnly = true)
    public List<CandidateSummary> listByOpening(Integer openingId) {
        openingService.require(openingId);
        List<Candidate> list = candidates.findAllByOpeningIdOrderByAppliedAtDesc(openingId);
        Map<Integer, CandidateAnalysis> analysisById = analyses.findAllById(
                        list.stream().map(Candidate::getId).toList()).stream()
                .collect(Collectors.toMap(CandidateAnalysis::getCandidateId, Function.identity()));
        Map<Integer, Interview> interviewByCandidate = interviews.findAllByOpeningId(openingId).stream()
                .collect(Collectors.toMap(interview -> interview.getCandidate().getId(), Function.identity()));
        return list.stream()
                .map(candidate -> toSummary(candidate, analysisById.get(candidate.getId()),
                        interviewByCandidate.get(candidate.getId())))
                .toList();
    }

    @Transactional(readOnly = true)
    public CandidateDetail detail(Integer candidateId) {
        Candidate candidate = require(candidateId);
        CandidateAnalysis analysis = analyses.findById(candidateId).orElse(null);
        Interview interview = interviews.findByCandidateId(candidateId).orElse(null);
        Opening opening = candidate.getOpening();
        List<NotificationView> sent = notifications.findAllByCandidateIdOrderBySentAtAsc(candidateId).stream()
                .map(notification -> new NotificationView(notification.getId(), notification.getType().name(),
                        notification.getRecipient(), notification.getSubject(), notification.getContent(),
                        BusinessTime.toLocal(notification.getSentAt()), notification.getError()))
                .toList();
        return new CandidateDetail(candidate.getId(), candidate.getName(), candidate.getEmail(),
                candidate.getStatus(), CandidateOutcome.of(candidate, analysis, interview),
                CandidateStage.of(candidate, analysis, interview), BusinessTime.toLocal(candidate.getAppliedAt()),
                analysis == null ? null : analysis.getFinalScore(),
                new OpeningRef(opening.getId(), opening.getTitle(), opening.getMinScore()),
                candidate.getResumeText(), toView(analysis), toView(interview), sent);
    }

    @Transactional(readOnly = true)
    public byte[] resumePdf(Integer candidateId) {
        Candidate candidate = require(candidateId);
        if (candidate.getResumeObjectKey() == null) {
            throw new NotFoundException("Currículo não encontrado para a candidatura " + candidateId);
        }
        return storage.load(candidate.getResumeObjectKey());
    }

    private Candidate require(Integer candidateId) {
        return candidates.findById(candidateId)
                .orElseThrow(() -> new NotFoundException("Candidatura não encontrada: " + candidateId));
    }

    private static CandidateSummary toSummary(Candidate candidate, CandidateAnalysis analysis, Interview interview) {
        return new CandidateSummary(candidate.getId(), candidate.getName(), candidate.getEmail(),
                candidate.getStatus(), CandidateOutcome.of(candidate, analysis, interview),
                CandidateStage.of(candidate, analysis, interview), BusinessTime.toLocal(candidate.getAppliedAt()),
                analysis == null ? null : analysis.getFinalScore());
    }

    private static AnalysisView toView(CandidateAnalysis analysis) {
        if (analysis == null) {
            return null;
        }
        return new AnalysisView(analysis.getTextScore(), analysis.getLlmScore(), analysis.getEmbeddingScore(),
                analysis.getFinalScore(), analysis.getMinScore(), analysis.getLlmRationale(),
                analysis.getMatchedRequisites(), BusinessTime.toLocal(analysis.getAnalyzedAt()));
    }

    private static InterviewSlotView toView(Interview interview) {
        if (interview == null) {
            return null;
        }
        return new InterviewSlotView(interview.getId(), BusinessTime.toLocal(interview.getScheduledAt()),
                BusinessTime.toLocal(interview.endsAt()), interview.isDone());
    }
}
