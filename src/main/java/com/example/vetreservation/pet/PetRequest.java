package com.example.vetreservation.pet;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

// 반려동물을 등록할 때 화면에서 받는 정보
public record PetRequest(

        @NotBlank(message = "이름을 입력해주세요.")
        @Size(max = 50, message = "이름은 50자까지 쓸 수 있습니다.")
        String name,

        @NotNull(message = "동물 종류를 골라주세요.")
        Species species,

        @PastOrPresent(message = "생일은 오늘 이후일 수 없습니다.")
        LocalDate birthDate
) {
}
