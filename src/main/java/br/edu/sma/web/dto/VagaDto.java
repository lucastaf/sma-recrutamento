package br.edu.sma.web.dto;

import java.time.Instant;
import java.util.List;

import br.edu.sma.domain.Vacancy;

/** Espelhado em frontend/src/api/types.ts (Vaga). */
public record VagaDto(long id, String titulo, String descricao, List<String> requisitos, Instant criadoEm) {
    public static VagaDto of(Vacancy v) {
        return new VagaDto(v.id(), v.titulo(), v.descricao(), v.requisitos(), v.criadoEm());
    }
}
