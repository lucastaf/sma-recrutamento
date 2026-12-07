package br.edu.sma.notification;

import br.edu.sma.shared.BusinessTime;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Textos dos emails enviados ao candidato, em português. */
@Component
public class NotificationComposer {
    private static final DateTimeFormatter WHEN = DateTimeFormatter
            .ofPattern("EEEE, dd/MM/yyyy 'às' HH:mm", Locale.forLanguageTag("pt-BR"));

    public EmailMessage compose(NotificationType type, Recipient recipient, Instant interviewAt) {
        String greeting = "Olá, " + recipient.name() + ".\n\n";
        String signature = "\n\nAtenciosamente,\nEquipe de Recrutamento";
        String opening = "\"" + recipient.openingTitle() + "\"";
        return switch (type) {
            case EXTRACTION_FAILED -> new EmailMessage(recipient.email(),
                    "Não conseguimos ler seu currículo — " + recipient.openingTitle(),
                    greeting + "Recebemos sua candidatura para a vaga " + opening + ", mas não foi possível ler o"
                            + " texto do PDF enviado (o arquivo pode estar protegido ou ser uma imagem)."
                            + " Se quiser, envie novamente um PDF com texto selecionável." + signature);
            case ANALYSIS_FAILED -> new EmailMessage(recipient.email(),
                    "Atualização da sua candidatura — " + recipient.openingTitle(),
                    greeting + "Tivemos um problema técnico ao processar sua candidatura para a vaga " + opening
                            + ". Nossa equipe fará a revisão manualmente e entrará em contato." + signature);
            case NOT_ADVANCED -> new EmailMessage(recipient.email(),
                    "Retorno da sua candidatura — " + recipient.openingTitle(),
                    greeting + "Obrigado pelo interesse na vaga " + opening + ". Após a análise do seu currículo,"
                            + " seu perfil não avançou para a etapa de entrevistas desta vez."
                            + " Desejamos sucesso na sua jornada!" + signature);
            case INVITED -> new EmailMessage(recipient.email(),
                    "Você avançou! Convite para entrevista — " + recipient.openingTitle(),
                    greeting + "Boa notícia: seu currículo foi aprovado na análise da vaga " + opening
                            + " e você está convidado(a) para uma entrevista. Em seguida enviaremos o horário."
                            + signature);
            case INTERVIEW_SCHEDULED -> new EmailMessage(recipient.email(),
                    "Entrevista marcada — " + recipient.openingTitle(),
                    greeting + "Sua entrevista para a vaga " + opening + " está marcada para "
                            + WHEN.format(interviewAt.atOffset(BusinessTime.ZONE)) + " (horário de Brasília, GMT-3),"
                            + " com duração de uma hora." + signature);
            case INTERVIEW_LIMIT_REACHED -> new EmailMessage(recipient.email(),
                    "Atualização da sua candidatura — " + recipient.openingTitle(),
                    greeting + "Seu perfil foi aprovado na análise da vaga " + opening + ", porém todas as vagas de"
                            + " entrevista já foram preenchidas. Manteremos seu currículo em nosso banco." + signature);
        };
    }

    public record Recipient(String name, String email, String openingTitle) {}
}
