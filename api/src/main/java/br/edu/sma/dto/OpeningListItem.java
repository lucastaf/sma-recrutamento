package br.edu.sma.dto;

import java.time.LocalDateTime;

public record OpeningListItem(Integer id, String title, boolean open, LocalDateTime createdAt) {}
