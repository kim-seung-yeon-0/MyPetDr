package com.example.vetreservation.admin;

import com.example.vetreservation.reservation.ReservationStatus;
import jakarta.validation.constraints.NotNull;

// 관리자가 바꾸려는 예약 상태
public record StatusRequest(

        @NotNull(message = "바꿀 상태를 골라주세요.")
        ReservationStatus status
) {
}
