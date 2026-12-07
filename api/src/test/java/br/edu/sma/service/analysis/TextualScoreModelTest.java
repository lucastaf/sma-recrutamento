package br.edu.sma.service.analysis;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import org.junit.jupiter.api.Test;

class TextualScoreModelTest {
    private final TextualScoreModel model = new TextualScoreModel();

    private static AnalysisInput input(String curriculum, AnalysisInput.RequisiteData... requisites) {
        return new AnalysisInput(curriculum, "descrição", List.of(requisites));
    }

    @Test
    void somaDosPesosEncontradosSobreOTotal() throws Exception {
        var in = input("Experiência com Java e Docker.",
                new AnalysisInput.RequisiteData("Java", 50),
                new AnalysisInput.RequisiteData("Docker", 25),
                new AnalysisInput.RequisiteData("Kubernetes", 25));

        assertThat(model.score(in).score()).isEqualTo(75.0);
    }

    @Test
    void ignoraCaixaEAcentos() throws Exception {
        var in = input("DESENVOLVEDOR com EXPERIENCIA em Comunicação",
                new AnalysisInput.RequisiteData("experiência", 10),
                new AnalysisInput.RequisiteData("comunicacao", 10));

        assertThat(model.score(in).score()).isEqualTo(100.0);
    }

    @Test
    void requisitoNaoEncontradoContribuiZero() throws Exception {
        var in = input("Designer gráfico", new AnalysisInput.RequisiteData("Java", 100));

        assertThat(model.score(in).score()).isZero();
    }

    @Test
    void javaNaoCasaDentroDeJavascript() throws Exception {
        var in = input("Programo em JavaScript e TypeScript.", new AnalysisInput.RequisiteData("Java", 100));

        assertThat(model.score(in).score()).isZero();
    }

    @Test
    void requisitoComPontuacaoEMultiplasPalavras() throws Exception {
        var in = input("Sei Spring Boot, SQL; Testes   automatizados.",
                new AnalysisInput.RequisiteData("spring boot", 10),
                new AnalysisInput.RequisiteData("SQL", 10),
                new AnalysisInput.RequisiteData("Testes automatizados", 10));

        assertThat(model.score(in).score()).isEqualTo(100.0);
    }

    @Test
    void pesoZeroNaoContaMasNaoQuebra() throws Exception {
        var in = input("Java", new AnalysisInput.RequisiteData("Java", 40), new AnalysisInput.RequisiteData("Go", 0));

        assertThat(model.score(in).score()).isEqualTo(100.0);
    }

    @Test
    void somaDePesosZeroEPesoForaDaFaixaFalham() {
        assertThatThrownBy(() -> model.score(input("Java", new AnalysisInput.RequisiteData("Java", 0))))
                .isInstanceOf(ScoreException.class);
        assertThatThrownBy(() -> model.score(input("Java", new AnalysisInput.RequisiteData("Java", 101))))
                .isInstanceOf(ScoreException.class);
        assertThatThrownBy(() -> model.score(input("Java", new AnalysisInput.RequisiteData("Java", -1))))
                .isInstanceOf(ScoreException.class);
    }
}
