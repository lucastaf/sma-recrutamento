package br.edu.sma.service.email;

import java.time.Instant;
import java.util.List;

/** Dados usados para montar os e-mails. Campos não usados por um tipo de mensagem podem ser nulos. */
public record TemplateData(
    String nomeCandidato,
    String tituloVaga,
    List<SlotView> horarios,
    String linkResposta,
    Instant linkExpiraEm,
    SlotView entrevista
) {
    public record SlotView(Instant inicio, Instant fim, String entrevistador) {
    }
}
