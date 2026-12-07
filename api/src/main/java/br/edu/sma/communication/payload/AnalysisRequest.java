package br.edu.sma.communication.payload;

import java.util.List;

/** Extração → Análise: o texto extraído e os dados da vaga necessários para os três scores. */
public record AnalysisRequest(Integer candidateId, String curriculumText, OpeningData opening) {
    public record OpeningData(String description, int minScore, List<RequisiteData> requisites) {
    }

    public record RequisiteData(String text, int weight) {
    }
}
