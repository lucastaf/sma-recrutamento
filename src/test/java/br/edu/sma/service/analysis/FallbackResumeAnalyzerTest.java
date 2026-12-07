package br.edu.sma.service.analysis;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.Test;

import br.edu.sma.domain.Vacancy;

class FallbackResumeAnalyzerTest {
    private final Vacancy vaga = new Vacancy(1, "Vaga", "", List.of("Java"), Instant.EPOCH);

    private static ResumeAnalysisResult resultado(int nota) {
        return new ResumeAnalysisResult("Ana", null, null, nota, "ALTA", "ok", List.of("Java"), List.of(),
            List.of(), List.of());
    }

    private static IResumeAnalyzer analisador(String nome, ResumeAnalysisResult resultado) {
        return new IResumeAnalyzer() {
            @Override
            public String nome() {
                return nome;
            }

            @Override
            public AnalysisOutcome analyze(Vacancy v, String texto) {
                return new AnalysisOutcome(resultado, nome, "modelo-" + nome);
            }
        };
    }

    private static final IResumeAnalyzer FALHA = new IResumeAnalyzer() {
        @Override
        public String nome() {
            return "claude";
        }

        @Override
        public AnalysisOutcome analyze(Vacancy v, String texto) throws ResumeAnalysisException {
            throw new ResumeAnalysisException("sem credencial");
        }
    };

    @Test
    void usaOPrincipalQuandoEleFunciona() throws Exception {
        var fallback = new FallbackResumeAnalyzer(analisador("claude", resultado(90)), analisador("palavras-chave", resultado(10)));

        AnalysisOutcome outcome = fallback.analyze(vaga, "Java");

        assertThat(outcome.analisador()).isEqualTo("claude");
        assertThat(outcome.resultado().nota()).isEqualTo(90);
    }

    @Test
    void usaAReservaEAvisaQuandoOPrincipalFalha() throws Exception {
        var fallback = new FallbackResumeAnalyzer(FALHA, analisador("palavras-chave", resultado(10)));

        AnalysisOutcome outcome = fallback.analyze(vaga, "Java");

        assertThat(outcome.analisador()).isEqualTo("palavras-chave");
        assertThat(outcome.resultado().nota()).isEqualTo(10);
        assertThat(outcome.resultado().pontosAtencao()).singleElement().asString().contains("claude indisponível");
        assertThat(fallback.nome()).isEqualTo("claude+palavras-chave");
    }

    @Test
    void falhaDaReservaPropagaComErro() {
        var fallback = new FallbackResumeAnalyzer(FALHA, FALHA);

        org.assertj.core.api.Assertions.assertThatThrownBy(() -> fallback.analyze(vaga, "Java"))
            .isInstanceOf(ResumeAnalysisException.class);
    }
}
