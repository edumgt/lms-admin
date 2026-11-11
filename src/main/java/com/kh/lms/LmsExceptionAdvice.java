package com.kh.lms;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

/**
 * com.kh.lms 컨트롤러 공통: ResponseStatusException 의 사유를 본문 {message} 로 내려 FE(api.js ApiError) 가 그대로 보여 주게 한다.
 * (Spring 기본은 server.error.include-message=never 라 사유가 사라진다.) 개별 컨트롤러의 @ExceptionHandler 가 있으면 그것이 우선한다.
 */
@RestControllerAdvice(basePackages = "com.kh.lms")
public class LmsExceptionAdvice {

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, Object>> onStatus(ResponseStatusException e) {
        return ResponseEntity.status(e.getStatusCode()).body(Map.of("message", e.getReason() == null ? "" : e.getReason()));
    }
}
