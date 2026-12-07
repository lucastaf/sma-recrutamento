package br.edu.sma.service.analysis;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.Test;

import br.edu.sma.domain.Vacancy;

class KeywordResumeAnalyzerTest {
    private final KeywordResumeAnalyzer analyzer = new KeywordResumeAnalyzer();
    private final Vacancy vaga = new Vacancy(1, "Back-end", "", List.of("Java", "Spring Boot", "Comunicação", "Kubernetes"),
        Instant.EPOCH);

    @Test
    void calculaNotaPelosRequisitosEncontrados() {
        String curriculo = """
            Maria Silva
            maria.silva@exemplo.com | (11) 98765-4321
            Desenvolvedora JAVA com Spring Boot. Boa comunicacao com o time.
            """;

        AnalysisOutcome outcome = analyzer.analyze(vaga, curriculo);
        ResumeAnalysisResult r = outcome.resultado();

        assertThat(r.nota()).isEqualTo(75);
        assertThat(r.recomendacao()).isEqualTo("ALTA");
        assertThat(r.requisitosAtendidos()).containsExactly("Java", "Spring Boot", "Comunicação");
        assertThat(r.requisitosFaltantes()).containsExactly("Kubernetes");
        assertThat(outcome.analisador()).isEqualTo("palavras-chave");
        assertThat(outcome.modelo()).isNull();
    }

    @Test
    void extraiDadosDeContato() {
        ResumeAnalysisResult r = analyzer.analyze(vaga, """

            Maria Silva
            maria.silva@exemplo.com | (11) 98765-4321
            """).resultado();

        assertThat(r.nome()).isEqualTo("Maria Silva");
        assertThat(r.email()).isEqualTo("maria.silva@exemplo.com");
        assertThat(r.telefone()).isEqualTo("(11) 98765-4321");
    }

    @Test
    void curriculoSemRequisitosTemNotaBaixa() {
        ResumeAnalysisResult r = analyzer.analyze(vaga, "João\nDesigner gráfico, Figma e Photoshop.").resultado();

        assertThat(r.nota()).isZero();
        assertThat(r.recomendacao()).isEqualTo("BAIXA");
        assertThat(r.email()).isNull();
    }

    @Test
    void requisitoComVariasPalavrasPrecisaDePeloMenosMetade() {
        assertThat(KeywordResumeAnalyzer.matches("Spring Boot", java.util.Set.of("spring"))).isTrue();
        assertThat(KeywordResumeAnalyzer.matches("Testes automatizados com JUnit", java.util.Set.of("junit"))).isFalse();
    }
}
