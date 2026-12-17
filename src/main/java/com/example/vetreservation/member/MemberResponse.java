package com.example.vetreservation.member;

// 화면에 보내줄 회원 정보 (비밀번호는 넣지 않는다)
public record MemberResponse(Long id, String email, String name, Role role) {

    public static MemberResponse from(Member member) {
        return new MemberResponse(
                member.getId(), member.getEmail(), member.getName(), member.getRole());
    }
}
