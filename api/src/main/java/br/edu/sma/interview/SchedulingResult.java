package br.edu.sma.interview;

import java.time.Instant;

public sealed interface SchedulingResult {
    record Scheduled(Integer interviewId, Instant scheduledAt) implements SchedulingResult {}

    record LimitReached(int maxInterviews) implements SchedulingResult {}
}
