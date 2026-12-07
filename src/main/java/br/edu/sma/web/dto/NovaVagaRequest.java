package br.edu.sma.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record NovaVagaRequest(
    @NotBlank(message = "Informe o título da vaga.") @Size(max = 200) String titulo,
    @Size(max = 5000) String descricao,
    @NotBlank(message = "Informe os requisitos (um por linha).") @Size(max = 5000) String requisitos
) {
}
