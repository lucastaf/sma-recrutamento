package br.edu.sma.service.email;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Não envia nada: só registra o e-mail no log (útil sem servidor SMTP). */
public class LogEmailSender implements IEmailSender {
    private static final Logger log = LoggerFactory.getLogger(LogEmailSender.class);

    @Override
    public void enviar(String para, String assunto, String corpo) {
        log.info("[e-mail simulado] Para: {} | Assunto: {}\n{}", para, assunto, corpo);
    }
}
