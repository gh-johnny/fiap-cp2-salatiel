package com.meets.salas_tiel.interfaces.rest;

import com.meets.salas_tiel.application.dto.CreateReservationRequest;
import com.meets.salas_tiel.application.dto.ReservationResponse;
import com.meets.salas_tiel.application.service.ReservationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/reservations")
@RequiredArgsConstructor
@Tag(name = "Reservations", description = "Gestão de reservas")
public class ReservationController {

    private final ReservationService reservationService;

    @GetMapping
    @Operation(summary = "Listar reservas (paginado)")
    public Page<ReservationResponse> listAll(Pageable pageable) {
        return reservationService.listAll(pageable);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Criar reserva")
    public ReservationResponse create(@Valid @RequestBody CreateReservationRequest request) {
        return reservationService.create(request);
    }

    @PatchMapping("/{id}/cancel")
    @Operation(summary = "Cancelar reserva")
    public ReservationResponse cancel(@PathVariable Long id) {
        return reservationService.cancel(id);
    }
}
