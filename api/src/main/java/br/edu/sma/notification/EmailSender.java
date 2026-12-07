package br.edu.sma.notification;

import br.edu.sma.config.SmaProperties;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

/** Envio via Spring Boot Starter Mail; host, porta e credenciais SMTP vêm do ambiente. */
@Component
public class EmailSender {
    private final JavaMailSender mailSender;
    private final String from;

    public EmailSender(JavaMailSender mailSender, SmaProperties properties) {
        this.mailSender = mailSender;
        this.from = properties.mail().from();
    }

    public void send(EmailMessage message) {
        SimpleMailMessage mail = new SimpleMailMessage();
        mail.setFrom(from);
        mail.setTo(message.to());
        mail.setSubject(message.subject());
        mail.setText(message.body());
        mailSender.send(mail);
    }
}
