package br.edu.sma.dto;

import br.edu.sma.model.CandidateStatus;

import java.time.LocalDateTime;

/** Detalhe de uma candidatura. {@code analysis} e {@code schedule} são nulos enquanto não existirem. */
public record CandidateDetail(Integer id, Integer openingId, String openingTitle, String name, String email,
                              CandidateStatus status, LocalDateTime appliedAt, String curriculumText,
                              AnalysisResponse analysis, ScheduleSummary schedule) {
}
