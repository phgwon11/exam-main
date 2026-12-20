package com.example.pos.repository;

import com.example.pos.entity.Reservation;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    @Query("SELECT DISTINCT reservation FROM Reservation reservation LEFT JOIN FETCH reservation.seats " +
            "WHERE reservation.bus.id = :busId AND reservation.travelDate = :date " +
            "AND (reservation.status = com.example.pos.entity.ReservationStatus.CONFIRMED " +
            "OR (reservation.status = com.example.pos.entity.ReservationStatus.HELD AND reservation.expiresAt > :now))")
    List<Reservation> findEffective(@Param("busId") Long busId,
                                    @Param("date") LocalDate date,
                                    @Param("now") LocalDateTime now);

    List<Reservation> findByBusIdAndTravelDate(Long busId, LocalDate date);
}
