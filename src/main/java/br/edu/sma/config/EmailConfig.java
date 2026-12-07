package br.edu.sma.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.mail.javamail.JavaMailSender;

import br.edu.sma.service.email.IEmailSender;
import br.edu.sma.service.email.IEmailTemplates;
import br.edu.sma.service.email.LogEmailSender;
import br.edu.sma.service.email.PtBrEmailTemplates;
import br.edu.sma.service.email.SmtpEmailSender;

/** Escolhe a implementação de {@link IEmailSender} pela propriedade sma.email.sender. */
@Configuration
public class EmailConfig {

    @Bean
    @ConditionalOnProperty(name = "sma.email.sender", havingValue = "smtp", matchIfMissing = true)
    IEmailSender smtpEmailSender(JavaMailSender mailSender, SmaProperties properties) {
        return new SmtpEmailSender(mailSender, properties.email().from());
    }

    @Bean
    @ConditionalOnProperty(name = "sma.email.sender", havingValue = "log")
    IEmailSender logEmailSender() {
        return new LogEmailSender();
    }

    @Bean
    IEmailTemplates emailTemplates(SmaProperties properties) {
        return new PtBrEmailTemplates(properties.zoneId());
    }
}
