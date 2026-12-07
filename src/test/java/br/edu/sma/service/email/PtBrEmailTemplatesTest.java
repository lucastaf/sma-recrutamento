package br.edu.sma.service.email;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.time.ZoneId;
import java.util.List;

import org.junit.jupiter.api.Test;

import br.edu.sma.domain.MessageType;

class PtBrEmailTemplatesTest {
    private final PtBrEmailTemplates templates = new PtBrEmailTemplates(ZoneId.of("America/Sao_Paulo"));
    private final TemplateData.SlotView slot = new TemplateData.SlotView(
        Instant.parse("2026-12-07T12:00:00Z"), Instant.parse("2026-12-07T13:00:00Z"), "Ana Souza");

    @Test
    void conviteTemOsHorariosNoFusoLocalEOLink() {
        var dados = new TemplateData("Maria", "Back-end Java", List.of(slot),
            "http://localhost:7070/responder?token=abc", Instant.parse("2026-12-09T12:00:00Z"), null);

        EmailContent email = templates.render(MessageType.CONVITE, dados);

        assertThat(email.assunto()).contains("Back-end Java");
        assertThat(email.corpo())
            .contains("Maria")
            .contains("http://localhost:7070/responder?token=abc")
            .contains("09:00")
            .contains("Ana Souza");
    }

    @Test
    void todosOsTiposEnviadosTemTemplate() {
        var dados = new TemplateData("Maria", "Back-end Java", List.of(slot), "http://link", Instant.now(), slot);
        for (MessageType tipo : MessageType.values()) {
            if (tipo == MessageType.RESPOSTA_CANDIDATO) {
                continue;
            }
            EmailContent email = templates.render(tipo, dados);
            assertThat(email.assunto()).as(tipo.name()).isNotBlank();
            assertThat(email.corpo()).as(tipo.name()).contains("Maria");
        }
    }
}
