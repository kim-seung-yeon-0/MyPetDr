package com.example.vetreservation.member;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

// 설정 파일에 관리자 비밀번호가 있으면 관리자 계정을 만든다
@Component
@RequiredArgsConstructor
public class AdminDataInitializer implements CommandLineRunner {

    private final MemberRepository memberRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin.email:admin@vet.com}")
    private String email;

    @Value("${app.admin.password:}")
    private String password;

    @Override
    public void run(String... args) {
        if (password.isBlank() || memberRepository.existsByEmail(email)) {
            return;
        }

        memberRepository.save(
                Member.createAdmin(email, passwordEncoder.encode(password), "병원 관리자"));
    }
}
