package com.example.vetreservation.member;

import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class MemberService {

    private final MemberRepository memberRepository;
    private final PasswordEncoder passwordEncoder;

    // 회원가입
    @Transactional
    public MemberResponse signup(SignupRequest request) {
        // 1. 이미 가입된 이메일인지 확인
        if (memberRepository.existsByEmail(request.email())) {
            throw new DuplicateEmailException();
        }

        // 2. 비밀번호 암호화
        String encodedPassword = passwordEncoder.encode(request.password());

        // 3. 회원 저장
        Member member = new Member(
                request.email(), encodedPassword, request.name(), request.phone());
        memberRepository.save(member);

        // 4. 보여줄 정보만 담아서 돌려주기
        return MemberResponse.from(member);
    }

    // 내 정보 조회
    @Transactional(readOnly = true)
    public MemberResponse getMember(Long memberId) {
        Member member = memberRepository.findById(memberId).orElseThrow();
        return MemberResponse.from(member);
    }
}
