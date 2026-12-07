package br.edu.sma.dto;

import br.edu.sma.model.CandidateStatus;

import java.time.LocalDateTime;

public record CandidateSummary(Integer id, Integer openingId, String name, String email, CandidateStatus status,
                               LocalDateTime appliedAt) {
}
