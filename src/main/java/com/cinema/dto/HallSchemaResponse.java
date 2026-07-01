package com.cinema.dto;

import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HallSchemaResponse {

    private Long screeningId;
    private String movieTitle;
    private String hallName;
    private String screeningTime;
    private Double price;
    private Integer totalRows;
    private Integer seatsPerRow;
    private List<SeatStatus> seats;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class SeatStatus {
        private Integer row;
        private Integer seat;
        private boolean occupied;
    }
}
