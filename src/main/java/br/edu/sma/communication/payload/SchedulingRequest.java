package br.edu.sma.communication.payload;

public record SchedulingRequest(SchedulingAction acao, Long applicationId, Long interviewId) {
}
