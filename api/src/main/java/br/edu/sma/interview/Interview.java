package br.edu.sma.interview;

import br.edu.sma.candidate.Candidate;
import br.edu.sma.opening.Opening;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.time.Instant;

/** Entrevista de uma hora. O único estado é realizada/não realizada; ambas contam no limite da vaga. */
@Entity
@Table(name = "interviews")
public class Interview {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "opening_id", nullable = false, updatable = false)
    private Opening opening;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "candidate_id", nullable = false, updatable = false)
    private Candidate candidate;

    @Column(name = "scheduled_at", nullable = false, updatable = false)
    private Instant scheduledAt;

    @Column(nullable = false)
    private boolean done;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected Interview() {
    }

    public Interview(Candidate candidate, Instant scheduledAt) {
        this.candidate = candidate;
        this.opening = candidate.getOpening();
        this.scheduledAt = scheduledAt;
        this.done = false;
    }

    @PrePersist
    void onCreate() {
        createdAt = Instant.now();
    }

    public Instant endsAt() {
        return scheduledAt.plus(InterviewCalendar.SLOT_DURATION);
    }

    public Integer getId() { return id; }
    public Opening getOpening() { return opening; }
    public Candidate getCandidate() { return candidate; }
    public Instant getScheduledAt() { return scheduledAt; }
    public boolean isDone() { return done; }
    public void setDone(boolean done) { this.done = done; }
}
