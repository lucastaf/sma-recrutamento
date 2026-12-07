package br.edu.sma.model;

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

    @Column(name = "requirement", nullable = false, length = 255)
    private String text;

    @Column(nullable = false)
    private Integer weight;

    public Integer getId() { return id; }
    public Opening getOpening() { return opening; }
    public void setOpening(Opening opening) { this.opening = opening; }
    public String getText() { return text; }
    public void setText(String text) { this.text = text; }
    public Integer getWeight() { return weight; }
    public void setWeight(Integer weight) { this.weight = weight; }
}
