package com.cinema.service;

import com.cinema.dto.SeatSuggestionResponse;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.IntStream;

@Service
public class SeatAllocationService {

    /**
     * Suggests adjacent seats in the same row for the requested number of tickets.
     * Scans rows from first to last, finds the first consecutive block of free seats.
     * Fully functional: uses IntStream, filter, mapToObj — no explicit loops.
     */
    public SeatSuggestionResponse suggestSeats(int totalRows, int seatsPerRow,
                                                Set<String> occupiedSeats, int numberOfSeats) {
        return IntStream.rangeClosed(1, totalRows)
                .mapToObj(row -> findConsecutiveInRow(row, seatsPerRow, occupiedSeats, numberOfSeats))
                .filter(Optional::isPresent)
                .map(Optional::get)
                .findFirst()
                .orElse(SeatSuggestionResponse.builder().found(false).build());
    }

    /**
     * Finds a consecutive block of free seats in a given row.
     * Uses sliding window approach via IntStream — no explicit loops.
     */
    public Optional<SeatSuggestionResponse> findConsecutiveInRow(int row, int seatsPerRow,
                                                                  Set<String> occupiedSeats, int numberOfSeats) {
        return IntStream.rangeClosed(1, seatsPerRow - numberOfSeats + 1)
                .filter(startSeat -> areSeatsAvailable(row, startSeat, numberOfSeats, occupiedSeats))
                .mapToObj(startSeat -> SeatSuggestionResponse.builder()
                        .row(row)
                        .seats(IntStream.range(startSeat, startSeat + numberOfSeats)
                                .boxed()
                                .toList())
                        .found(true)
                        .build())
                .findFirst();
    }

    /**
     * Checks if all seats in the range [startSeat, startSeat + count) in the given row are free.
     * Uses IntStream.allMatch with predicate — no explicit loops.
     */
    public boolean areSeatsAvailable(int row, int startSeat, int count, Set<String> occupiedSeats) {
        return IntStream.range(startSeat, startSeat + count)
                .mapToObj(seat -> seatKey(row, seat))
                .noneMatch(occupiedSeats::contains);
    }

    /**
     * Creates a unique key for a seat position: "row-seat"
     */
    public String seatKey(int row, int seat) {
        return row + "-" + seat;
    }

    /**
     * Builds the set of occupied seat keys from a list of row/seat pairs.
     */
    public Set<String> buildOccupiedSet(List<int[]> occupiedPairs) {
        return occupiedPairs.stream()
                .map(pair -> seatKey(pair[0], pair[1]))
                .collect(java.util.stream.Collectors.toSet());
    }
}
