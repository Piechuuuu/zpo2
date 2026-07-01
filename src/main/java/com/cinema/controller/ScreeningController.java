package com.cinema.controller;

import com.cinema.dto.HallSchemaResponse;
import com.cinema.dto.ScreeningResponse;
import com.cinema.dto.SeatSuggestionResponse;
import com.cinema.service.ReservationService;
import com.cinema.service.ScreeningService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/screenings")
@RequiredArgsConstructor
@Tag(name = "Screenings", description = "Screening and hall schema endpoints")
public class ScreeningController {

    private final ScreeningService screeningService;
    private final ReservationService reservationService;

    @GetMapping
    @Operation(summary = "Get all screenings", description = "Returns list of all available screenings with seat counts")
    public ResponseEntity<List<ScreeningResponse>> getAllScreenings() {
        return ResponseEntity.ok(screeningService.getAllScreenings());
    }

    @GetMapping("/{id}/schema")
    @Operation(summary = "Get hall schema", description = "Returns hall layout with occupied/free seats for a screening")
    public ResponseEntity<HallSchemaResponse> getHallSchema(@PathVariable Long id) {
        return ResponseEntity.ok(screeningService.getHallSchema(id));
    }

    @GetMapping("/{id}/suggest")
    @Operation(summary = "Suggest adjacent seats", description = "Algorithm suggests adjacent seats in same row")
    public ResponseEntity<SeatSuggestionResponse> suggestSeats(
            @PathVariable Long id,
            @RequestParam Integer count) {
        return ResponseEntity.ok(reservationService.suggestSeats(id, count));
    }
}
