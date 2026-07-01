package com.cinema.controller;

import com.cinema.dto.ReservationRequest;
import com.cinema.dto.ReservationResponse;
import com.cinema.entity.AppUser;
import com.cinema.repository.AppUserRepository;
import com.cinema.security.CustomUserDetails;
import com.cinema.service.ReservationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cashier")
@RequiredArgsConstructor
@PreAuthorize("hasRole('CASHIER')")
@Tag(name = "Cashier", description = "Cashier-only endpoints")
public class CashierController {

    private final ReservationService reservationService;
    private final AppUserRepository userRepository;

    @GetMapping("/reservations")
    @Operation(summary = "Get all reservations", description = "Cashier sees all reservations from all users")
    public ResponseEntity<List<ReservationResponse>> getAllReservations() {
        return ResponseEntity.ok(reservationService.getAllReservations());
    }

    @PostMapping("/reservations")
    @Operation(summary = "Create reservation for client", description = "Cashier creates reservation on behalf of a user")
    public ResponseEntity<ReservationResponse> createForClient(
            @Valid @RequestBody ReservationRequest request,
            @RequestParam String username,
            @AuthenticationPrincipal CustomUserDetails cashierDetails) {
        AppUser client = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + username));
        return ResponseEntity.ok(
                reservationService.createReservation(request, client)
        );
    }

    @DeleteMapping("/reservations/{id}")
    @Operation(summary = "Cancel reservation", description = "Cashier cancels any reservation")
    public ResponseEntity<ReservationResponse> cancelReservation(@PathVariable Long id) {
        return ResponseEntity.ok(reservationService.cancelReservation(id));
    }
}
