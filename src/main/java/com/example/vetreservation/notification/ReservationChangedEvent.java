package com.example.vetreservation.notification;

import com.example.vetreservation.reservation.ReservationResponse;

// "예약이 바뀌었어요"라고 알리는 쪽지
public record ReservationChangedEvent(ReservationResponse reservation) {
}
