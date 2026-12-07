package br.edu.sma.communication.payload;

import br.edu.sma.domain.MessageType;

public record NotificationReport(MessageType tipo, long applicationId, Long messageId, String erro) {
}
