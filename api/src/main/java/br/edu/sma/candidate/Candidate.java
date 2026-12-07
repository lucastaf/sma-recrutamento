package br.edu.sma.candidate;

import br.edu.sma.opening.Opening;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.Instant;

/** Candidatura: sempre vinculada a uma vaga, com status somente em andamento ou concluído. */
@Entity
@Table(name = "candidates")
public class Candidate {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "opening_id", nullable = false, updatable = false)
    private Opening opening;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String email;

    @Column(name = "curriculum_text", columnDefinition = "text")
    private String resumeText;

    /** Object key do PDF original no MinIO. */
    @Column(name = "curriculum_path")
    private String resumeObjectKey;

    @Column(name = "applied_at", nullable = false, updatable = false)
    private Instant appliedAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private CandidateStatus status;

    protected Candidate() {
    }

    public Candidate(Opening opening, String name, String email, Instant appliedAt) {
        this.opening = opening;
        this.name = name.trim();
        this.email = email.trim();
        this.appliedAt = appliedAt;
        this.status = CandidateStatus.EM_ANDAMENTO;
    }

    public void attachResume(String objectKey) {
        this.resumeObjectKey = objectKey;
    }

    public void recordResumeText(String text) {
        this.resumeText = text;
    }

    public void conclude() {
        this.status = CandidateStatus.CONCLUIDO;
    }

    public boolean hasResumeText() {
        return resumeText != null && !resumeText.isBlank();
    }

    public Integer getId() { return id; }
    public Opening getOpening() { return opening; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getResumeText() { return resumeText; }
    public String getResumeObjectKey() { return resumeObjectKey; }
    public Instant getAppliedAt() { return appliedAt; }
    public CandidateStatus getStatus() { return status; }
}
