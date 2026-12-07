package br.edu.sma.web.dto;

import java.time.Instant;

/** Espelhado em frontend/src/api/types.ts (Candidatura). Não expõe caminhos de arquivo. */
public record CandidaturaDto(
    long id,
    long vagaId,
    String vagaTitulo,
    String arquivoNome,
    String nome,
    String email,
    String telefone,
    String status,
    Instant criadoEm,
    Instant atualizadoEm,
    AnaliseDto analise
) {
}
