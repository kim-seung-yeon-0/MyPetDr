package com.example.vetreservation.auth;

import com.example.vetreservation.member.Member;
import com.example.vetreservation.member.MemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class LoginMemberService implements UserDetailsService {

    private final MemberRepository memberRepository;

    // 로그인할 때 스프링 시큐리티가 이 메서드를 불러서 회원을 찾는다
    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String email) {
        Member member = memberRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("회원을 찾을 수 없습니다."));
        return LoginMember.from(member);
    }
}
