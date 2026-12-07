package br.edu.sma.domain;

import java.time.Instant;
import java.util.List;

/** Vaga aberta, com os requisitos usados na análise dos currículos. */
public record Vacancy(long id, String titulo, String descricao, List<String> requisitos, Instant criadoEm) {
}
