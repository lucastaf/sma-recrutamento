package br.edu.sma.web.dto;

import java.time.Instant;

/** Espelhado em frontend/src/api/types.ts (Mensagem). */
public record MensagemDto(
    long id,
    long candidaturaId,
    String candidato,
    String direcao,
    String tipo,
    String para,
    String assunto,
    String corpo,
    String status,
    String erro,
    Instant criadoEm
) {
}
