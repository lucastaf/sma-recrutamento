package br.edu.sma.service;

import br.edu.sma.exception.ResourceNotFoundException;
import br.edu.sma.model.Candidate;
import br.edu.sma.model.Schedule;
import br.edu.sma.repository.CandidateRepository;
import br.edu.sma.repository.ScheduleRepository;
import br.edu.sma.service.scheduling.SlotFinder;
import br.edu.sma.support.SmaClock;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;

@Service
public class SchedulingService {
    private static final long LOCK_KEY = 7001L;

    /** Resultado do pedido de agendamento. */
    public sealed interface Outcome {
        record Scheduled(Integer scheduleId, LocalDateTime time) implements Outcome {
        }

        record LimitReached(int maxSchedules) implements Outcome {
        }

        record NoSlot() implements Outcome {
        }
    }

    private final CandidateRepository candidates;
    private final ScheduleRepository schedules;
    private final EntityManager entityManager;
    private final SmaClock clock;

    public SchedulingService(CandidateRepository candidates, ScheduleRepository schedules,
                             EntityManager entityManager, SmaClock clock) {
        this.candidates = candidates;
        this.schedules = schedules;
        this.entityManager = entityManager;
        this.clock = clock;
    }

    /**
     * Verifica o limite da vaga e cria a entrevista no primeiro horário livre depois da aplicação.
     * A agenda é única, então um lock transacional serializa os pedidos: contagem e criação são atômicas
     * e o limite não é ultrapassado sob concorrência. Toda entrevista (realizada ou não) conta para o limite.
     */
    @Transactional
    public Outcome schedule(Integer candidateId) {
        entityManager.createNativeQuery("select count(*) from (select pg_advisory_xact_lock(" + LOCK_KEY + ")) t")
                .getSingleResult();

        Candidate candidate = candidates.findById(candidateId)
                .orElseThrow(() -> new ResourceNotFoundException("Candidatura não encontrada: " + candidateId));
        var existing = schedules.findByCandidateId(candidateId);
        if (existing.isPresent()) {
            return new Outcome.Scheduled(existing.get().getId(), existing.get().getScheduleTime());
        }

        int max = candidate.getOpening().getMaxSchedules();
        if (schedules.countByOpeningId(candidate.getOpening().getId()) >= max) {
            return new Outcome.LimitReached(max);
        }

        LocalDateTime appliedAt = candidate.getAppliedAt();
        var occupied = new HashSet<>(schedules.findOccupiedTimesAfter(appliedAt));
        var slot = SlotFinder.firstFree(appliedAt, occupied);
        if (slot.isEmpty()) {
            return new Outcome.NoSlot();
        }

        Schedule schedule = new Schedule();
        schedule.setOpening(candidate.getOpening());
        schedule.setCandidate(candidate);
        schedule.setScheduleTime(slot.get());
        schedule.setDone(false);
        schedule.setCreatedAt(clock.now());
        schedules.saveAndFlush(schedule);
        return new Outcome.Scheduled(schedule.getId(), schedule.getScheduleTime());
    }

    @Transactional(readOnly = true)
    public List<Schedule> list() {
        return schedules.findAllWithDetails();
    }

    @Transactional
    public Schedule markDone(Integer scheduleId, boolean done) {
        Schedule schedule = schedules.findById(scheduleId)
                .orElseThrow(() -> new ResourceNotFoundException("Entrevista não encontrada: " + scheduleId));
        schedule.setDone(done);
        schedule.getCandidate().getName();
        schedule.getOpening().getTitle();
        return schedule;
    }

    @Transactional(readOnly = true)
    public boolean hasSchedule(Integer candidateId) {
        return schedules.findByCandidateId(candidateId).isPresent();
    }
}
