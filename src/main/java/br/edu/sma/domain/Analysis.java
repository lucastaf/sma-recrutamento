package br.edu.sma.domain;

import java.time.Instant;
import java.util.List;

/** Resultado da análise de um currículo, sempre identificando quem a produziu. */
public record Analysis(
    long applicationId,
    int nota,
    Recommendation recomendacao,
    String resumo,
    List<String> requisitosAtendidos,
    List<String> requisitosFaltantes,
    List<String> pontosFortes,
    List<String> pontosAtencao,
    String analisador,
    String modelo,
    Instant criadoEm
) {
}
