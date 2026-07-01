package com.cinema.controller;

import com.cinema.dto.ReservationRequest;
import com.cinema.dto.ReservationResponse;
import com.cinema.security.CustomUserDetails;
import com.cinema.service.ReservationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reservations")
@RequiredArgsConstructor
@Tag(name = "Reservations", description = "User reservation endpoints")
public class ReservationController {

    private final ReservationService reservationService;

    @GetMapping
    @Operation(summary = "Get my reservations", description = "User sees only own reservations")
    public ResponseEntity<List<ReservationResponse>> getMyReservations(
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        return ResponseEntity.ok(
                reservationService.getReservationsForUser(userDetails.getAppUser())
        );
    }

    @PostMapping
    @Operation(summary = "Create reservation", description = "Reserve seats for a screening")
    public ResponseEntity<ReservationResponse> createReservation(
            @Valid @RequestBody ReservationRequest request,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        return ResponseEntity.ok(
                reservationService.createReservation(request, userDetails.getAppUser())
        );
    }
}
