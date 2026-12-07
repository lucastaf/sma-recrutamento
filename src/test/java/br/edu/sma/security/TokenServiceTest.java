package br.edu.sma.security;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.HashSet;
import java.util.Set;

import org.junit.jupiter.api.Test;

class TokenServiceTest {
    private final TokenService tokens = new TokenService();

    @Test
    void tokenTem256BitsEmBase64Url() {
        String token = tokens.newToken();

        assertThat(token).hasSize(43).matches("[A-Za-z0-9_-]+");
    }

    @Test
    void tokensSaoUnicos() {
        Set<String> gerados = new HashSet<>();
        for (int i = 0; i < 1000; i++) {
            gerados.add(tokens.newToken());
        }
        assertThat(gerados).hasSize(1000);
    }

    @Test
    void hashEDeterministicoENaoRevelaOToken() {
        String token = tokens.newToken();

        assertThat(tokens.hash(token)).isEqualTo(tokens.hash(token)).hasSize(64).matches("[0-9a-f]+")
            .doesNotContain(token);
        assertThat(tokens.hash(token)).isNotEqualTo(tokens.hash(token + "x"));
    }
}
