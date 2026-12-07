package br.edu.sma.service.analysis;

import java.util.List;

/** Dados que os modelos de score recebem: currículo e vaga. */
public record AnalysisInput(String curriculumText, String openingDescription, List<RequisiteData> requisites) {
    public record RequisiteData(String text, int weight) {
    }
}
