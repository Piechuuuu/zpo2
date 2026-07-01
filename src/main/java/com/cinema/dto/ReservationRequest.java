package com.cinema.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReservationRequest {

    @NotNull(message = "Screening ID is required")
    private Long screeningId;

    @NotNull(message = "Number of tickets is required")
    @Min(value = 1, message = "Must reserve at least 1 seat")
    private Integer numberOfSeats;

    private List<SeatSelection> selectedSeats;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class SeatSelection {
        private Integer row;
        private Integer seat;
    }
}
