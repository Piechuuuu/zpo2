package com.cinema.service;

import com.cinema.dto.HallSchemaResponse;
import com.cinema.dto.ScreeningResponse;
import com.cinema.entity.Hall;
import com.cinema.entity.ReservedSeat;
import com.cinema.entity.Screening;
import com.cinema.enums.ReservationStatus;
import com.cinema.repository.ReservedSeatRepository;
import com.cinema.repository.ScreeningRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@Service
@RequiredArgsConstructor
public class ScreeningService {

    private final ScreeningRepository screeningRepository;
    private final ReservedSeatRepository reservedSeatRepository;

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public List<ScreeningResponse> getAllScreenings() {
        return screeningRepository.findAll().stream()
                .map(this::mapToResponse)
                .toList();
    }

    public Screening getScreeningById(Long id) {
        return screeningRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Screening not found with id: " + id));
    }

    public HallSchemaResponse getHallSchema(Long screeningId) {
        Screening screening = getScreeningById(screeningId);
        Hall hall = screening.getHall();

        Set<String> occupied = getOccupiedSeatKeys(screeningId);

        List<HallSchemaResponse.SeatStatus> seats = IntStream.rangeClosed(1, hall.getTotalRows())
                .boxed()
                .flatMap(row -> IntStream.rangeClosed(1, hall.getSeatsPerRow())
                        .mapToObj(seat -> HallSchemaResponse.SeatStatus.builder()
                                .row(row)
                                .seat(seat)
                                .occupied(occupied.contains(row + "-" + seat))
                                .build()))
                .toList();

        return HallSchemaResponse.builder()
                .screeningId(screeningId)
                .movieTitle(screening.getMovie().getTitle())
                .hallName(hall.getName())
                .screeningTime(screening.getScreeningTime().format(FORMATTER))
                .price(screening.getPrice())
                .totalRows(hall.getTotalRows())
                .seatsPerRow(hall.getSeatsPerRow())
                .seats(seats)
                .build();
    }

    public Set<String> getOccupiedSeatKeys(Long screeningId) {
        return reservedSeatRepository
                .findByScreeningIdAndReservationStatus(screeningId, ReservationStatus.ACTIVE)
                .stream()
                .map(rs -> rs.getRowNumber() + "-" + rs.getSeatNumber())
                .collect(Collectors.toSet());
    }

    private ScreeningResponse mapToResponse(Screening screening) {
        Hall hall = screening.getHall();
        int totalSeats = hall.getTotalRows() * hall.getSeatsPerRow();
        int occupied = getOccupiedSeatKeys(screening.getId()).size();

        return ScreeningResponse.builder()
                .id(screening.getId())
                .movieTitle(screening.getMovie().getTitle())
                .genre(screening.getMovie().getGenre())
                .durationMinutes(screening.getMovie().getDurationMinutes())
                .hallName(hall.getName())
                .screeningTime(screening.getScreeningTime().format(FORMATTER))
                .price(screening.getPrice())
                .totalSeats(totalSeats)
                .availableSeats(totalSeats - occupied)
                .build();
    }
}
