package com.example.vetreservation.reservation;

import java.time.LocalDateTime;

// 화면에 보내줄 예약 정보
public record ReservationResponse(
        Long id,
        String memberName,
        String petName,
        String vetName,
        LocalDateTime startTime,
        ReservationStatus status,
        String symptom
) {

    public static ReservationResponse from(Reservation reservation) {
        return new ReservationResponse(
                reservation.getId(),
                reservation.getMember().getName(),
                reservation.getPet().getName(),
                reservation.getVet().getName(),
                reservation.getStartTime(),
                reservation.getStatus(),
                reservation.getSymptom());
    }
}
