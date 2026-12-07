package br.edu.sma.service;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class CandidateServiceTest {
    @Test
    void nomeDoObjetoNaoTemAcentosNemEspacos() {
        assertThat(CandidateService.objectName("José da Conceição")).isEqualTo("Jose-da-Conceicao");
        assertThat(CandidateService.objectName("  ../etc/passwd  ")).isEqualTo("etc-passwd");
        assertThat(CandidateService.objectName("???")).isEqualTo("candidato");
    }
}
