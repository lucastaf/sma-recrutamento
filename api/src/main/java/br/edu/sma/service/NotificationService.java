package br.edu.sma.service;

import br.edu.sma.model.Candidate;
import br.edu.sma.model.Notification;
import br.edu.sma.repository.NotificationRepository;
import br.edu.sma.repository.ScheduleRepository;
import br.edu.sma.service.notification.EmailTemplates;
import br.edu.sma.service.notification.NotificationType;
import br.edu.sma.support.SmaClock;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/** Envia os e-mails ao candidato (Spring Boot Starter Mail) e registra cada envio para auditoria. */
@Service
public class NotificationService {
    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);

    /** Resultado do envio; {@code error} é o erro técnico quando o e-mail não foi enviado. */
    public record SendResult(boolean sent, String error) {
    }

    private final JavaMailSender mailSender;
    private final CandidateService candidateService;
    private final ScheduleRepository schedules;
    private final NotificationRepository notifications;
    private final SmaClock clock;
    private final String from;

    public NotificationService(JavaMailSender mailSender, CandidateService candidateService,
                               ScheduleRepository schedules, NotificationRepository notifications,
                               SmaClock clock, @Value("${sma.mail.from}") String from) {
        this.mailSender = mailSender;
        this.candidateService = candidateService;
        this.schedules = schedules;
        this.notifications = notifications;
        this.clock = clock;
        this.from = from;
    }

    /**
     * Envia o e-mail, registra o envio (com o erro técnico, se houver) e, se {@code finalizes}, conclui a candidatura.
     * A candidatura é concluída mesmo se o envio falhar: o fluxo autônomo terminou e o erro fica registrado.
     */
    public SendResult send(Integer candidateId, NotificationType type, boolean finalizes) {
        Candidate candidate = candidateService.get(candidateId);
        LocalDateTime when = schedules.findByCandidateId(candidateId)
                .map(s -> s.getScheduleTime()).orElse(null);
        if (type == NotificationType.ENTREVISTA_MARCADA && when == null) {
            throw new IllegalStateException("Candidatura " + candidateId + " não tem entrevista agendada.");
        }
        EmailTemplates.Email email = EmailTemplates.render(type, candidate.getName(),
                candidate.getOpening().getTitle(), when);

        String error = null;
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(from);
            message.setTo(candidate.getEmail());
            message.setSubject(email.subject());
            message.setText(email.body());
            mailSender.send(message);
        } catch (RuntimeException e) {
            error = e.getClass().getSimpleName() + ": " + e.getMessage();
            log.warn("Falha ao enviar e-mail {} para {}: {}", type, candidate.getEmail(), error);
        }

        Notification record = new Notification();
        record.setCandidate(candidate);
        record.setRecipient(candidate.getEmail());
        record.setSubject(email.subject());
        record.setContent(email.body());
        record.setError(error);
        record.setCreatedAt(clock.now());
        notifications.save(record);

        if (finalizes) {
            candidateService.complete(candidateId);
        }
        return new SendResult(error == null, error);
    }

    public boolean alreadyNotified(Integer candidateId) {
        return notifications.existsByCandidateId(candidateId);
    }
}
