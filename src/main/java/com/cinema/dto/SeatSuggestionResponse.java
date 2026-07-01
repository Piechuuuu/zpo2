package com.cinema.dto;

import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SeatSuggestionResponse {

    private Integer row;
    private List<Integer> seats;
    private boolean found;
}
