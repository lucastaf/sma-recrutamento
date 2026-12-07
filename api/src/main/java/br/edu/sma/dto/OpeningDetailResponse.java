package br.edu.sma.dto;


import java.time.LocalDateTime;
import java.util.List;

public record OpeningDetailResponse(
        Integer id,
        String title,
        String description,
        Integer maxSchedules,
        Integer minScore,
        boolean open,
        LocalDateTime createdAt,
        List<RequisiteResponse> requisites
) {}
