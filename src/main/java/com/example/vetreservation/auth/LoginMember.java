package com.example.vetreservation.auth;

import com.example.vetreservation.member.Member;
import com.example.vetreservation.member.Role;
import java.util.Collection;
import java.util.List;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

// 로그인한 회원의 정보. 스프링 시큐리티가 알아볼 수 있는 모양이다.
public record LoginMember(Long id, String email, String encodedPassword, Role role)
        implements UserDetails {

    public static LoginMember from(Member member) {
        return new LoginMember(
                member.getId(), member.getEmail(), member.getPassword(), member.getRole());
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + role.name()));
    }

    @Override
    public String getPassword() {
        return encodedPassword;
    }

    @Override
    public String getUsername() {
        return email;
    }
}
