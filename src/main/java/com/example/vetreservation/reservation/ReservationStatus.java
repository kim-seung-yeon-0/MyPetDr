package com.example.vetreservation.reservation;

public enum ReservationStatus {
    RESERVED,    // 예약됨
    CHECKED_IN,  // 접수함 (병원에 도착)
    COMPLETED,   // 진료 완료
    CANCELED,    // 취소됨
    NO_SHOW;     // 오지 않음

    // 지금 상태에서 다음 상태로 바꿔도 되는지 확인한다
    public boolean canChangeTo(ReservationStatus next) {
        return switch (this) {
            case RESERVED -> next == CHECKED_IN || next == CANCELED || next == NO_SHOW;
            case CHECKED_IN -> next == COMPLETED;
            case COMPLETED, CANCELED, NO_SHOW -> false;
        };
    }
}
