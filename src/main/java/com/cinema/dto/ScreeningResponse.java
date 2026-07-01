package com.cinema.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ScreeningResponse {

    private Long id;
    private String movieTitle;
    private String genre;
    private Integer durationMinutes;
    private String hallName;
    private String screeningTime;
    private Double price;
    private Integer totalSeats;
    private Integer availableSeats;
}
