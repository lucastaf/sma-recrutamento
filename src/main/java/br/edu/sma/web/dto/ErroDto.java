package br.edu.sma.web.dto;

/** Formato único de erro da API: { "erro": "mensagem" }. */
public record ErroDto(String erro) {
}
