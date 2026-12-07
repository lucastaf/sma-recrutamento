package br.edu.sma.service.email;

import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

/** Envia por SMTP (em desenvolvimento, para o Mailpit em localhost:1025). */
public class SmtpEmailSender implements IEmailSender {
    private final JavaMailSender mailSender;
    private final String from;

    public SmtpEmailSender(JavaMailSender mailSender, String from) {
        this.mailSender = mailSender;
        this.from = from;
    }

    @Override
    public void enviar(String para, String assunto, String corpo) throws EmailException {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(from);
        message.setTo(para);
        message.setSubject(assunto);
        message.setText(corpo);
        try {
            mailSender.send(message);
        } catch (MailException e) {
            throw new EmailException("falha no envio SMTP: " + e.getMessage(), e);
        }
    }
}
