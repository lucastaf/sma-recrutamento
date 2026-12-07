package br.edu.sma.service.scheduling;

import java.time.Instant;
import java.util.Collection;
import java.util.List;

import br.edu.sma.domain.Interviewer;
import br.edu.sma.domain.TimeSlot;

/** Estratégia para encontrar horários livres de entrevista. */
public interface ISlotFinder {

    /**
     * @param ocupados  horários já ocupados (entrevistas confirmadas e reservas de outras propostas)
     * @param recusados horários que o candidato já recusou (excluídos para qualquer entrevistador)
     */
    List<TimeSlot> encontrar(List<Interviewer> entrevistadores, Collection<TimeSlot> ocupados,
                             Collection<TimeSlot> recusados, Instant agora, int quantidade);
}
