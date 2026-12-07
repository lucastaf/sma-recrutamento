package br.edu.sma.interview;

import br.edu.sma.candidate.Candidate;
import br.edu.sma.candidate.CandidateRepository;
import br.edu.sma.opening.Opening;
import br.edu.sma.opening.OpeningRepository;
import br.edu.sma.shared.error.NotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

/** Cria a entrevista no primeiro slot livre após a aplicação, respeitando o limite da vaga. */
@Service
public class SchedulingService {
    private final CandidateRepository candidates;
    private final OpeningRepository openings;
    private final InterviewRepository interviews;
    private final InterviewCalendar calendar;

    public SchedulingService(CandidateRepository candidates, OpeningRepository openings,
                             InterviewRepository interviews, InterviewCalendar calendar) {
        this.candidates = candidates;
        this.openings = openings;
        this.interviews = interviews;
        this.calendar = calendar;
    }

    /**
     * A vaga é travada (SELECT ... FOR UPDATE) durante a contagem e a criação, então pedidos concorrentes
     * para a mesma vaga são serializados e o limite nunca é ultrapassado. Entrevistas realizadas e não
     * realizadas contam igualmente.
     */
    @Transactional
    public SchedulingResult schedule(Integer candidateId) {
        Candidate candidate = candidates.findById(candidateId)
                .orElseThrow(() -> new NotFoundException("Candidatura não encontrada: " + candidateId));
        var existing = interviews.findByCandidateId(candidateId);
        if (existing.isPresent()) {
            return new SchedulingResult.Scheduled(existing.get().getId(), existing.get().getScheduledAt());
        }

        Opening opening = openings.findByIdForUpdate(candidate.getOpening().getId()).orElseThrow();
        if (interviews.countByOpeningId(opening.getId()) >= opening.getMaxInterviews()) {
            return new SchedulingResult.LimitReached(opening.getMaxInterviews());
        }

        Instant after = candidate.getAppliedAt();
        Instant slot = calendar.firstFreeSlotAfter(after, interviews.findBookedSlotsAfter(after))
                .orElseThrow(() -> new IllegalStateException("Nenhum horário livre no próximo ano."));
        Interview interview = interviews.save(new Interview(candidate, slot));
        return new SchedulingResult.Scheduled(interview.getId(), interview.getScheduledAt());
    }
}
