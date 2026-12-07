package br.edu.sma.service;

import static org.assertj.core.api.Assertions.assertThat;

import br.edu.sma.model.Candidate;
import br.edu.sma.model.Opening;
import br.edu.sma.repository.CandidateRepository;
import br.edu.sma.repository.OpeningRepository;
import br.edu.sma.repository.ScheduleRepository;
import br.edu.sma.service.SchedulingService.Outcome;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

/** Agendamento contra um PostgreSQL real: limite da vaga e horários únicos sob concorrência. */
@Testcontainers
@SpringBootTest(properties = "sma.jade.enabled=false")
class SchedulingServiceIT {
    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:18");

    @Autowired SchedulingService scheduling;
    @Autowired OpeningRepository openings;
    @Autowired CandidateRepository candidates;
    @Autowired ScheduleRepository schedules;

    private Opening opening(int maxSchedules) {
        Opening opening = new Opening();
        opening.setTitle("Vaga");
        opening.setDescription("Descrição");
        opening.setMinScore(50);
        opening.setMaxSchedules(maxSchedules);
        opening.setOpen(true);
        return openings.save(opening);
    }

    private Candidate candidate(Opening opening, LocalDateTime appliedAt) {
        Candidate candidate = new Candidate();
        candidate.setOpening(opening);
        candidate.setName("Candidato");
        candidate.setEmail("c@exemplo.com");
        candidate.setCurriculumPath("x");
        candidate.setAppliedAt(appliedAt);
        return candidates.save(candidate);
    }

    @Test
    void pedidosConcorrentesNaoUltrapassamOLimiteNemRepetemHorario() throws Exception {
        Opening opening = opening(3);
        LocalDateTime appliedAt = LocalDateTime.of(2030, 1, 7, 7, 0);
        List<Integer> ids = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            ids.add(candidate(opening, appliedAt).getId());
        }

        ExecutorService pool = Executors.newFixedThreadPool(10);
        CountDownLatch start = new CountDownLatch(1);
        List<Future<Outcome>> futures = new ArrayList<>();
        for (Integer id : ids) {
            Callable<Outcome> task = () -> {
                start.await();
                return scheduling.schedule(id);
            };
            futures.add(pool.submit(task));
        }
        start.countDown();
        List<Outcome> outcomes = new ArrayList<>();
        for (Future<Outcome> future : futures) {
            outcomes.add(future.get());
        }
        pool.shutdown();

        assertThat(outcomes).filteredOn(o -> o instanceof Outcome.Scheduled).hasSize(3);
        assertThat(outcomes).filteredOn(o -> o instanceof Outcome.LimitReached).hasSize(7);
        assertThat(schedules.countByOpeningId(opening.getId())).isEqualTo(3);
        var times = schedules.findAll().stream()
                .filter(s -> s.getOpening().getId().equals(opening.getId()))
                .map(s -> s.getScheduleTime()).toList();
        assertThat(times).doesNotHaveDuplicates();
        // 07/01/2030 é segunda-feira: os três primeiros inícios depois das 07:00.
        assertThat(times).containsExactlyInAnyOrder(
                LocalDateTime.of(2030, 1, 7, 8, 0), LocalDateTime.of(2030, 1, 7, 9, 0),
                LocalDateTime.of(2030, 1, 7, 10, 0));
    }

    @Test
    void entrevistaNaoRealizadaTambemContaParaOLimite() {
        Opening opening = opening(1);
        LocalDateTime appliedAt = LocalDateTime.of(2030, 2, 4, 7, 0);
        Candidate first = candidate(opening, appliedAt);
        Candidate second = candidate(opening, appliedAt);

        Outcome firstOutcome = scheduling.schedule(first.getId());
        Outcome secondOutcome = scheduling.schedule(second.getId());

        assertThat(firstOutcome).isInstanceOf(Outcome.Scheduled.class);
        assertThat(schedules.findByCandidateId(first.getId()).orElseThrow().isDone()).isFalse();
        assertThat(secondOutcome).isInstanceOf(Outcome.LimitReached.class);
    }

    @Test
    void agendarDeNovoACandidaturaJaAgendadaEIdempotente() {
        Opening opening = opening(5);
        Candidate candidate = candidate(opening, LocalDateTime.of(2030, 3, 4, 7, 0));

        Outcome first = scheduling.schedule(candidate.getId());
        Outcome again = scheduling.schedule(candidate.getId());

        assertThat(again).isEqualTo(first);
        assertThat(schedules.countByOpeningId(opening.getId())).isEqualTo(1);
    }

    @Test
    void horariosDeVagasDiferentesNaoSeSobrepoem() {
        LocalDateTime appliedAt = LocalDateTime.of(2030, 4, 1, 7, 0);
        Candidate a = candidate(opening(5), appliedAt);
        Candidate b = candidate(opening(5), appliedAt);

        Outcome.Scheduled first = (Outcome.Scheduled) scheduling.schedule(a.getId());
        Outcome.Scheduled second = (Outcome.Scheduled) scheduling.schedule(b.getId());

        assertThat(first.time()).isNotEqualTo(second.time());
    }
}
