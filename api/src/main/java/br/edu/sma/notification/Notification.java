package br.edu.sma.notification;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

/** Registro de um email enviado (ou tentado) ao candidato. Sem máquina de estados: só o erro técnico, se houve. */
@Entity
@Table(name = "notifications")
public class Notification {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "candidate_id", nullable = false, updatable = false)
    private Integer candidateId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private NotificationType type;

    @Column(nullable = false)
    private String recipient;

    @Column(nullable = false)
    private String subject;

    @Column(nullable = false, columnDefinition = "text")
    private String content;

    @Column(name = "sent_at", nullable = false)
    private Instant sentAt;

    @Column(columnDefinition = "text")
    private String error;

    protected Notification() {
    }

    public Notification(Integer candidateId, NotificationType type, EmailMessage message, Instant sentAt, String error) {
        this.candidateId = candidateId;
        this.type = type;
        this.recipient = message.to();
        this.subject = message.subject();
        this.content = message.body();
        this.sentAt = sentAt;
        this.error = error;
    }

    public Integer getId() { return id; }
    public Integer getCandidateId() { return candidateId; }
    public NotificationType getType() { return type; }
    public String getRecipient() { return recipient; }
    public String getSubject() { return subject; }
    public String getContent() { return content; }
    public Instant getSentAt() { return sentAt; }
    public String getError() { return error; }
}
