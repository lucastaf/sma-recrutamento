package br.edu.sma.service.scheduling;

import java.util.List;
import java.util.Optional;

import br.edu.sma.domain.Interviewer;

/** Fonte da disponibilidade dos entrevistadores (sensor do agente de agendamento). */
public interface IInterviewerCalendar {

    List<Interviewer> entrevistadores();

    default Optional<Interviewer> buscar(String id) {
        return entrevistadores().stream().filter(i -> i.id().equals(id)).findFirst();
    }

    default String nome(String id) {
        return buscar(id).map(Interviewer::nome).orElse(id);
    }
}
