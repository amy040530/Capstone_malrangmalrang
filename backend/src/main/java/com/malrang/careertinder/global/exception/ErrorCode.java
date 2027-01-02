package com.malrang.careertinder.global.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

/** docs/api.md "공통 에러 형식" 표와 같은 목록 */
@Getter
@RequiredArgsConstructor
public enum ErrorCode {

    INVALID_INPUT(HttpStatus.BAD_REQUEST, "요청 값이 올바르지 않아요."),
    POSTING_EMPTY(HttpStatus.BAD_REQUEST, "채용공고 텍스트를 입력해 주세요."),
    POSTING_TOO_LONG(HttpStatus.BAD_REQUEST, "공고는 5,000자까지 분석할 수 있어요."),
    UNAUTHORIZED(HttpStatus.UNAUTHORIZED, "로그인이 필요해요."),
    LOGIN_FAILED(HttpStatus.UNAUTHORIZED, "이메일 또는 비밀번호가 맞지 않아요."),
    NOT_FOUND(HttpStatus.NOT_FOUND, "찾을 수 없어요."),
    EMAIL_DUPLICATED(HttpStatus.CONFLICT, "이미 가입된 이메일이에요."),
    PROFILE_NOT_READY(HttpStatus.CONFLICT, "먼저 상황 카드 스와이프를 완료해 주세요."),
    AI_UNAVAILABLE(HttpStatus.SERVICE_UNAVAILABLE, "공고 분석이 잠시 안 돼요. 다시 시도해 주세요."),
    INTERNAL_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "서버에 문제가 생겼어요.");

    private final HttpStatus status;
    private final String message;
}
