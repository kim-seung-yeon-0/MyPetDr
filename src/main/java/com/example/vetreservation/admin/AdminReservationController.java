package com.example.vetreservation.admin;

import com.example.vetreservation.reservation.ReservationResponse;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/reservations")
@RequiredArgsConstructor
public class AdminReservationController {

    private final AdminReservationService adminReservationService;

    @GetMapping
    public List<ReservationResponse> getReservations(@RequestParam LocalDate date) {
        return adminReservationService.getReservations(date);
    }

    @PatchMapping("/{reservationId}/status")
    public ReservationResponse changeStatus(@PathVariable Long reservationId,
                                            @Valid @RequestBody StatusRequest request) {
        return adminReservationService.changeStatus(reservationId, request.status());
    }
}
