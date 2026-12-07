package br.edu.sma.domain;

import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

/**
 * Estados de uma candidatura e as transições permitidas.
 *
 * <p>Cada transição tem um agente responsável (ver docs/SMA.md):
 * análise (RECEBIDO → EM_ANALISE → ANALISADO | ERRO_ANALISE), portal/RH
 * (ANALISADO → SELECIONADO | REJEITADO) e agendamento (SELECIONADO → AGUARDANDO_CANDIDATO
 * → ENTREVISTA_AGENDADA, além de reagendar e cancelar).
 */
public enum ApplicationStatus {
    RECEBIDO,
    EM_ANALISE,
    ANALISADO,
    ERRO_ANALISE,
    SELECIONADO,
    AGUARDANDO_CANDIDATO,
    ENTREVISTA_AGENDADA,
    REJEITADO;

    private static final Map<ApplicationStatus, Set<ApplicationStatus>> TRANSITIONS = Map.of(
        RECEBIDO, EnumSet.of(EM_ANALISE),
        EM_ANALISE, EnumSet.of(ANALISADO, ERRO_ANALISE),
        ERRO_ANALISE, EnumSet.of(EM_ANALISE),
        ANALISADO, EnumSet.of(SELECIONADO, REJEITADO),
        SELECIONADO, EnumSet.of(AGUARDANDO_CANDIDATO, REJEITADO),
        AGUARDANDO_CANDIDATO, EnumSet.of(ENTREVISTA_AGENDADA),
        ENTREVISTA_AGENDADA, EnumSet.of(AGUARDANDO_CANDIDATO, SELECIONADO),
        REJEITADO, EnumSet.noneOf(ApplicationStatus.class)
    );

    public boolean canTransitionTo(ApplicationStatus target) {
        return TRANSITIONS.get(this).contains(target);
    }
}
