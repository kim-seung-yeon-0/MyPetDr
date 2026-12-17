package com.example.vetreservation.reservation;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

// 예약할 때 화면에서 받는 정보
public record ReservationRequest(

        @NotNull(message = "수의사를 골라주세요.")
        Long vetId,

        @NotNull(message = "반려동물을 골라주세요.")
        Long petId,

        @NotNull(message = "시간을 골라주세요.")
        LocalDateTime startTime,

        @Size(max = 200, message = "증상은 200자까지 쓸 수 있습니다.")
        String symptom
) {
}
