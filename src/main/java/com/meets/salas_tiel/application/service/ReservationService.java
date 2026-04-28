package com.meets.salas_tiel.application.service;

import com.meets.salas_tiel.application.dto.CreateReservationRequest;
import com.meets.salas_tiel.application.dto.ReservationResponse;
import com.meets.salas_tiel.application.exception.ConflictException;
import com.meets.salas_tiel.application.exception.ResourceNotFoundException;
import com.meets.salas_tiel.domain.entity.Reservation;
import com.meets.salas_tiel.domain.entity.ReservationStatus;
import com.meets.salas_tiel.domain.entity.Room;
import com.meets.salas_tiel.domain.repository.ReservationRepository;
import com.meets.salas_tiel.domain.repository.RoomRepository;
import com.meets.salas_tiel.domain.vo.DateTimeInterval;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final RoomRepository roomRepository;

    public Page<ReservationResponse> listAll(Pageable pageable) {
        log.info("Listing reservations page={}", pageable.getPageNumber());
        return reservationRepository.findAll(pageable).map(this::toResponse);
    }

    @Transactional
    public ReservationResponse create(CreateReservationRequest request) {
        log.info("Creating reservation salaId={} responsavel={}", request.salaId(), request.responsavel());

        DateTimeInterval interval = new DateTimeInterval(request.dataHoraInicio(), request.dataHoraFim());

        Room room = roomRepository.findById(request.salaId())
                .orElseThrow(() -> new ResourceNotFoundException("Room not found: " + request.salaId()));

        boolean hasConflict = !reservationRepository.findConflicting(
                request.salaId(), interval.start(), interval.end(), ReservationStatus.ACTIVE).isEmpty();

        if (hasConflict) {
            log.warn("Conflict detected salaId={} inicio={} fim={}", request.salaId(), interval.start(), interval.end());
            throw new ConflictException("Room already booked in the requested time slot");
        }

        Reservation reservation = Reservation.builder()
                .sala(room)
                .dataHoraInicio(interval.start())
                .dataHoraFim(interval.end())
                .responsavel(request.responsavel())
                .status(ReservationStatus.ACTIVE)
                .build();

        return toResponse(reservationRepository.save(reservation));
    }

    @Transactional
    public ReservationResponse cancel(Long id) {
        log.info("Cancelling reservation id={}", id);
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found: " + id));
        reservation.setStatus(ReservationStatus.CANCELLED);
        return toResponse(reservationRepository.save(reservation));
    }

    private ReservationResponse toResponse(Reservation r) {
        return new ReservationResponse(
                r.getId(),
                r.getSala().getId(),
                r.getSala().getNome(),
                r.getDataHoraInicio(),
                r.getDataHoraFim(),
                r.getResponsavel(),
                r.getStatus()
        );
    }
}
