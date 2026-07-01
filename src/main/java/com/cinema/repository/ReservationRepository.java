package com.cinema.repository;

import com.cinema.entity.Reservation;
import com.cinema.enums.ReservationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    List<Reservation> findByUserId(Long userId);
    List<Reservation> findByScreeningIdAndStatus(Long screeningId, ReservationStatus status);
}
