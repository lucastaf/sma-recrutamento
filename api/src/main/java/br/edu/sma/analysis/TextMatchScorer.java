package br.edu.sma.analysis;

import br.edu.sma.shared.TextNormalizer;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Score textual: cada requisito encontrado no currículo soma seu peso; o score é
 * 100 × (soma dos pesos encontrados) / (soma de todos os pesos). Currículo e requisito passam pela
 * mesma normalização (minúsculas, sem acentos) e o requisito precisa aparecer como termo inteiro,
 * para que "Java" não seja encontrado em "JavaScript".
 */
@Component
public class TextMatchScorer {

    public Result score(String resumeText, List<WeightedRequisite> requisites) {
        int totalWeight = requisites.stream().mapToInt(WeightedRequisite::weight).sum();
        if (totalWeight <= 0) {
            throw new IllegalArgumentException("A soma dos pesos dos requisitos deve ser maior que zero.");
        }
        String resume = TextNormalizer.normalize(resumeText);
        int foundWeight = 0;
        List<String> matched = new ArrayList<>();
        for (WeightedRequisite requisite : requisites) {
            if (contains(resume, TextNormalizer.normalize(requisite.text()))) {
                foundWeight += requisite.weight();
                matched.add(requisite.text());
            }
        }
        return new Result(100.0 * foundWeight / totalWeight, matched);
    }

    static boolean contains(String normalizedResume, String normalizedTerm) {
        if (normalizedTerm.isEmpty()) {
            return false;
        }
        Pattern term = Pattern.compile("(?<![\\p{L}\\p{N}])" + Pattern.quote(normalizedTerm) + "(?![\\p{L}\\p{N}])");
        return term.matcher(normalizedResume).find();
    }

    public record WeightedRequisite(String text, int weight) {}

    public record Result(double score, List<String> matchedRequisites) {}
}
