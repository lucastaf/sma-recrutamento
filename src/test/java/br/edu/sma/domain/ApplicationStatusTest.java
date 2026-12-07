package br.edu.sma.domain;

import static br.edu.sma.domain.ApplicationStatus.*;
import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class ApplicationStatusTest {

    @Test
    void caminhoFelizEValido() {
        assertThat(RECEBIDO.canTransitionTo(EM_ANALISE)).isTrue();
        assertThat(EM_ANALISE.canTransitionTo(ANALISADO)).isTrue();
        assertThat(ANALISADO.canTransitionTo(SELECIONADO)).isTrue();
        assertThat(SELECIONADO.canTransitionTo(AGUARDANDO_CANDIDATO)).isTrue();
        assertThat(AGUARDANDO_CANDIDATO.canTransitionTo(ENTREVISTA_AGENDADA)).isTrue();
    }

    @Test
    void reagendarECancelarSaoPermitidos() {
        assertThat(ENTREVISTA_AGENDADA.canTransitionTo(AGUARDANDO_CANDIDATO)).isTrue();
        assertThat(ENTREVISTA_AGENDADA.canTransitionTo(SELECIONADO)).isTrue();
        assertThat(ERRO_ANALISE.canTransitionTo(EM_ANALISE)).isTrue();
    }

    @Test
    void transicoesInvalidasSaoRecusadas() {
        assertThat(RECEBIDO.canTransitionTo(SELECIONADO)).isFalse();
        assertThat(ANALISADO.canTransitionTo(ENTREVISTA_AGENDADA)).isFalse();
        assertThat(REJEITADO.canTransitionTo(SELECIONADO)).isFalse();
        for (ApplicationStatus destino : ApplicationStatus.values()) {
            assertThat(REJEITADO.canTransitionTo(destino)).as("REJEITADO é final").isFalse();
        }
    }
}
