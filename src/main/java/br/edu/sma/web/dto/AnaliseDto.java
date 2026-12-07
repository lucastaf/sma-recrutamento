package br.edu.sma.web.dto;

import java.time.Instant;
import java.util.List;

import br.edu.sma.domain.Analysis;

/** Espelhado em frontend/src/api/types.ts (Analise). */
public record AnaliseDto(
    int nota,
    String recomendacao,
    String resumo,
    List<String> requisitosAtendidos,
    List<String> requisitosFaltantes,
    List<String> pontosFortes,
    List<String> pontosAtencao,
    String analisador,
    String modelo,
    Instant criadoEm
) {
    public static AnaliseDto of(Analysis a) {
        return new AnaliseDto(a.nota(), a.recomendacao().name(), a.resumo(), a.requisitosAtendidos(),
            a.requisitosFaltantes(), a.pontosFortes(), a.pontosAtencao(), a.analisador(), a.modelo(), a.criadoEm());
    }
}
