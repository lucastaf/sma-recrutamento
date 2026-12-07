package br.edu.sma.communication.payload;

/** Resultado simples (INFORM / FAILURE) devolvido ao agente que fez o pedido. */
public record Report(Integer candidateId, String detail) {
}
