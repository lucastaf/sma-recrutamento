package br.edu.sma.service.scheduling;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDateTime;
import java.util.Set;
import org.junit.jupiter.api.Test;

class SlotFinderTest {
    // 2026-12-07 é uma segunda-feira.
    private static LocalDateTime t(int day, int hour, int minute) {
        return LocalDateTime.of(2026, 12, day, hour, minute);
    }

    private static LocalDateTime first(LocalDateTime appliedAt, Set<LocalDateTime> occupied) {
        return SlotFinder.firstFree(appliedAt, occupied).orElseThrow();
    }

    @Test
    void aplicacaoAntesDoExpedienteVaiParaAsOitoDoMesmoDia() {
        assertThat(first(t(7, 7, 0), Set.of())).isEqualTo(t(7, 8, 0));
    }

    @Test
    void inicioDeveSerEstritamentePosteriorAAplicacao() {
        assertThat(first(t(7, 8, 0), Set.of())).isEqualTo(t(7, 9, 0));
        assertThat(first(t(7, 8, 1), Set.of())).isEqualTo(t(7, 9, 0));
    }

    @Test
    void naoMarcaDentroDoIntervaloDeAlmoco() {
        assertThat(first(t(7, 11, 30), Set.of())).isEqualTo(t(7, 13, 30));
        assertThat(first(t(7, 11, 0), Set.of())).isEqualTo(t(7, 13, 30));
    }

    @Test
    void usaOsInicios1330Ate1630() {
        assertThat(first(t(7, 13, 30), Set.of())).isEqualTo(t(7, 14, 30));
        assertThat(first(t(7, 15, 30), Set.of())).isEqualTo(t(7, 16, 30));
    }

    @Test
    void depoisDoUltimoHorarioVaiParaOProximoDiaUtil() {
        assertThat(first(t(7, 16, 30), Set.of())).isEqualTo(t(8, 8, 0));
        assertThat(first(t(7, 18, 0), Set.of())).isEqualTo(t(8, 8, 0));
    }

    @Test
    void sextaNoFimDoDiaEFimDeSemanaVoltaParaSegunda() {
        // 11/12 é sexta; 12 e 13 são sábado e domingo.
        assertThat(first(t(11, 17, 0), Set.of())).isEqualTo(t(14, 8, 0));
        assertThat(first(t(12, 9, 0), Set.of())).isEqualTo(t(14, 8, 0));
        assertThat(first(t(13, 9, 0), Set.of())).isEqualTo(t(14, 8, 0));
    }

    @Test
    void ignoraHorariosOcupados() {
        Set<LocalDateTime> occupied = Set.of(t(7, 8, 0), t(7, 9, 0), t(7, 10, 0));
        assertThat(first(t(7, 7, 0), occupied)).isEqualTo(t(7, 11, 0));
    }

    @Test
    void diaInteiroOcupadoPassaParaOProximoDia() {
        Set<LocalDateTime> day = Set.of(t(7, 8, 0), t(7, 9, 0), t(7, 10, 0), t(7, 11, 0), t(7, 13, 30),
                t(7, 14, 30), t(7, 15, 30), t(7, 16, 30));
        assertThat(first(t(7, 7, 0), day)).isEqualTo(t(8, 8, 0));
    }
}
