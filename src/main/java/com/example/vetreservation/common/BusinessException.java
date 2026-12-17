package com.example.vetreservation.common;

import lombok.Getter;
import org.springframework.http.HttpStatus;

// 우리 서비스의 규칙을 어겼을 때 발생하는 예외
@Getter
public class BusinessException extends RuntimeException {

    private final HttpStatus status;

    public BusinessException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }
}
