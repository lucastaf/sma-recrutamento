package br.edu.sma.interview;

import br.edu.sma.shared.BusinessTime;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class InterviewCalendarTest {
    private final InterviewCalendar calendar = new InterviewCalendar();

    // 2026-12-07 é uma segunda-feira.
    private static Instant at(String localDateTime) {
        return LocalDateTime.parse(localDateTime).atOffset(BusinessTime.ZONE).toInstant();
    }

    private String firstFree(String after, Instant... booked) {
        return calendar.firstFreeSlotAfter(at(after), Set.of(booked)).orElseThrow()
                .atOffset(BusinessTime.ZONE).toLocalDateTime().toString();
    }

    @Test
    void picksNextSlotStrictlyAfterApplication() {
        assertThat(firstFree("2026-12-07T08:20")).isEqualTo("2026-12-07T09:00");
        assertThat(firstFree("2026-12-07T09:00")).isEqualTo("2026-12-07T10:00");
    }

    @Test
    void skipsLunchBreak() {
        assertThat(firstFree("2026-12-07T11:05")).isEqualTo("2026-12-07T13:30");
    }

    @Test
    void lastSlotOfDayIs1630() {
        assertThat(firstFree("2026-12-07T15:31")).isEqualTo("2026-12-07T16:30");
        assertThat(firstFree("2026-12-07T16:31")).isEqualTo("2026-12-08T08:00");
    }

    @Test
    void skipsWeekend() {
        assertThat(firstFree("2026-12-11T17:00")).isEqualTo("2026-12-14T08:00");
        assertThat(firstFree("2026-12-12T10:00")).isEqualTo("2026-12-14T08:00");
    }

    @Test
    void skipsBookedSlots() {
        assertThat(firstFree("2026-12-07T07:00", at("2026-12-07T08:00"), at("2026-12-07T09:00")))
                .isEqualTo("2026-12-07T10:00");
    }

    @Test
    void handlesApplicationsMadeInOtherTimezones() {
        // 23:30 UTC de domingo = 20:30 de domingo em GMT-3.
        Instant sundayNightUtc = Instant.parse("2026-12-13T23:30:00Z");
        assertThat(calendar.firstFreeSlotAfter(sundayNightUtc, Set.of()).orElseThrow())
                .isEqualTo(at("2026-12-14T08:00"));
    }
}
