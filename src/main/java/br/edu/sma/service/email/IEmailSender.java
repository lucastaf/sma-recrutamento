package br.edu.sma.service.email;

/** Canal de envio de e-mails (atuador do agente de comunicação). */
public interface IEmailSender {

    void enviar(String para, String assunto, String corpo) throws EmailException;
}
