package br.edu.sma.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.nio.file.Path;
import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import br.edu.sma.domain.ApplicationStatus;
import br.edu.sma.domain.ProposalSlot;
import br.edu.sma.domain.TimeSlot;
import br.edu.sma.persistence.ApplicationRepository;
import br.edu.sma.persistence.InterviewRepository;
import br.edu.sma.persistence.ProposalRepository;
import br.edu.sma.persistence.VacancyRepository;
import br.edu.sma.service.exception.GoneException;

/** Reserva e confirmação de horários num banco SQLite temporário, sem a plataforma JADE. */
@SpringBootTest(properties = {"sma.jade.enabled=false", "sma.analyzer=keyword", "sma.email.sender=log"})
class SchedulingServiceTest {
    @TempDir
    static Path dataDir;

    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry registry) {
        registry.add("sma.data-dir", () -> dataDir.toString());
    }

    @Autowired SchedulingService scheduling;
    @Autowired CandidateReplyService replies;
    @Autowired VacancyRepository vacancies;
    @Autowired ApplicationRepository applications;
    @Autowired ProposalRepository proposals;
    @Autowired InterviewRepository interviews;
    @Autowired ApplicationService applicationService;

    private long candidaturaSelecionada() {
        Instant agora = Instant.now();
        long vagaId = vacancies.insert("Vaga", "", List.of("Java"), agora).id();
        long id = applications.insert(vagaId, "cv.txt", "x.txt", "Java", agora);
        applications.updateStatus(id, ApplicationStatus.RECEBIDO, ApplicationStatus.SELECIONADO, agora);
        return id;
    }

    private List<TimeSlot> horarios(long proposalId) {
        return proposals.findSlots(proposalId).stream().map(ProposalSlot::toTimeSlot).toList();
    }

    @Test
    void propostasSeguidasNaoCompartilhamHorarios() {
        var primeira = scheduling.iniciarAgendamento(candidaturaSelecionada());
        var segunda = scheduling.iniciarAgendamento(candidaturaSelecionada());

        List<TimeSlot> a = horarios(primeira.proposalId());
        List<TimeSlot> b = horarios(segunda.proposalId());
        assertThat(a).hasSize(SchedulingService.HORARIOS_POR_PROPOSTA);
        assertThat(b).hasSize(SchedulingService.HORARIOS_POR_PROPOSTA);
        assertThat(a).noneMatch(x -> b.stream().anyMatch(x::conflictsWith));
    }

    @Test
    void respostaValidaConfirmaAEntrevistaEOLinkNaoPodeSerReutilizado() {
        long app = candidaturaSelecionada();
        var proposta = scheduling.iniciarAgendamento(app);
        long slotId = proposals.findSlots(proposta.proposalId()).get(0).id();

        replies.responder(proposta.token(), slotId);
        var resultado = scheduling.processarResposta(proposta.proposalId());

        assertThat(resultado.aceita()).isTrue();
        assertThat(interviews.findById(resultado.interviewId())).isPresent();
        assertThat(applicationService.buscar(app).status()).isEqualTo(ApplicationStatus.ENTREVISTA_AGENDADA);
        assertThatThrownBy(() -> replies.responder(proposta.token(), slotId)).isInstanceOf(GoneException.class);
    }

    @Test
    void confirmacaoFalhaSeOHorarioFoiOcupadoNesseMeioTempo() {
        long app = candidaturaSelecionada();
        var proposta = scheduling.iniciarAgendamento(app);
        ProposalSlot escolhido = proposals.findSlots(proposta.proposalId()).get(0);
        replies.responder(proposta.token(), escolhido.id());

        // Outro processo ocupa o mesmo horário do mesmo entrevistador antes do agente processar a resposta.
        interviews.insert(candidaturaSelecionada(), null, escolhido.toTimeSlot(), Instant.now());
        var resultado = scheduling.processarResposta(proposta.proposalId());

        assertThat(resultado.aceita()).isFalse();
        assertThat(resultado.novaProposta()).isNotNull();
        assertThat(horarios(resultado.novaProposta().proposalId())).noneMatch(escolhido.toTimeSlot()::overlapsTime);
        assertThat(applicationService.buscar(app).status()).isEqualTo(ApplicationStatus.AGUARDANDO_CANDIDATO);
    }

    @Test
    void nenhumHorarioServeGeraNovaPropostaSemOsRecusados() {
        long app = candidaturaSelecionada();
        var proposta = scheduling.iniciarAgendamento(app);
        List<TimeSlot> recusados = horarios(proposta.proposalId());

        replies.responder(proposta.token(), null);
        var resultado = scheduling.processarResposta(proposta.proposalId());

        assertThat(resultado.aceita()).isFalse();
        List<TimeSlot> novos = horarios(resultado.novaProposta().proposalId());
        assertThat(novos).hasSize(SchedulingService.HORARIOS_POR_PROPOSTA)
            .noneMatch(n -> recusados.stream().anyMatch(n::overlapsTime));
    }
}
