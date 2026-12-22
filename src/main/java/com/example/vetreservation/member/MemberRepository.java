package com.example.vetreservation.member;

import org.springframework.data.jpa.repository.JpaRepository;

public interface MemberRepository extends JpaRepository<Member, Long> {

    // 이 이메일로 가입한 회원이 있는지 확인
    boolean existsByEmail(String email);
}
