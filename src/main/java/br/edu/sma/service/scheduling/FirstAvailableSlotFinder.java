package br.edu.sma.service.scheduling;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import br.edu.sma.domain.AvailabilityWindow;
import br.edu.sma.domain.Interviewer;
import br.edu.sma.domain.TimeSlot;

/**
 * Gera horários de {@code duracao} nos próximos {@code diasUteis} dias úteis (a partir de amanhã),
 * a partir das janelas semanais dos entrevistadores, e devolve os primeiros livres, preferindo dias diferentes.
 */
public class FirstAvailableSlotFinder implements ISlotFinder {
    private final ZoneId zone;
    private final Duration duracao;
    private final int diasUteis;

    public FirstAvailableSlotFinder(ZoneId zone, Duration duracao, int diasUteis) {
        this.zone = zone;
        this.duracao = duracao;
        this.diasUteis = diasUteis;
    }

    @Override
    public List<TimeSlot> encontrar(List<Interviewer> entrevistadores, Collection<TimeSlot> ocupados,
                                    Collection<TimeSlot> recusados, Instant agora, int quantidade) {
        List<TimeSlot> livres = candidatos(entrevistadores, agora).stream()
            .filter(slot -> ocupados.stream().noneMatch(slot::conflictsWith))
            .filter(slot -> recusados.stream().noneMatch(slot::overlapsTime))
            .toList();

        // 1ª passada: um horário por dia; 2ª: completa com os próximos horários livres.
        List<TimeSlot> escolhidos = new ArrayList<>();
        Set<LocalDate> dias = new HashSet<>();
        for (TimeSlot slot : livres) {
            if (escolhidos.size() == quantidade) {
                break;
            }
            if (dias.add(slot.inicio().atZone(zone).toLocalDate())) {
                escolhidos.add(slot);
            }
        }
        for (TimeSlot slot : livres) {
            if (escolhidos.size() == quantidade) {
                break;
            }
            if (!escolhidos.contains(slot)) {
                escolhidos.add(slot);
            }
        }
        escolhidos.sort(Comparator.comparing(TimeSlot::inicio));
        return escolhidos;
    }

    private List<TimeSlot> candidatos(List<Interviewer> entrevistadores, Instant agora) {
        List<TimeSlot> slots = new ArrayList<>();
        LocalDate dia = agora.atZone(zone).toLocalDate().plusDays(1);
        int contados = 0;
        while (contados < diasUteis) {
            if (dia.getDayOfWeek() != DayOfWeek.SATURDAY && dia.getDayOfWeek() != DayOfWeek.SUNDAY) {
                contados++;
                for (Interviewer entrevistador : entrevistadores) {
                    for (AvailabilityWindow janela : entrevistador.disponibilidade()) {
                        if (janela.dia() == dia.getDayOfWeek()) {
                            addSlots(slots, entrevistador.id(), dia, janela);
                        }
                    }
                }
            }
            dia = dia.plusDays(1);
        }
        slots.sort(Comparator.comparing(TimeSlot::inicio).thenComparing(TimeSlot::entrevistadorId));
        return slots;
    }

    private void addSlots(List<TimeSlot> slots, String entrevistadorId, LocalDate dia, AvailabilityWindow janela) {
        LocalTime inicio = janela.inicio();
        while (!inicio.plus(duracao).isAfter(janela.fim()) && !inicio.plus(duracao).isBefore(inicio)) {
            Instant start = dia.atTime(inicio).atZone(zone).toInstant();
            slots.add(new TimeSlot(entrevistadorId, start, start.plus(duracao)));
            inicio = inicio.plus(duracao);
        }
    }
}
