package br.edu.sma.domain;

import java.time.Instant;

/** Comunicação com o candidato (enviada pelo agente ou recebida pelo link de resposta). */
public record CandidateMessage(
    long id,
    long applicationId,
    MessageDirection direcao,
    MessageType tipo,
    String para,
    String assunto,
    String corpo,
    MessageStatus status,
    String erro,
    Instant criadoEm
) {
}
