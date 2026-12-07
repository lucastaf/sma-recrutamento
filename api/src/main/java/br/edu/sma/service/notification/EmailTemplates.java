package br.edu.sma.service.notification;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Textos (PT-BR) dos e-mails enviados ao candidato. */
public final class EmailTemplates {
    public record Email(String subject, String body) {
    }

    private static final DateTimeFormatter WHEN = DateTimeFormatter
            .ofPattern("EEEE, dd/MM/yyyy 'às' HH:mm", Locale.forLanguageTag("pt-BR"));

    private EmailTemplates() {
    }

    public static Email render(NotificationType type, String candidateName, String openingTitle,
                               LocalDateTime scheduleTime) {
        String greeting = "Olá, " + candidateName + "!\n\n";
        String signature = "\n\nAtenciosamente,\nEquipe de Recrutamento";
        return switch (type) {
            case CONVITE -> new Email("Você avançou no processo: " + openingTitle,
                    greeting + "Seu currículo foi analisado e você avançou no processo seletivo da vaga \""
                            + openingTitle + "\". Estamos agendando a sua entrevista e você receberá o horário "
                            + "em seguida." + signature);
            case ENTREVISTA_MARCADA -> new Email("Entrevista marcada: " + openingTitle,
                    greeting + "Sua entrevista para a vaga \"" + openingTitle + "\" está marcada para "
                            + WHEN.format(scheduleTime) + " (horário de Brasília), com duração de 1 hora."
                            + signature);
            case LIMITE_ATINGIDO -> new Email("Processo seletivo: " + openingTitle,
                    greeting + "Seu currículo foi aprovado na análise para a vaga \"" + openingTitle
                            + "\", mas o número máximo de entrevistas desta vaga já foi atingido, então não "
                            + "foi possível agendar a sua entrevista. Agradecemos o seu interesse." + signature);
            case NAO_AVANCOU -> new Email("Processo seletivo: " + openingTitle,
                    greeting + "Agradecemos a sua candidatura à vaga \"" + openingTitle + "\". Após a análise do "
                            + "currículo, você não avançou nesta etapa do processo. Desejamos sucesso na sua "
                            + "trajetória." + signature);
            case CURRICULO_INVALIDO -> new Email("Não foi possível ler o seu currículo: " + openingTitle,
                    greeting + "Recebemos a sua candidatura à vaga \"" + openingTitle + "\", mas não conseguimos "
                            + "ler o texto do PDF enviado (arquivo inválido, protegido por senha ou sem texto). "
                            + "Envie novamente um PDF com texto selecionável." + signature);
        };
    }
}
