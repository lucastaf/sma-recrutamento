package br.edu.sma.communication.payload;

public record ReplyDecision(long proposalId, Long interviewId, String motivo) {
}
