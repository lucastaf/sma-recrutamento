package br.edu.sma.opening;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "openings_requirements")
public class Requisite {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "requisite_id")
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "opening_id", nullable = false)
    private Opening opening;

    @Column(name = "requirement", nullable = false)
    private String text;

    /** Peso inteiro entre 0 e 100. */
    @Column(nullable = false)
    private int weight;

    protected Requisite() {
    }

    public Requisite(String text, int weight) {
        if (weight < 0 || weight > 100) {
            throw new IllegalArgumentException("O peso do requisito deve estar entre 0 e 100.");
        }
        this.text = text.trim();
        this.weight = weight;
    }

    void attachTo(Opening opening) {
        this.opening = opening;
    }

    public Integer getId() { return id; }
    public String getText() { return text; }
    public int getWeight() { return weight; }
}
