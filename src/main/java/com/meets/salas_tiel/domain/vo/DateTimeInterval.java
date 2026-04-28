package com.meets.salas_tiel.domain.vo;

import java.time.LocalDateTime;

public record DateTimeInterval(LocalDateTime start, LocalDateTime end) {

    public DateTimeInterval {
        if (start == null || end == null) {
            throw new IllegalArgumentException("Start and end cannot be null");
        }
        if (!end.isAfter(start)) {
            throw new IllegalArgumentException("End must be after start");
        }
    }

    public boolean overlaps(DateTimeInterval other) {
        return this.start.isBefore(other.end) && this.end.isAfter(other.start);
    }
}
