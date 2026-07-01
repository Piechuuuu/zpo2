package com.cinema.repository;

import com.cinema.entity.ReservedSeat;
import com.cinema.enums.ReservationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReservedSeatRepository extends JpaRepository<ReservedSeat, Long> {

    @Query("SELECT rs FROM ReservedSeat rs WHERE rs.screening.id = :screeningId " +
           "AND rs.reservation.status = :status")
    List<ReservedSeat> findByScreeningIdAndReservationStatus(
            @Param("screeningId") Long screeningId,
            @Param("status") ReservationStatus status);
}
