package br.edu.sma.service.email;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.stream.Collectors;

import br.edu.sma.domain.MessageType;

/** Modelos de e-mail em português, em texto simples. */
public class PtBrEmailTemplates implements IEmailTemplates {
    private static final Locale PT_BR = Locale.forLanguageTag("pt-BR");

    private final DateTimeFormatter dataHora;
    private final DateTimeFormatter hora;

    public PtBrEmailTemplates(ZoneId zone) {
        this.dataHora = DateTimeFormatter.ofPattern("EEEE, dd/MM/yyyy 'às' HH:mm", PT_BR).withZone(zone);
        this.hora = DateTimeFormatter.ofPattern("HH:mm", PT_BR).withZone(zone);
    }

    @Override
    public EmailContent render(MessageType tipo, TemplateData d) {
        String ola = "Olá, " + primeiroNome(d.nomeCandidato()) + "!\n\n";
        String assinatura = "\n\nAtenciosamente,\nEquipe de Recrutamento";
        return switch (tipo) {
            case RECEBIMENTO -> new EmailContent(
                "Recebemos sua candidatura: " + d.tituloVaga(),
                ola + "Recebemos seu currículo para a vaga \"" + d.tituloVaga() + "\". "
                    + "Nossa equipe vai avaliar sua candidatura e entraremos em contato sobre os próximos passos."
                    + assinatura);
            case CONVITE, REAGENDAMENTO -> new EmailContent(
                (tipo == MessageType.CONVITE ? "Convite para entrevista: " : "Novos horários para sua entrevista: ")
                    + d.tituloVaga(),
                ola + (tipo == MessageType.CONVITE
                        ? "Gostaríamos de convidar você para uma entrevista para a vaga \"" + d.tituloVaga() + "\".\n\n"
                        : "Precisamos remarcar sua entrevista para a vaga \"" + d.tituloVaga() + "\".\n\n")
                    + "Horários disponíveis:\n" + listaHorarios(d) + "\n\n"
                    + "Escolha o melhor horário (ou informe que nenhum serve) neste link:\n" + d.linkResposta()
                    + "\n\nO link pode ser usado uma vez e vale até " + formatar(d.linkExpiraEm()) + "."
                    + assinatura);
            case CONFIRMACAO -> new EmailContent(
                "Entrevista confirmada: " + d.tituloVaga(),
                ola + "Sua entrevista para a vaga \"" + d.tituloVaga() + "\" está confirmada:\n\n"
                    + "  " + descrever(d.entrevista()) + assinatura);
            case LEMBRETE -> new EmailContent(
                "Lembrete: sua entrevista é em breve",
                ola + "Este é um lembrete da sua entrevista para a vaga \"" + d.tituloVaga() + "\":\n\n"
                    + "  " + descrever(d.entrevista()) + assinatura);
            case CANCELAMENTO -> new EmailContent(
                "Entrevista cancelada: " + d.tituloVaga(),
                ola + "Sua entrevista para a vaga \"" + d.tituloVaga() + "\" ("
                    + descrever(d.entrevista()) + ") foi cancelada. "
                    + "Entraremos em contato caso haja uma nova data." + assinatura);
            case REJEICAO -> new EmailContent(
                "Atualização sobre sua candidatura: " + d.tituloVaga(),
                ola + "Agradecemos seu interesse na vaga \"" + d.tituloVaga() + "\". "
                    + "Após avaliação, decidimos seguir com outros candidatos neste momento. "
                    + "Seu currículo continuará em nosso banco de talentos para futuras oportunidades."
                    + assinatura);
            case RESPOSTA_CANDIDATO -> throw new IllegalArgumentException("Respostas são recebidas, não enviadas");
        };
    }

    private String listaHorarios(TemplateData d) {
        return d.horarios().stream()
            .map(h -> "  • " + descrever(h))
            .collect(Collectors.joining("\n"));
    }

    private String descrever(TemplateData.SlotView slot) {
        if (slot == null) {
            return "(horário não informado)";
        }
        return formatar(slot.inicio()) + " até " + hora.format(slot.fim()) + ", com " + slot.entrevistador();
    }

    private String formatar(Instant instant) {
        return instant == null ? "-" : dataHora.format(instant);
    }

    private static String primeiroNome(String nome) {
        if (nome == null || nome.isBlank()) {
            return "candidato(a)";
        }
        return nome.trim().split("\\s+")[0];
    }
}
