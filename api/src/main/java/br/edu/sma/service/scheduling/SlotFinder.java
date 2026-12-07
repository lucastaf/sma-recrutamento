package br.edu.sma.service.scheduling;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Set;

/**
 * Agenda de segunda a sexta (GMT-3), em dois períodos: 08:00–12:00 e 13:30–18:00. Cada entrevista dura uma hora
 * e precisa caber inteira em um período, o que dá os inícios 08, 09, 10, 11, 13:30, 14:30, 15:30 e 16:30.
 */
public final class SlotFinder {
    static final List<LocalTime> STARTS = List.of(
            LocalTime.of(8, 0), LocalTime.of(9, 0), LocalTime.of(10, 0), LocalTime.of(11, 0),
            LocalTime.of(13, 30), LocalTime.of(14, 30), LocalTime.of(15, 30), LocalTime.of(16, 30));
    private static final int MAX_DAYS = 365;

    private SlotFinder() {
    }

    /** Primeiro início livre estritamente posterior a {@code appliedAt}; vazio se não houver em um ano. */
    public static java.util.Optional<LocalDateTime> firstFree(LocalDateTime appliedAt, Set<LocalDateTime> occupied) {
        LocalDate day = appliedAt.toLocalDate();
        for (int i = 0; i <= MAX_DAYS; i++, day = day.plusDays(1)) {
            DayOfWeek weekday = day.getDayOfWeek();
            if (weekday == DayOfWeek.SATURDAY || weekday == DayOfWeek.SUNDAY) {
                continue;
            }
            for (LocalTime start : STARTS) {
                LocalDateTime candidate = day.atTime(start);
                if (candidate.isAfter(appliedAt) && !occupied.contains(candidate)) {
                    return java.util.Optional.of(candidate);
                }
            }
        }
        return java.util.Optional.empty();
    }
}
