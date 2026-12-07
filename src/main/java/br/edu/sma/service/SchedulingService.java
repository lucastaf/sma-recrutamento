package br.edu.sma.service;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.edu.sma.config.SmaProperties;
import br.edu.sma.domain.ApplicationStatus;
import br.edu.sma.domain.Interview;
import br.edu.sma.domain.InterviewStatus;
import br.edu.sma.domain.JobApplication;
import br.edu.sma.domain.Proposal;
import br.edu.sma.domain.ProposalSlot;
import br.edu.sma.domain.ProposalStatus;
import br.edu.sma.domain.TimeSlot;
import br.edu.sma.persistence.InterviewRepository;
import br.edu.sma.persistence.ProposalRepository;
import br.edu.sma.security.TokenService;
import br.edu.sma.service.exception.ConflictException;
import br.edu.sma.service.exception.NotFoundException;
import br.edu.sma.service.scheduling.IInterviewerCalendar;
import br.edu.sma.service.scheduling.ISlotFinder;

/**
 * Operações do agente de agendamento sobre o ambiente. Cada método público é uma transação:
 * buscar horários livres e reservá-los (ou conferir e confirmar) acontece de forma atômica.
 */
@Service
public class SchedulingService {
    public static final int HORARIOS_POR_PROPOSTA = 3;

    private final ApplicationService applicationService;
    private final ProposalRepository proposals;
    private final InterviewRepository interviews;
    private final ISlotFinder slotFinder;
    private final IInterviewerCalendar calendar;
    private final TokenService tokens;
    private final Duration validade;
    private final Clock clock;

    public SchedulingService(ApplicationService applicationService, ProposalRepository proposals,
                             InterviewRepository interviews, ISlotFinder slotFinder, IInterviewerCalendar calendar,
                             TokenService tokens, SmaProperties properties, Clock clock) {
        this.applicationService = applicationService;
        this.proposals = proposals;
        this.interviews = interviews;
        this.slotFinder = slotFinder;
        this.calendar = calendar;
        this.tokens = tokens;
        this.validade = Duration.ofHours(properties.proposalTtlHours());
        this.clock = clock;
    }

    /** Proposta criada. O token em claro só existe aqui, para montar o link do e-mail. */
    public record ProposalCreated(long proposalId, long applicationId, String token) {
    }

    /** Resultado do processamento da resposta do candidato. */
    public record ReplyOutcome(boolean aceita, String motivo, long applicationId, Long interviewId,
                               ProposalCreated novaProposta) {
    }

    /** SELECIONADO → AGUARDANDO_CANDIDATO e reserva de uma proposta com horários livres. */
    @Transactional
    public ProposalCreated iniciarAgendamento(long applicationId) {
        applicationService.transition(applicationId, ApplicationStatus.SELECIONADO, ApplicationStatus.AGUARDANDO_CANDIDATO);
        return criarProposta(applicationId).orElseThrow(SchedulingService::semHorarios);
    }

    /** Gera uma nova proposta para quem ainda está aguardando (ex.: a anterior expirou). */
    @Transactional
    public ProposalCreated novaProposta(long applicationId) {
        JobApplication app = applicationService.buscar(applicationId);
        if (app.status() != ApplicationStatus.AGUARDANDO_CANDIDATO) {
            throw new ConflictException("A candidatura não está aguardando o candidato (atual: " + app.status() + ").");
        }
        return criarProposta(applicationId).orElseThrow(SchedulingService::semHorarios);
    }

    /**
     * Processa a resposta registrada pelo link. Reavalia o ambiente antes de confirmar:
     * o horário escolhido pode ter sido ocupado depois que a proposta foi enviada.
     */
    @Transactional
    public ReplyOutcome processarResposta(long proposalId) {
        Proposal proposta = proposals.findById(proposalId)
            .orElseThrow(() -> new NotFoundException("Proposta " + proposalId + " não encontrada."));
        if (proposals.updateStatus(proposalId, ProposalStatus.RESPONDIDA, ProposalStatus.CONCLUIDA) == 0) {
            throw new ConflictException("A proposta " + proposalId + " não está aguardando processamento.");
        }
        long applicationId = proposta.applicationId();

        if (proposta.slotEscolhidoId() == null) {
            proposals.markAllSlotsRefused(proposalId);
            return new ReplyOutcome(false, "o candidato informou que nenhum horário serve", applicationId, null,
                criarProposta(applicationId).orElse(null));
        }

        ProposalSlot escolhido = proposals.findSlot(proposta.slotEscolhidoId())
            .orElseThrow(() -> new NotFoundException("Horário escolhido não encontrado."));
        TimeSlot horario = escolhido.toTimeSlot();
        boolean ocupado = interviews.findConfirmedSlots().stream().anyMatch(horario::conflictsWith);
        if (ocupado || horario.inicio().isBefore(clock.instant())) {
            proposals.markSlotRefused(escolhido.id());
            return new ReplyOutcome(false, "o horário escolhido não está mais disponível", applicationId, null,
                criarProposta(applicationId).orElse(null));
        }

        long interviewId = interviews.insert(applicationId, escolhido.id(), horario, clock.instant());
        applicationService.transition(applicationId, ApplicationStatus.AGUARDANDO_CANDIDATO,
            ApplicationStatus.ENTREVISTA_AGENDADA);
        return new ReplyOutcome(true, null, applicationId, interviewId, null);
    }

    /** Cancela a entrevista atual, impede que o mesmo horário seja oferecido de novo e gera nova proposta. */
    @Transactional
    public ProposalCreated reagendar(long interviewId) {
        Interview entrevista = cancelarEntrevista(interviewId);
        if (entrevista.proposalSlotId() != null) {
            proposals.markSlotRefused(entrevista.proposalSlotId());
        }
        applicationService.transition(entrevista.applicationId(), ApplicationStatus.ENTREVISTA_AGENDADA,
            ApplicationStatus.AGUARDANDO_CANDIDATO);
        return criarProposta(entrevista.applicationId()).orElseThrow(SchedulingService::semHorarios);
    }

    /** Cancela a entrevista e devolve a candidatura para SELECIONADO. */
    @Transactional
    public Interview cancelar(long interviewId) {
        Interview entrevista = cancelarEntrevista(interviewId);
        applicationService.transition(entrevista.applicationId(), ApplicationStatus.ENTREVISTA_AGENDADA,
            ApplicationStatus.SELECIONADO);
        return entrevista;
    }

    /** Respostas registradas pelo link que ainda não foram processadas (para retomar após uma queda). */
    public List<Long> respostasNaoProcessadas() {
        return proposals.findIdsByStatus(ProposalStatus.RESPONDIDA);
    }

    public Interview buscarEntrevista(long interviewId) {
        return interviews.findById(interviewId)
            .orElseThrow(() -> new NotFoundException("Entrevista " + interviewId + " não encontrada."));
    }

    private Interview cancelarEntrevista(long interviewId) {
        Interview entrevista = buscarEntrevista(interviewId);
        if (interviews.updateStatus(interviewId, InterviewStatus.CONFIRMADA, InterviewStatus.CANCELADA) == 0) {
            throw new ConflictException("A entrevista " + interviewId + " não está confirmada.");
        }
        return entrevista;
    }

    /** Busca horários livres e reserva uma nova proposta (na transação de quem chamou). */
    private java.util.Optional<ProposalCreated> criarProposta(long applicationId) {
        Instant agora = clock.instant();
        proposals.expirePending(agora);
        proposals.cancelPendingForApplication(applicationId);

        List<TimeSlot> ocupados = new ArrayList<>(interviews.findConfirmedSlots());
        ocupados.addAll(proposals.findReservedSlots(agora));
        List<TimeSlot> recusados = proposals.findRefusedSlots(applicationId);
        List<TimeSlot> horarios = slotFinder.encontrar(calendar.entrevistadores(), ocupados, recusados, agora,
            HORARIOS_POR_PROPOSTA);
        if (horarios.isEmpty()) {
            return java.util.Optional.empty();
        }

        String token = tokens.newToken();
        long proposalId = proposals.insert(applicationId, tokens.hash(token), agora.plus(validade), agora);
        horarios.forEach(h -> proposals.insertSlot(proposalId, h));
        return java.util.Optional.of(new ProposalCreated(proposalId, applicationId, token));
    }

    private static ConflictException semHorarios() {
        return new ConflictException("Não há horários livres de entrevistadores nos próximos dias úteis.");
    }
}
