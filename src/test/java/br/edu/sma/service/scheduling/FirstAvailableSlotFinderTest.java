package br.edu.sma.service.scheduling;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.List;

import org.junit.jupiter.api.Test;

import br.edu.sma.domain.AvailabilityWindow;
import br.edu.sma.domain.Interviewer;
import br.edu.sma.domain.TimeSlot;

class FirstAvailableSlotFinderTest {
    private static final ZoneId SP = ZoneId.of("America/Sao_Paulo");
    /** Sexta-feira, 04/12/2026, 12:00 em São Paulo. O próximo dia útil é segunda, 07/12. */
    private static final Instant AGORA = Instant.parse("2026-12-04T15:00:00Z");

    private static final Interviewer ANA = new Interviewer("ana", "Ana", "ana@x", List.of(
        new AvailabilityWindow(DayOfWeek.MONDAY, LocalTime.of(9, 0), LocalTime.of(12, 0)),
        new AvailabilityWindow(DayOfWeek.WEDNESDAY, LocalTime.of(14, 0), LocalTime.of(16, 0))));
    private static final Interviewer BRUNO = new Interviewer("bruno", "Bruno", "bruno@x", List.of(
        new AvailabilityWindow(DayOfWeek.TUESDAY, LocalTime.of(10, 0), LocalTime.of(12, 0))));

    private final FirstAvailableSlotFinder finder = new FirstAvailableSlotFinder(SP, Duration.ofMinutes(60), 10);

    private static TimeSlot slot(String entrevistador, String inicioUtc) {
        Instant inicio = Instant.parse(inicioUtc);
        return new TimeSlot(entrevistador, inicio, inicio.plus(Duration.ofHours(1)));
    }

    @Test
    void devolveTresHorariosEmDiasDiferentesConvertendoOFuso() {
        List<TimeSlot> slots = finder.encontrar(List.of(ANA, BRUNO), List.of(), List.of(), AGORA, 3);

        // 09:00 em São Paulo (UTC-3) = 12:00 UTC; pula sábado e domingo.
        assertThat(slots).containsExactly(
            slot("ana", "2026-12-07T12:00:00Z"),
            slot("bruno", "2026-12-08T13:00:00Z"),
            slot("ana", "2026-12-09T17:00:00Z"));
    }

    @Test
    void excluiHorarioOcupadoDoMesmoEntrevistador() {
        List<TimeSlot> ocupados = List.of(slot("ana", "2026-12-07T12:00:00Z"));

        List<TimeSlot> slots = finder.encontrar(List.of(ANA), ocupados, List.of(), AGORA, 1);

        assertThat(slots).containsExactly(slot("ana", "2026-12-07T13:00:00Z"));
    }

    @Test
    void horarioOcupadoDeOutroEntrevistadorNaoBloqueia() {
        List<TimeSlot> ocupados = List.of(slot("bruno", "2026-12-07T12:00:00Z"));

        List<TimeSlot> slots = finder.encontrar(List.of(ANA), ocupados, List.of(), AGORA, 1);

        assertThat(slots).containsExactly(slot("ana", "2026-12-07T12:00:00Z"));
    }

    @Test
    void horarioRecusadoPeloCandidatoNaoVoltaNemComOutroEntrevistador() {
        Interviewer outro = new Interviewer("carla", "Carla", "c@x", ANA.disponibilidade());
        List<TimeSlot> recusados = List.of(slot("ana", "2026-12-07T12:00:00Z"));

        List<TimeSlot> slots = finder.encontrar(List.of(ANA, outro), List.of(), recusados, AGORA, 1);

        assertThat(slots).containsExactly(slot("ana", "2026-12-07T13:00:00Z"));
    }

    @Test
    void respeitaJanelasEOHorizonteDeDiasUteis() {
        Interviewer soSegunda = new Interviewer("ana", "Ana", "ana@x",
            List.of(new AvailabilityWindow(DayOfWeek.MONDAY, LocalTime.of(9, 0), LocalTime.of(11, 30))));

        List<TimeSlot> slots = finder.encontrar(List.of(soSegunda), List.of(), List.of(), AGORA, 50);

        // 10 dias úteis a partir de 07/12 cobrem duas segundas (07 e 14); 09:00 e 10:00 cabem em 09:00–11:30.
        assertThat(slots).hasSize(4).allSatisfy(s -> {
            assertThat(s.inicio().atZone(SP).getDayOfWeek()).isEqualTo(DayOfWeek.MONDAY);
            assertThat(s.fim().atZone(SP).toLocalTime()).isBeforeOrEqualTo(LocalTime.of(11, 30));
        });
        assertThat(slots).isSortedAccordingTo((a, b) -> a.inicio().compareTo(b.inicio()));
    }

    @Test
    void completaComOMesmoDiaQuandoNaoHaDiasSuficientes() {
        List<TimeSlot> slots = finder.encontrar(List.of(BRUNO), List.of(), List.of(), AGORA, 3);

        assertThat(slots).containsExactly(
            slot("bruno", "2026-12-08T13:00:00Z"),
            slot("bruno", "2026-12-08T14:00:00Z"),
            slot("bruno", "2026-12-15T13:00:00Z"));
    }
}
