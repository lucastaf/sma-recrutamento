package br.edu.sma.service.analysis;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonPropertyDescription;

/**
 * Saída estruturada da análise. Para a Claude, o schema JSON é derivado deste record.
 */
public record ResumeAnalysisResult(
    @JsonPropertyDescription("Nome completo do candidato, como aparece no currículo, ou null se não houver")
    String nome,
    @JsonPropertyDescription("E-mail do candidato, ou null se não houver")
    String email,
    @JsonPropertyDescription("Telefone do candidato, ou null se não houver")
    String telefone,
    @JsonPropertyDescription("Nota de aderência à vaga, inteiro de 0 a 100")
    int nota,
    @JsonPropertyDescription("Recomendação para o RH: ALTA, MEDIA ou BAIXA")
    String recomendacao,
    @JsonPropertyDescription("Justificativa curta da nota, em português, com no máximo 3 frases")
    String resumo,
    @JsonPropertyDescription("Requisitos da vaga que o currículo atende, usando o texto do requisito")
    List<String> requisitosAtendidos,
    @JsonPropertyDescription("Requisitos da vaga que o currículo não evidencia, usando o texto do requisito")
    List<String> requisitosFaltantes,
    @JsonPropertyDescription("Pontos fortes relevantes para a vaga")
    List<String> pontosFortes,
    @JsonPropertyDescription("Pontos que o RH deve verificar na entrevista")
    List<String> pontosAtencao
) {
}
