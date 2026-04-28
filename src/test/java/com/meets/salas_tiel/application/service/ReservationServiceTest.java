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
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReservationServiceTest {

    @Mock
    ReservationRepository reservationRepository;

    @Mock
    RoomRepository roomRepository;

    @InjectMocks
    ReservationService reservationService;

    private static final LocalDateTime START = LocalDateTime.of(2024, 6, 15, 9, 0);
    private static final LocalDateTime END = START.plusHours(2);

    private Room buildRoom() {
        return Room.builder().id(1L).nome("Sala A").capacidade(10).localizacao("1st floor").build();
    }

    @Test
    void shouldCreateReservationWhenNoConflict() {
        Room room = buildRoom();
        Reservation saved = Reservation.builder()
                .id(1L).sala(room).dataHoraInicio(START).dataHoraFim(END)
                .responsavel("Ana").status(ReservationStatus.ACTIVE).build();

        when(roomRepository.findById(1L)).thenReturn(Optional.of(room));
        when(reservationRepository.findConflicting(eq(1L), any(), any(), eq(ReservationStatus.ACTIVE)))
                .thenReturn(Collections.emptyList());
        when(reservationRepository.save(any())).thenReturn(saved);

        ReservationResponse response = reservationService.create(
                new CreateReservationRequest(1L, START, END, "Ana"));

        assertThat(response.id()).isEqualTo(1L);
        assertThat(response.responsavel()).isEqualTo("Ana");
        assertThat(response.status()).isEqualTo(ReservationStatus.ACTIVE);
        verify(reservationRepository).save(any(Reservation.class));
    }

    @Test
    void shouldThrowConflictWhenTimeSlotOccupied() {
        Room room = buildRoom();
        Reservation existing = Reservation.builder()
                .id(2L).sala(room).dataHoraInicio(START).dataHoraFim(END)
                .responsavel("Bob").status(ReservationStatus.ACTIVE).build();

        when(roomRepository.findById(1L)).thenReturn(Optional.of(room));
        when(reservationRepository.findConflicting(eq(1L), any(), any(), eq(ReservationStatus.ACTIVE)))
                .thenReturn(List.of(existing));

        assertThatThrownBy(() -> reservationService.create(
                new CreateReservationRequest(1L, START, END, "Ana")))
                .isInstanceOf(ConflictException.class);

        verify(reservationRepository, never()).save(any());
    }

    @Test
    void shouldAllowReservationAfterCancellation() {
        Room room = buildRoom();
        Reservation saved = Reservation.builder()
                .id(3L).sala(room).dataHoraInicio(START).dataHoraFim(END)
                .responsavel("Ana").status(ReservationStatus.ACTIVE).build();

        when(roomRepository.findById(1L)).thenReturn(Optional.of(room));
        // cancelled reservations are excluded from conflict query → empty list
        when(reservationRepository.findConflicting(eq(1L), any(), any(), eq(ReservationStatus.ACTIVE)))
                .thenReturn(Collections.emptyList());
        when(reservationRepository.save(any())).thenReturn(saved);

        assertThatCode(() -> reservationService.create(
                new CreateReservationRequest(1L, START, END, "Ana")))
                .doesNotThrowAnyException();
    }

    @Test
    void shouldThrowWhenRoomNotFound() {
        when(roomRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> reservationService.create(
                new CreateReservationRequest(99L, START, END, "Ana")))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void shouldThrowWhenIntervalInvalid() {
        assertThatThrownBy(() -> reservationService.create(
                new CreateReservationRequest(1L, END, START, "Ana")))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
