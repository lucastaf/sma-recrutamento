package br.edu.sma.shared;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

/** O sistema opera no fuso fixo GMT-3; instantes são persistidos em UTC e apresentados com este offset. */
public final class BusinessTime {
    public static final ZoneOffset ZONE = ZoneOffset.ofHours(-3);

    private BusinessTime() {
    }

    public static OffsetDateTime toLocal(Instant instant) {
        return instant == null ? null : instant.atOffset(ZONE);
    }
}
