package com.meets.salas_tiel.domain.repository;

import com.meets.salas_tiel.domain.entity.Reservation;
import com.meets.salas_tiel.domain.entity.ReservationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    @Query("""
            SELECT r FROM Reservation r
            WHERE r.sala.id = :salaId
              AND r.status = :status
              AND r.dataHoraInicio < :fim
              AND r.dataHoraFim > :inicio
            """)
    List<Reservation> findConflicting(
            @Param("salaId") Long salaId,
            @Param("inicio") LocalDateTime inicio,
            @Param("fim") LocalDateTime fim,
            @Param("status") ReservationStatus status);
}
