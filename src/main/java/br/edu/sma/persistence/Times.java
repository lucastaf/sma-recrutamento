package br.edu.sma.persistence;

import java.time.Instant;

/** Datas são gravadas em UTC como texto ISO-8601. */
final class Times {
    private Times() {
    }

    static String write(Instant instant) {
        return instant == null ? null : instant.toString();
    }

    static Instant read(String text) {
        return text == null ? null : Instant.parse(text);
    }
}
