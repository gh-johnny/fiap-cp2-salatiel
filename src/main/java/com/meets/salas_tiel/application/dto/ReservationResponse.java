package com.meets.salas_tiel.application.dto;

import com.meets.salas_tiel.domain.entity.ReservationStatus;

import java.time.LocalDateTime;

public record ReservationResponse(
        Long id,
        Long salaId,
        String salaNome,
        LocalDateTime dataHoraInicio,
        LocalDateTime dataHoraFim,
        String responsavel,
        ReservationStatus status
) {}
