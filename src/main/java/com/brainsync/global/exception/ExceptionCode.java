package com.brainsync.global.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum ExceptionCode {

    // 인증/인가 관련
    LOGIN_FAIL_EXCEPTION("AUTH001", "로그인에 실패했습니다.", HttpStatus.BAD_REQUEST),
    UNAUTHORIZED_EXCEPTION("AUTH002", "인증되지 않은 사용자입니다.", HttpStatus.UNAUTHORIZED),
    FORBIDDEN_EXCEPTION("AUTH003", "접근 권한이 없습니다.", HttpStatus.FORBIDDEN),

    // 채팅방 관련
    CHAT_ROOM_NOT_FOUND("CHAT001", "존재하지 않는 채팅방입니다.", HttpStatus.NOT_FOUND),
    CHAT_ROOM_NOT_STARTED("CHAT002", "채팅방이 아직 시작되지 않았습니다.", HttpStatus.BAD_REQUEST),
    CHAT_ROOM_ALREADY_ENDED("CHAT003", "채팅방이 이미 종료되었습니다.", HttpStatus.BAD_REQUEST),
    INVALID_ENTRY_CODE("CHAT004", "유효하지 않은 입장 코드입니다.", HttpStatus.BAD_REQUEST),
    ALREADY_JOINED_CHAT_ROOM("CHAT005", "이미 참여 중인 채팅방입니다.", HttpStatus.CONFLICT),

    // 사용자 관련
    USER_NOT_FOUND("USER001", "존재하지 않는 사용자입니다.", HttpStatus.NOT_FOUND),
    USER_PARAMETER_EXCEPTION("USER002", "잘못된 사용자 파라미터입니다.", HttpStatus.BAD_REQUEST),
    DUPLICATE_EMAIL("USER003", "이미 존재하는 이메일입니다.", HttpStatus.CONFLICT),

    // 리소스 관련
    RESOURCE_NOT_FOUND("RES001", "요청한 리소스를 찾을 수 없습니다.", HttpStatus.NOT_FOUND),
    RESOURCE_NOT_BELONG("RES002", "해당 리소스에 대한 권한이 없습니다.", HttpStatus.FORBIDDEN),

    // 공통
    INTERNAL_SERVER_ERROR("COM001", "서버 내부 오류가 발생했습니다.", HttpStatus.INTERNAL_SERVER_ERROR),
    INVALID_REQUEST("COM002", "잘못된 요청입니다.", HttpStatus.BAD_REQUEST);

    private final String code;
    private final String message;
    private final HttpStatus status;
}

