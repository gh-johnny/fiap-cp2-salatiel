package com.meets.salas_tiel.application.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateRoomRequest(
        @NotBlank String nome,
        @NotNull @Min(1) Integer capacidade,
        @NotBlank String localizacao
) {}
