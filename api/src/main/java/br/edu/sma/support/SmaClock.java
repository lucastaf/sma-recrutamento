package br.edu.sma.support;

import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.ZoneOffset;

/** Relógio único do sistema: o fuso das regras de negócio (agenda, aplicação) é fixo em GMT-3. */
@Component
public class SmaClock {
    public static final ZoneOffset ZONE = ZoneOffset.ofHours(-3);

    public LocalDateTime now() {
        return LocalDateTime.now(ZONE);
    }
}
