package br.edu.sma.shared;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class TextNormalizerTest {

    @Test
    void lowercasesAndRemovesAccents() {
        assertThat(TextNormalizer.normalize("  Ação   e ÇÃO\nJOSÉ ")).isEqualTo("acao e cao jose");
    }

    @Test
    void slugifiesNamesForObjectKeys() {
        assertThat(TextNormalizer.slug("José da Silva Júnior")).isEqualTo("jose-da-silva-junior");
        assertThat(TextNormalizer.slug("???")).isEqualTo("candidato");
    }
}
