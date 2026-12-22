package com.example.vetreservation.reservation;

import com.example.vetreservation.auth.LoginMember;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class ReservationController {

    private final ReservationService reservationService;

    // 예: GET /api/vets/1/slots?date=2026-12-21
    @GetMapping("/api/vets/{vetId}/slots")
    public List<SlotResponse> getSlots(@PathVariable Long vetId,
                                       @RequestParam LocalDate date) {
        return reservationService.getSlots(vetId, date);
    }

    @PostMapping("/api/reservations")
    @ResponseStatus(HttpStatus.CREATED)
    public ReservationResponse reserve(@AuthenticationPrincipal LoginMember loginMember,
                                       @Valid @RequestBody ReservationRequest request) {
        return reservationService.reserve(loginMember.id(), request);
    }

    @GetMapping("/api/reservations/me")
    public List<ReservationResponse> getMyReservations(
            @AuthenticationPrincipal LoginMember loginMember) {
        return reservationService.getMyReservations(loginMember.id());
    }

    @PatchMapping("/api/reservations/{reservationId}/cancel")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cancel(@AuthenticationPrincipal LoginMember loginMember,
                       @PathVariable Long reservationId) {
        reservationService.cancel(loginMember.id(), reservationId);
    }
}
