package br.edu.sma.service;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.List;

import org.springframework.stereotype.Service;

import br.edu.sma.config.SmaProperties;
import br.edu.sma.domain.Interview;
import br.edu.sma.domain.JobApplication;
import br.edu.sma.domain.MessageDirection;
import br.edu.sma.domain.MessageStatus;
import br.edu.sma.domain.MessageType;
import br.edu.sma.domain.Proposal;
import br.edu.sma.domain.ProposalSlot;
import br.edu.sma.domain.Vacancy;
import br.edu.sma.persistence.InterviewRepository;
import br.edu.sma.persistence.MessageRepository;
import br.edu.sma.persistence.ProposalRepository;
import br.edu.sma.service.email.EmailContent;
import br.edu.sma.service.email.EmailException;
import br.edu.sma.service.email.IEmailSender;
import br.edu.sma.service.email.IEmailTemplates;
import br.edu.sma.service.email.TemplateData;
import br.edu.sma.service.email.TemplateData.SlotView;
import br.edu.sma.service.exception.NotFoundException;
import br.edu.sma.service.scheduling.IInterviewerCalendar;

/**
 * Operações do agente de comunicação: montar, enviar e registrar mensagens.
 * Não muda status de candidatura nem toma decisões de agendamento.
 */
@Service
public class NotificationService {
    private final ApplicationService applicationService;
    private final VacancyService vacancyService;
    private final ProposalRepository proposals;
    private final InterviewRepository interviews;
    private final MessageRepository messages;
    private final IInterviewerCalendar calendar;
    private final IEmailTemplates templates;
    private final IEmailSender sender;
    private final SmaProperties properties;
    private final Clock clock;

    public NotificationService(ApplicationService applicationService, VacancyService vacancyService,
                               ProposalRepository proposals, InterviewRepository interviews,
                               MessageRepository messages, IInterviewerCalendar calendar, IEmailTemplates templates,
                               IEmailSender sender, SmaProperties properties, Clock clock) {
        this.applicationService = applicationService;
        this.vacancyService = vacancyService;
        this.proposals = proposals;
        this.interviews = interviews;
        this.messages = messages;
        this.calendar = calendar;
        this.templates = templates;
        this.sender = sender;
        this.properties = properties;
        this.clock = clock;
    }

    /** Resultado do envio, devolvido ao agente que pediu a notificação. */
    public record SendResult(long messageId, MessageStatus status, String erro) {
    }

    public SendResult enviar(MessageType tipo, long applicationId, Long proposalId, String token, Long interviewId) {
        JobApplication app = applicationService.buscar(applicationId);
        Vacancy vaga = vacancyService.buscar(app.vacancyId());
        TemplateData dados = dados(tipo, app, vaga, proposalId, token, interviewId);
        EmailContent conteudo = templates.render(tipo, dados);

        MessageStatus status = MessageStatus.ENVIADO;
        String erro = null;
        if (app.email() == null || app.email().isBlank()) {
            status = MessageStatus.FALHOU;
            erro = "Candidatura sem e-mail (não encontrado no currículo).";
        } else {
            try {
                sender.enviar(app.email(), conteudo.assunto(), conteudo.corpo());
            } catch (EmailException e) {
                status = MessageStatus.FALHOU;
                erro = e.getMessage();
            }
        }
        long id = messages.insert(applicationId, MessageDirection.ENVIADA, tipo, app.email(), conteudo.assunto(),
            conteudo.corpo(), status, erro, clock.instant());
        return new SendResult(id, status, erro);
    }

    /** Registra a resposta que o candidato deu pelo link (sensor do agente de comunicação). */
    public long registrarResposta(long proposalId) {
        Proposal proposta = proposals.findById(proposalId)
            .orElseThrow(() -> new NotFoundException("Proposta " + proposalId + " não encontrada."));
        String corpo;
        if (proposta.slotEscolhidoId() == null) {
            corpo = "O candidato informou que nenhum dos horários propostos serve.";
        } else {
            ProposalSlot slot = proposals.findSlot(proposta.slotEscolhidoId()).orElseThrow();
            corpo = "O candidato escolheu o horário: " + slot.inicio() + " (" + calendar.nome(slot.entrevistadorId()) + ").";
        }
        JobApplication app = applicationService.buscar(proposta.applicationId());
        return messages.insert(app.id(), MessageDirection.RECEBIDA, MessageType.RESPOSTA_CANDIDATO, null,
            "Resposta ao convite de entrevista", corpo, MessageStatus.RECEBIDO, null, clock.instant());
    }

    /** Entrevistas confirmadas nas próximas 24 h sem lembrete; já marca como lembradas para não repetir. */
    public List<Interview> reservarLembretesDevidos() {
        Instant agora = clock.instant();
        return interviews.findDueReminders(agora, agora.plus(Duration.ofHours(24))).stream()
            .filter(i -> interviews.markReminderSent(i.id()) == 1)
            .toList();
    }

    private TemplateData dados(MessageType tipo, JobApplication app, Vacancy vaga, Long proposalId, String token,
                               Long interviewId) {
        return switch (tipo) {
            case CONVITE, REAGENDAMENTO -> {
                Proposal proposta = proposals.findById(proposalId)
                    .orElseThrow(() -> new NotFoundException("Proposta " + proposalId + " não encontrada."));
                List<SlotView> horarios = proposals.findSlots(proposalId).stream().map(this::view).toList();
                yield new TemplateData(app.nome(), vaga.titulo(), horarios,
                    properties.baseUrl() + "/responder?token=" + token, proposta.expiraEm(), null);
            }
            case CONFIRMACAO, LEMBRETE, CANCELAMENTO -> {
                Interview entrevista = interviews.findById(interviewId)
                    .orElseThrow(() -> new NotFoundException("Entrevista " + interviewId + " não encontrada."));
                yield new TemplateData(app.nome(), vaga.titulo(), List.of(), null, null,
                    new SlotView(entrevista.inicio(), entrevista.fim(), calendar.nome(entrevista.entrevistadorId())));
            }
            default -> new TemplateData(app.nome(), vaga.titulo(), List.of(), null, null, null);
        };
    }

    private SlotView view(ProposalSlot slot) {
        return new SlotView(slot.inicio(), slot.fim(), calendar.nome(slot.entrevistadorId()));
    }
}
