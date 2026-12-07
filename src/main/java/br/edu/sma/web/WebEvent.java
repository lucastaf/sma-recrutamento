package br.edu.sma.web;

/**
 * Eventos entregues pela API ao agente portal por O2A (object-to-agent).
 * A API não conhece ACL nem DF: só descreve o que aconteceu no mundo externo.
 */
public sealed interface WebEvent {

    record CurriculoEnviado(long applicationId) implements WebEvent {
    }

    record CandidatoSelecionado(long applicationId) implements WebEvent {
    }

    record CandidatoRejeitado(long applicationId) implements WebEvent {
    }

    record NovaProposta(long applicationId) implements WebEvent {
    }

    record ReagendarEntrevista(long interviewId) implements WebEvent {
    }

    record CancelarEntrevista(long interviewId) implements WebEvent {
    }

    record RespostaCandidato(long proposalId) implements WebEvent {
    }
}
