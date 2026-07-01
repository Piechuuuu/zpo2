package com.cinema.dto;

import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReservationResponse {

    private Long id;
    private String username;
    private String movieTitle;
    private String hallName;
    private String screeningTime;
    private String status;
    private String createdAt;
    private Double totalPrice;
    private List<SeatInfo> seats;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class SeatInfo {
        private Integer row;
        private Integer seat;
    }
}
