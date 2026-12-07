package br.edu.sma.service.analysis;

import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.store.embedding.CosineSimilarity;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

/**
 * Score por embeddings (LangChain4j): similaridade de cosseno entre o currículo e a vaga (descrição + requisitos),
 * normalizada de [-1, 1] para [0, 100] por ((c + 1) / 2) × 100.
 */
@Component
public class EmbeddingScoreModel implements IScoreModel {
    private static final int MAX_CHARS = 6000;

    private final EmbeddingModel embeddingModel;

    public EmbeddingScoreModel(EmbeddingModel embeddingModel) {
        this.embeddingModel = embeddingModel;
    }

    @Override
    public String name() {
        return "embeddings";
    }

    @Override
    public ScoreResult score(AnalysisInput input) throws ScoreException {
        try {
            Embedding curriculum = embeddingModel.embed(truncate(input.curriculumText())).content();
            Embedding opening = embeddingModel.embed(truncate(openingText(input))).content();
            return new ScoreResult(normalize(CosineSimilarity.between(curriculum, opening)));
        } catch (RuntimeException e) {
            throw new ScoreException("Falha ao gerar embeddings: " + e.getMessage(), e);
        }
    }

    /** Converte o cosseno de [-1, 1] para um score de [0, 100]. */
    static double normalize(double cosine) {
        double clamped = Math.max(-1.0, Math.min(1.0, cosine));
        return ((clamped + 1.0) / 2.0) * 100.0;
    }

    static String openingText(AnalysisInput input) {
        String requisites = input.requisites().stream()
                .map(AnalysisInput.RequisiteData::text)
                .collect(Collectors.joining(", "));
        return input.openingDescription() + "\nRequisitos: " + requisites;
    }

    private static String truncate(String text) {
        return text.length() <= MAX_CHARS ? text : text.substring(0, MAX_CHARS);
    }
}
