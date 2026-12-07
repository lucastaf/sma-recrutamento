package br.edu.sma.web.dto;

/** Espelhado em frontend/src/api/types.ts (UploadResultado). */
public record UploadResultadoDto(String arquivo, boolean sucesso, Long candidaturaId, String erro) {
}
