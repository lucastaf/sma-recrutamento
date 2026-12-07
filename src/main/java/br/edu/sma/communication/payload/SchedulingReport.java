package br.edu.sma.communication.payload;

public record SchedulingReport(SchedulingAction acao, Long applicationId, Long proposalId, Long interviewId, String erro) {
}
