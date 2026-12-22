package com.example.vetreservation.member;

// 이미 가입된 이메일로 또 가입하려고 할 때 발생하는 예외
public class DuplicateEmailException extends RuntimeException {

    public DuplicateEmailException() {
        super("이미 가입된 이메일입니다.");
    }
}
