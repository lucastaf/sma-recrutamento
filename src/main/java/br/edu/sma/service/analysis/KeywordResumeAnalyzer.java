package br.edu.sma.service.analysis;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import br.edu.sma.domain.Recommendation;
import br.edu.sma.domain.Vacancy;

/**
 * Análise aproximada por palavras-chave: verifica quais requisitos aparecem no texto.
 * Não considera sinônimos, contexto nem nível de experiência. É a reserva quando a LLM não está disponível.
 */
public class KeywordResumeAnalyzer implements IResumeAnalyzer {
    public static final String NOME = "palavras-chave";

    private static final Pattern EMAIL = Pattern.compile("[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+");
    private static final Pattern PHONE = Pattern.compile("(\\+?55\\s?)?\\(?\\d{2}\\)?\\s?9?\\d{4}[-\\s]?\\d{4}");
    private static final Pattern TOKEN_SPLIT = Pattern.compile("[^a-z0-9+#.]+");
    private static final Set<String> STOPWORDS = Set.of(
        "a", "o", "as", "os", "e", "ou", "de", "da", "do", "das", "dos", "em", "no", "na", "nos", "nas", "com",
        "para", "por", "um", "uma", "experiencia", "conhecimento", "conhecimentos", "anos", "ano", "nivel",
        "avancado", "basico", "intermediario", "desejavel", "obrigatorio", "solido", "solida", "boa", "bom",
        "pratica", "praticas", "dominio", "minimo", "mais", "superior", "completo", "cursando", "area");

    @Override
    public String nome() {
        return NOME;
    }

    @Override
    public AnalysisOutcome analyze(Vacancy vaga, String textoCurriculo) {
        String texto = normalize(textoCurriculo);
        Set<String> palavras = Set.copyOf(Arrays.asList(TOKEN_SPLIT.split(texto)));

        List<String> atendidos = new ArrayList<>();
        List<String> faltantes = new ArrayList<>();
        for (String requisito : vaga.requisitos()) {
            if (matches(requisito, palavras)) {
                atendidos.add(requisito);
            } else {
                faltantes.add(requisito);
            }
        }
        int total = vaga.requisitos().size();
        int nota = total == 0 ? 0 : Math.round(100f * atendidos.size() / total);

        var resultado = new ResumeAnalysisResult(
            extractName(textoCurriculo),
            find(EMAIL, textoCurriculo),
            find(PHONE, textoCurriculo),
            nota,
            Recommendation.fromScore(nota).name(),
            "Análise aproximada por palavras-chave: %d de %d requisitos encontrados no texto do currículo."
                .formatted(atendidos.size(), total),
            atendidos,
            faltantes,
            atendidos.isEmpty() ? List.of() : List.of("Menciona: " + String.join(", ", atendidos)),
            List.of("Análise automática simples: não considera sinônimos, contexto nem nível de experiência."));
        return new AnalysisOutcome(resultado, NOME, null);
    }

    /** Um requisito é atendido se pelo menos metade das suas palavras relevantes aparece no currículo. */
    static boolean matches(String requisito, Set<String> palavrasCurriculo) {
        List<String> termos = Arrays.stream(TOKEN_SPLIT.split(normalize(requisito)))
            .map(KeywordResumeAnalyzer::trimPunctuation)
            .filter(t -> t.length() >= 2 && !STOPWORDS.contains(t))
            .toList();
        if (termos.isEmpty()) {
            return false;
        }
        long encontrados = termos.stream()
            .filter(t -> palavrasCurriculo.contains(t) || palavrasCurriculo.contains(t + "."))
            .count();
        return encontrados * 2 >= termos.size();
    }

    static String normalize(String text) {
        String semAcento = Normalizer.normalize(text == null ? "" : text, Normalizer.Form.NFD)
            .replaceAll("\\p{M}", "");
        return semAcento.toLowerCase();
    }

    private static String trimPunctuation(String token) {
        return token.replaceAll("^\\.+|\\.+$", "");
    }

    private static String find(Pattern pattern, String text) {
        Matcher m = pattern.matcher(text == null ? "" : text);
        return m.find() ? m.group().trim() : null;
    }

    private static String extractName(String text) {
        if (text == null) {
            return null;
        }
        return text.lines()
            .map(String::trim)
            .filter(l -> !l.isEmpty())
            .findFirst()
            .filter(l -> l.length() <= 80 && !l.contains("@") && !l.matches(".*\\d{3,}.*"))
            .orElse(null);
    }
}
