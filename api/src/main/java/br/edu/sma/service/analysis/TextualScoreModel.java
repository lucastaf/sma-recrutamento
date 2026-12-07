package br.edu.sma.service.analysis;

import org.springframework.stereotype.Component;

import java.util.regex.Pattern;

/**
 * Score textual por requisito: normaliza currículo e requisito (minúsculas, sem acentos) e procura o requisito
 * como termo inteiro. Score = 100 × soma dos pesos encontrados / soma de todos os pesos.
 */
@Component
public class TextualScoreModel implements IScoreModel {
    @Override
    public String name() {
        return "textual";
    }

    @Override
    public ScoreResult score(AnalysisInput input) throws ScoreException {
        int total = 0;
        int found = 0;
        String curriculum = TextNormalizer.normalize(input.curriculumText());
        for (AnalysisInput.RequisiteData requisite : input.requisites()) {
            if (requisite.weight() < 0 || requisite.weight() > 100) {
                throw new ScoreException("Peso de requisito fora do intervalo 0–100: " + requisite.weight());
            }
            total += requisite.weight();
            if (contains(curriculum, TextNormalizer.normalize(requisite.text()))) {
                found += requisite.weight();
            }
        }
        if (total <= 0) {
            throw new ScoreException("A soma dos pesos dos requisitos deve ser maior que zero.");
        }
        return new ScoreResult(100.0 * found / total);
    }

    /** Termo inteiro: "java" não casa dentro de "javascript". */
    static boolean contains(String normalizedCurriculum, String normalizedRequisite) {
        if (normalizedRequisite.isEmpty()) {
            return false;
        }
        Pattern pattern = Pattern.compile("(?<![a-z0-9])" + Pattern.quote(normalizedRequisite) + "(?![a-z0-9])");
        return pattern.matcher(normalizedCurriculum).find();
    }
}
