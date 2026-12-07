package br.edu.sma.opening;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "openings")
public class Opening {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false, columnDefinition = "text")
    private String description;

    @Column(name = "max_interviews", nullable = false)
    private int maxInterviews;

    @Column(name = "min_score", nullable = false)
    private int minScore;

    @Column(nullable = false)
    private boolean open;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @OneToMany(mappedBy = "opening", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id")
    private List<Requisite> requisites = new ArrayList<>();

    protected Opening() {
    }

    public Opening(String title, String description, int minScore, int maxInterviews, boolean open) {
        update(title, description, minScore, maxInterviews, open);
    }

    @PrePersist
    void onCreate() {
        createdAt = Instant.now();
    }

    public void update(String title, String description, int minScore, int maxInterviews, boolean open) {
        this.title = title;
        this.description = description;
        this.minScore = minScore;
        this.maxInterviews = maxInterviews;
        this.open = open;
    }

    /** Substitui todos os requisitos; a soma dos pesos precisa ser positiva para o score textual existir. */
    public void replaceRequisites(List<Requisite> newRequisites) {
        int totalWeight = newRequisites.stream().mapToInt(Requisite::getWeight).sum();
        if (newRequisites.isEmpty() || totalWeight <= 0) {
            throw new IllegalArgumentException("A soma dos pesos dos requisitos deve ser maior que zero.");
        }
        requisites.clear();
        newRequisites.forEach(requisite -> {
            requisite.attachTo(this);
            requisites.add(requisite);
        });
    }

    /** Aprovação para entrevista exige score estritamente maior que o mínimo. */
    public boolean approves(double finalScore) {
        return finalScore > minScore;
    }

    public Integer getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public int getMaxInterviews() { return maxInterviews; }
    public int getMinScore() { return minScore; }
    public boolean isOpen() { return open; }
    public void setOpen(boolean open) { this.open = open; }
    public Instant getCreatedAt() { return createdAt; }
    public List<Requisite> getRequisites() { return List.copyOf(requisites); }
}
