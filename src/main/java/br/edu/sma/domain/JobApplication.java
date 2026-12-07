package br.edu.sma.domain;

import java.time.Instant;

/** Candidatura: um currículo enviado para uma vaga. */
public record JobApplication(
    long id,
    long vacancyId,
    String arquivoNome,
    String arquivoArmazenado,
    String textoCurriculo,
    String nome,
    String email,
    String telefone,
    ApplicationStatus status,
    Instant atualizadoEm,
    Instant criadoEm
) {
    public String nomeOuArquivo() {
        return nome != null && !nome.isBlank() ? nome : arquivoNome;
    }
}
