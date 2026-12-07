package br.edu.sma.notification;

import br.edu.sma.candidate.Candidate;
import br.edu.sma.candidate.CandidateRepository;
import br.edu.sma.interview.Interview;
import br.edu.sma.interview.InterviewRepository;
import br.edu.sma.shared.error.NotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;

/**
 * Envia o email correspondente à etapa, registra o envio (com o erro técnico, se houver) e, nas etapas
 * finais, conclui a candidatura. Falha de SMTP não impede a conclusão do processo.
 */
@Service
public class NotificationService {
    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);

    private final CandidateRepository candidates;
    private final InterviewRepository interviews;
    private final NotificationRepository notifications;
    private final NotificationComposer composer;
    private final EmailSender sender;
    private final Clock clock;

    public NotificationService(CandidateRepository candidates, InterviewRepository interviews,
                               NotificationRepository notifications, NotificationComposer composer,
                               EmailSender sender, Clock clock) {
        this.candidates = candidates;
        this.interviews = interviews;
        this.notifications = notifications;
        this.composer = composer;
        this.sender = sender;
        this.clock = clock;
    }

    @Transactional
    public void notify(Integer candidateId, NotificationType type) {
        Candidate candidate = candidates.findById(candidateId)
                .orElseThrow(() -> new NotFoundException("Candidatura não encontrada: " + candidateId));
        Instant interviewAt = interviews.findByCandidateId(candidateId).map(Interview::getScheduledAt).orElse(null);
        EmailMessage message = composer.compose(type, new NotificationComposer.Recipient(
                candidate.getName(), candidate.getEmail(), candidate.getOpening().getTitle()), interviewAt);

        String error = null;
        try {
            sender.send(message);
        } catch (RuntimeException exception) {
            error = exception.getClass().getSimpleName() + ": " + exception.getMessage();
            log.warn("Falha ao enviar email {} para a candidatura {}: {}", type, candidateId, error);
        }
        notifications.save(new Notification(candidateId, type, message, Instant.now(clock), error));

        if (type.concludesProcess()) {
            candidate.conclude();
        }
    }
}
