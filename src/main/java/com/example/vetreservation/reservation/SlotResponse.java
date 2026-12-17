package com.example.vetreservation.reservation;

import java.time.LocalTime;

// 예약 시간 한 칸과, 지금 예약할 수 있는지
public record SlotResponse(LocalTime time, boolean available) {
}
