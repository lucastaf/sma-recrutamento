package br.edu.sma.interview;

import br.edu.sma.shared.BusinessTime;
import org.springframework.stereotype.Component;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * Agenda de entrevistas: segunda a sexta, GMT-3, 08:00–12:00 e 13:30–18:00, em slots de uma hora.
 * Os inícios válidos são os que cabem inteiros em um dos períodos.
 */
@Component
public class InterviewCalendar {
    public static final Duration SLOT_DURATION = Duration.ofHours(1);
    public static final List<LocalTime> SLOT_STARTS = List.of(
            LocalTime.of(8, 0), LocalTime.of(9, 0), LocalTime.of(10, 0), LocalTime.of(11, 0),
            LocalTime.of(13, 30), LocalTime.of(14, 30), LocalTime.of(15, 30), LocalTime.of(16, 30));
    /** Limite de busca para não varrer o calendário indefinidamente. */
    private static final int MAX_DAYS_AHEAD = 366;

    /** Primeiro slot com início estritamente posterior a {@code after} e que não esteja ocupado. */
    public Optional<Instant> firstFreeSlotAfter(Instant after, Set<Instant> booked) {
        LocalDate day = after.atOffset(BusinessTime.ZONE).toLocalDate();
        for (int i = 0; i <= MAX_DAYS_AHEAD; i++, day = day.plusDays(1)) {
            if (!isWorkday(day)) {
                continue;
            }
            for (LocalTime start : SLOT_STARTS) {
                Instant slot = day.atTime(start).atOffset(BusinessTime.ZONE).toInstant();
                if (slot.isAfter(after) && !booked.contains(slot)) {
                    return Optional.of(slot);
                }
            }
        }
        return Optional.empty();
    }

    private static boolean isWorkday(LocalDate day) {
        DayOfWeek weekday = day.getDayOfWeek();
        return weekday != DayOfWeek.SATURDAY && weekday != DayOfWeek.SUNDAY;
    }
}
