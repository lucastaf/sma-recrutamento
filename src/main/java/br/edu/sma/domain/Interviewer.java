package br.edu.sma.domain;

import java.util.List;

/** Entrevistador e suas janelas semanais de disponibilidade. */
public record Interviewer(String id, String nome, String email, List<AvailabilityWindow> disponibilidade) {
}
