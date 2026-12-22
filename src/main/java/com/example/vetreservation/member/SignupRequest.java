package com.example.vetreservation.member;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

// 회원가입할 때 화면에서 받는 정보
public record SignupRequest(

        @NotBlank(message = "이메일을 입력해주세요.")
        @Email(message = "이메일 형식이 올바르지 않습니다.")
        @Size(max = 100, message = "이메일은 100자까지 쓸 수 있습니다.")
        String email,

        @NotNull(message = "비밀번호를 입력해주세요.")
        @Pattern(regexp = "[!-~]{8,64}",
                message = "비밀번호는 영문, 숫자, 특수문자로 8~64자여야 합니다.")
        String password,

        @NotBlank(message = "이름을 입력해주세요.")
        @Size(max = 50, message = "이름은 50자까지 쓸 수 있습니다.")
        String name,

        @NotNull(message = "전화번호를 입력해주세요.")
        @Pattern(regexp = "01[0-9]-[0-9]{3,4}-[0-9]{4}",
                message = "전화번호는 010-1234-5678 형식이어야 합니다.")
        String phone
) {
}
