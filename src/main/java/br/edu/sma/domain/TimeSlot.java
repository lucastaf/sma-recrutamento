package br.edu.sma.domain;

import java.time.Instant;

/** Intervalo de tempo de um entrevistador. */
public record TimeSlot(String entrevistadorId, Instant inicio, Instant fim) {

    /** Sobreposição de horário, independente do entrevistador. */
    public boolean overlapsTime(TimeSlot other) {
        return inicio.isBefore(other.fim) && other.inicio.isBefore(fim);
    }

    /** Sobreposição para o mesmo entrevistador (conflito de agenda). */
    public boolean conflictsWith(TimeSlot other) {
        return entrevistadorId.equals(other.entrevistadorId) && overlapsTime(other);
    }
}
