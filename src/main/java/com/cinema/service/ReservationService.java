package com.cinema.service;

import com.cinema.dto.ReservationRequest;
import com.cinema.dto.ReservationResponse;
import com.cinema.dto.SeatSuggestionResponse;
import com.cinema.entity.*;
import com.cinema.enums.ReservationStatus;
import com.cinema.enums.Role;
import com.cinema.repository.ReservationRepository;
import com.cinema.repository.ReservedSeatRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.IntStream;

@Service
@RequiredArgsConstructor
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final ReservedSeatRepository reservedSeatRepository;
    private final ScreeningService screeningService;
    private final SeatAllocationService seatAllocationService;

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public List<ReservationResponse> getReservationsForUser(AppUser user) {
        return reservationRepository.findByUserId(user.getId()).stream()
                .map(this::mapToResponse)
                .toList();
    }

    public List<ReservationResponse> getAllReservations() {
        return reservationRepository.findAll().stream()
                .map(this::mapToResponse)
                .toList();
    }

    public List<ReservationResponse> resolveReservationsByRole(AppUser user) {
        return Role.ROLE_CASHIER.equals(user.getRole())
                ? getAllReservations()
                : getReservationsForUser(user);
    }

    public SeatSuggestionResponse suggestSeats(Long screeningId, int numberOfSeats) {
        Screening screening = screeningService.getScreeningById(screeningId);
        Hall hall = screening.getHall();
        Set<String> occupied = screeningService.getOccupiedSeatKeys(screeningId);

        return seatAllocationService.suggestSeats(
                hall.getTotalRows(), hall.getSeatsPerRow(), occupied, numberOfSeats);
    }

    @Transactional
    public ReservationResponse createReservation(ReservationRequest request, AppUser user) {
        Screening screening = screeningService.getScreeningById(request.getScreeningId());
        Hall hall = screening.getHall();
        Set<String> occupied = screeningService.getOccupiedSeatKeys(screening.getId());

        List<int[]> seatsToReserve = Optional.ofNullable(request.getSelectedSeats())
                .filter(s -> !s.isEmpty())
                .map(selectedSeats -> selectedSeats.stream()
                        .map(s -> new int[]{s.getRow(), s.getSeat()})
                        .toList())
                .orElseGet(() -> {
                    SeatSuggestionResponse suggestion = seatAllocationService.suggestSeats(
                            hall.getTotalRows(), hall.getSeatsPerRow(),
                            occupied, request.getNumberOfSeats());
                    return Optional.of(suggestion)
                            .filter(SeatSuggestionResponse::isFound)
                            .map(s -> s.getSeats().stream()
                                    .map(seat -> new int[]{s.getRow(), seat})
                                    .toList())
                            .orElseThrow(() -> new IllegalArgumentException(
                                    "No " + request.getNumberOfSeats() + " adjacent seats available"));
                });

        seatsToReserve.stream()
                .map(pair -> seatAllocationService.seatKey(pair[0], pair[1]))
                .filter(occupied::contains)
                .findFirst()
                .ifPresent(key -> {
                    throw new IllegalArgumentException("Seat " + key + " is already reserved");
                });

        Reservation reservation = Reservation.builder()
                .user(user)
                .screening(screening)
                .status(ReservationStatus.ACTIVE)
                .createdAt(LocalDateTime.now())
                .build();

        Reservation saved = reservationRepository.save(reservation);

        List<ReservedSeat> reservedSeats = seatsToReserve.stream()
                .map(pair -> ReservedSeat.builder()
                        .reservation(saved)
                        .screening(screening)
                        .rowNumber(pair[0])
                        .seatNumber(pair[1])
                        .build())
                .toList();

        reservedSeatRepository.saveAll(reservedSeats);
        saved.setReservedSeats(reservedSeats);

        return mapToResponse(saved);
    }

    @Transactional
    public ReservationResponse cancelReservation(Long reservationId) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new IllegalArgumentException("Reservation not found with id: " + reservationId));

        reservation.setStatus(ReservationStatus.CANCELLED);
        return mapToResponse(reservationRepository.save(reservation));
    }

    private ReservationResponse mapToResponse(Reservation reservation) {
        List<ReservationResponse.SeatInfo> seats = Optional.ofNullable(reservation.getReservedSeats())
                .orElse(List.of())
                .stream()
                .map(rs -> ReservationResponse.SeatInfo.builder()
                        .row(rs.getRowNumber())
                        .seat(rs.getSeatNumber())
                        .build())
                .toList();

        return ReservationResponse.builder()
                .id(reservation.getId())
                .username(reservation.getUser().getUsername())
                .movieTitle(reservation.getScreening().getMovie().getTitle())
                .hallName(reservation.getScreening().getHall().getName())
                .screeningTime(reservation.getScreening().getScreeningTime().format(FORMATTER))
                .status(reservation.getStatus().name())
                .createdAt(reservation.getCreatedAt().format(FORMATTER))
                .totalPrice(reservation.getScreening().getPrice() * seats.size())
                .seats(seats)
                .build();
    }
}
