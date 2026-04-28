package com.meets.salas_tiel.domain.vo;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.*;

class DateTimeIntervalTest {

    private static final LocalDateTime BASE = LocalDateTime.of(2024, 6, 15, 9, 0);

    @Test
    void shouldCreateValidInterval() {
        assertThatCode(() -> new DateTimeInterval(BASE, BASE.plusHours(2)))
                .doesNotThrowAnyException();
    }

    @Test
    void shouldThrowWhenEndBeforeStart() {
        assertThatThrownBy(() -> new DateTimeInterval(BASE.plusHours(2), BASE))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("End must be after start");
    }

    @Test
    void shouldThrowWhenEndEqualsStart() {
        assertThatThrownBy(() -> new DateTimeInterval(BASE, BASE))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldThrowWhenStartIsNull() {
        assertThatThrownBy(() -> new DateTimeInterval(null, BASE))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldDetectOverlappingIntervals() {
        DateTimeInterval a = new DateTimeInterval(BASE, BASE.plusHours(2));
        DateTimeInterval b = new DateTimeInterval(BASE.plusHours(1), BASE.plusHours(3));

        assertThat(a.overlaps(b)).isTrue();
        assertThat(b.overlaps(a)).isTrue();
    }

    @Test
    void shouldDetectContainedInterval() {
        DateTimeInterval outer = new DateTimeInterval(BASE, BASE.plusHours(4));
        DateTimeInterval inner = new DateTimeInterval(BASE.plusHours(1), BASE.plusHours(2));

        assertThat(outer.overlaps(inner)).isTrue();
    }

    @Test
    void shouldNotOverlapWhenAdjacent() {
        DateTimeInterval a = new DateTimeInterval(BASE, BASE.plusHours(2));
        DateTimeInterval b = new DateTimeInterval(BASE.plusHours(2), BASE.plusHours(4));

        assertThat(a.overlaps(b)).isFalse();
        assertThat(b.overlaps(a)).isFalse();
    }

    @Test
    void shouldNotOverlapWhenSeparate() {
        DateTimeInterval a = new DateTimeInterval(BASE, BASE.plusHours(2));
        DateTimeInterval b = new DateTimeInterval(BASE.plusHours(3), BASE.plusHours(5));

        assertThat(a.overlaps(b)).isFalse();
    }
}
