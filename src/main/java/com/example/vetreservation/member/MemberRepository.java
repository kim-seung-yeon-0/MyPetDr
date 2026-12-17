package com.example.vetreservation.member;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MemberRepository extends JpaRepository<Member, Long> {

    // 이 이메일로 가입한 회원이 있는지 확인
    boolean existsByEmail(String email);

    // 이메일로 회원 찾기 (없을 수도 있다)
    Optional<Member> findByEmail(String email);
}
