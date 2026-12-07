package br.edu.sma.dto;

import br.edu.sma.model.CandidateStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record CandidateListItem(Integer id, String name, String email, CandidateStatus status,
                                LocalDateTime appliedAt, BigDecimal finalScore, Integer scheduleId) {
}
