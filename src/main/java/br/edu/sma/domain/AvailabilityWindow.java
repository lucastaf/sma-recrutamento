package br.edu.sma.domain;

import java.time.DayOfWeek;
import java.time.LocalTime;

/** Janela semanal de disponibilidade, no fuso configurado em sma.timezone. */
public record AvailabilityWindow(DayOfWeek dia, LocalTime inicio, LocalTime fim) {
}
