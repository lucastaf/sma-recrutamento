package br.edu.sma.service.email;

import br.edu.sma.domain.MessageType;

/** Modelos de mensagem para cada tipo de comunicação com o candidato. */
public interface IEmailTemplates {

    EmailContent render(MessageType tipo, TemplateData dados);
}
