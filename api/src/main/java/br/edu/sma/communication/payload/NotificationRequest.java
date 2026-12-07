package br.edu.sma.communication.payload;

import br.edu.sma.service.notification.NotificationType;

/**
 * Pedido de e-mail ao candidato. {@code finalizes} indica que esta é a última etapa do fluxo autônomo
 * da candidatura, que passa a CONCLUIDO depois do envio.
 */
public record NotificationRequest(Integer candidateId, NotificationType type, boolean finalizes) {
}
